package server.service;

import server.exceptions.StorageException;
import server.model.MonitoringSession;
import server.model.Patient;
import server.model.enums.MonitoringState;
import server.model.enums.SignalMeasured;
import server.protocol.MonitoringBlock;
import server.serverJDBC.MonitoringSessionManagerJDBC;
import server.serverJDBC.PatientManagerJDBC;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import static server.protocol.ServerProtocol.ECG_CHANNEL;
import static server.protocol.ServerProtocol.EMG_CHANNEL;
import static server.protocol.ServerProtocol.FRAMES_PER_BLOCK;
import static server.protocol.ServerProtocol.SAMPLING_FREQUENCY;
import static server.protocol.ServerProtocol.TOTAL_BLOCKS;

/**
 * This class is responsible for storing the received physiological parameter blocks in files named with the patient's
 * name and date and time of monitoring, while tracking block progress safely across threads.
 * <p>
 * How a recording is stored:
 * <ol>
 *     <li>Block 0 arrives: we check the monitoring session (it exists, it belongs to the logged-in patient, it is
 *     waiting for its signal and the channels match the signal measured) and we create a temporary file ending in
 *     ".part" with the CSV header.</li>
 *     <li>Blocks 1 to 59: each block must be the next one; its 1000 frames are added to the file at once.</li>
 *     <li>Block 59: the ".part" file is renamed to ".csv" (so a ".csv" file is always complete) and, when all the
 *     signals of the session are stored, the session becomes COMPLETED_MONITORING in the database.</li>
 * </ol>
 * File name: {@code Name_Surname_yyyy-MM-dd_HH-mm-ss_session<ID>_<SIGNAL>.csv}, where the date and time are the
 * start of the monitoring and SIGNAL is EMG, ECG or EMG-ECG. The session ID makes the name unique and lets the
 * doctor application find the file of a session without an extra database column.
 * <p>
 * Thread safety: one MonitoringStorageService object is shared by all the client threads.
 * <ul>
 *     <li>The recordings in progress are kept in a ConcurrentHashMap, which many threads can use at the same time.</li>
 *     <li>startRecording() is synchronized, so two threads can never create the same recording at the same time.</li>
 *     <li>Each recording is locked (synchronized block) while one block is written, so its blocks never mix.
 *     Different patients use different recordings, so they can be stored in parallel.</li>
 * </ul>
 */
public class MonitoringStorageService {

    private static final DateTimeFormatter FILE_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final String PARTIAL_SUFFIX = ".part";

    private final Path recordingsFolder;
    private final MonitoringSessionManagerJDBC monitoringSessionManager;
    private final PatientManagerJDBC patientManager;

    /** Recordings being received now. Key: session ID + signal, for example "7-ECG" */
    private final Map<String, RecordingInProgress> recordingsInProgress = new ConcurrentHashMap<>();

    /**
     * @param recordingsFolder         folder of the CSV files (it is created if it does not exist)
     * @param monitoringSessionManager to read the session and to mark it as completed or failed
     * @param patientManager           to read the name and surname of the patient for the file name
     * @throws StorageException if the folder cannot be created
     */
    public MonitoringStorageService(Path recordingsFolder, MonitoringSessionManagerJDBC monitoringSessionManager,
                                    PatientManagerJDBC patientManager) throws StorageException {
        this.recordingsFolder = Objects.requireNonNull(recordingsFolder, "The recordings folder cannot be null").toAbsolutePath();
        this.monitoringSessionManager = Objects.requireNonNull(monitoringSessionManager);
        this.patientManager = Objects.requireNonNull(patientManager);
        try {
            Files.createDirectories(this.recordingsFolder);
        } catch (IOException e) {
            throw new StorageException("Cannot create the recordings folder: " + this.recordingsFolder, e);
        }
    }

    /**
     * Stores one block of a recording.
     *
     * @param patientID patient that is logged in on the connection that sent the block
     * @param block     the block, already checked by ServerProtocol
     * @return the final CSV file if this block was the last one (59), or null if more blocks are expected
     * @throws IllegalArgumentException if the session does not exist or belongs to another patient
     * @throws IllegalStateException    if the session does not accept blocks or the block is not the expected one
     * @throws StorageException         if the file or the database cannot be written
     */
    public Path storeBlock(int patientID, MonitoringBlock block) throws StorageException {
        String key = recordingKey(block.monitoringSessionID(), block.channels());

        RecordingInProgress recording;
        if (block.blockIndex() == 0) {
            recording = startRecording(patientID, block, key);
        } else {
            recording = recordingsInProgress.get(key);
            if (recording == null) {
                throw new IllegalStateException("Block 0 of this recording was not received. Please send the recording again");
            }
            if (recording.patientID != patientID) {
                throw new IllegalArgumentException("This recording belongs to another patient");
            }
        }

        synchronized (recording) {
            if (recording.isClosed()) {
                throw new IllegalStateException("This recording was cancelled. Please send the recording again");
            }
            // A repeated block (for example, the client sent it again after a timeout) is accepted but not written twice
            if (block.blockIndex() == recording.nextBlockIndex - 1 && block.blockIndex() > 0) {
                return null;
            }
            if (block.blockIndex() != recording.nextBlockIndex) {
                throw new IllegalStateException("Block " + recording.nextBlockIndex + " was expected, but block "
                        + block.blockIndex() + " was received");
            }
            try {
                recording.append(block);
            } catch (IOException e) {
                cancelRecording(key);
                throw new StorageException("Cannot write the signal file " + recording.partialFile, e);
            }
            if (block.blockIndex() == TOTAL_BLOCKS - 1) {
                return finishRecording(key, recording);
            }
            return null;
        }
    }

    /**
     * Cancels the unfinished recordings of a monitoring session: the ".part" files are deleted and the session
     * becomes FAILED_MONITORING, so the patient can send it again. It is called when the client disconnects
     * in the middle of a submission.
     *
     * @param monitoringSessionID session whose unfinished recordings are cancelled
     * @return true if there was at least one unfinished recording
     */
    public boolean cancelRecordingsOfSession(int monitoringSessionID) {
        RecordingInProgress cancelled = null;
        String prefix = monitoringSessionID + "-";
        for (String key : recordingsInProgress.keySet()) {
            if (key.startsWith(prefix)) {
                RecordingInProgress recording = cancelRecording(key);
                if (recording != null) {
                    cancelled = recording;
                }
            }
        }
        if (cancelled == null) {
            return false;
        }
        try {
            // We keep the real end time of the monitoring; only the state changes
            monitoringSessionManager.concludeMonitoringSession(monitoringSessionID, cancelled.sessionEndTime,
                    MonitoringState.FAILED_MONITORING);
        } catch (StorageException e) {
            System.err.println("Could not mark monitoring session " + monitoringSessionID + " as failed: " + e.getMessage());
        }
        return true;
    }

    /** @return absolute path of the folder where the CSV files are written */
    public Path getRecordingsFolder() {
        return recordingsFolder;
    }

    // Private methods

    /** Checks the session and creates the ".part" file with the CSV header (only for block 0) */
    private synchronized RecordingInProgress startRecording(int patientID, MonitoringBlock block, String key)
            throws StorageException {
        MonitoringSession session = monitoringSessionManager.getMonitoringSessionById(block.monitoringSessionID());
        if (session == null) {
            throw new IllegalArgumentException("The monitoring session " + block.monitoringSessionID() + " does not exist");
        }
        if (session.getPatientID() != patientID) {
            throw new IllegalArgumentException("This monitoring session belongs to another patient");
        }
        MonitoringState state = session.getMonitoringState();
        if (state != MonitoringState.PENDING_SUBMISSION && state != MonitoringState.FAILED_MONITORING) {
            throw new IllegalStateException("This monitoring session is " + state + " and does not accept signal blocks");
        }
        checkChannelsMatchSignal(block.channels(), session.getSignalMeasured());

        Patient patient = patientManager.getPatientByUserId(patientID);
        if (patient == null) {
            throw new IllegalStateException("The patient " + patientID + " was not found");
        }

        // If an older attempt of the same recording was left unfinished, it is discarded and we start again
        RecordingInProgress oldAttempt = recordingsInProgress.remove(key);
        if (oldAttempt != null) {
            oldAttempt.closeAndDelete();
        }

        String baseName = buildBaseFileName(patient, session);
        Path finalFile = recordingsFolder.resolve(baseName + "_" + signalLabel(block.channels()) + ".csv");
        Path partialFile = recordingsFolder.resolve(finalFile.getFileName() + PARTIAL_SUFFIX);
        try {
            // newBufferedWriter creates the file, or empties it if it already exists
            BufferedWriter writer = Files.newBufferedWriter(partialFile, StandardCharsets.UTF_8);
            writer.write(csvHeader(block.channels()));
            writer.write('\n');
            RecordingInProgress recording = new RecordingInProgress(session, patientID, baseName, partialFile, finalFile, writer);
            recordingsInProgress.put(key, recording);
            return recording;
        } catch (IOException e) {
            throw new StorageException("Cannot create the signal file " + partialFile, e);
        }
    }

    /** Closes the file, renames ".part" to ".csv" and updates the session state when all its signals are stored */
    private Path finishRecording(String key, RecordingInProgress recording) throws StorageException {
        try {
            recording.writer.close();
            Files.move(recording.partialFile, recording.finalFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            cancelRecording(key);
            throw new StorageException("Cannot save the signal file " + recording.finalFile, e);
        } finally {
            recordingsInProgress.remove(key);
        }

        if (allSignalsStored(recording)) {
            monitoringSessionManager.concludeMonitoringSession(recording.monitoringSessionID, recording.sessionEndTime,
                    MonitoringState.COMPLETED_MONITORING);
        }
        return recording.finalFile;
    }

    /**
     * Removes one recording in progress and deletes its ".part" file
     * @return the cancelled recording, or null if there was no recording with that key
     */
    private RecordingInProgress cancelRecording(String key) {
        RecordingInProgress recording = recordingsInProgress.remove(key);
        if (recording != null) {
            synchronized (recording) {
                recording.closeAndDelete();
            }
        }
        return recording;
    }

    /**
     * ECG and EMG sessions are complete with their one file. A BOTH session is complete with one file of the two
     * channels together, or with one EMG file and one ECG file (the patient app records them one after the other).
     */
    private boolean allSignalsStored(RecordingInProgress recording) {
        if (recording.signalMeasured != SignalMeasured.BOTH) {
            return true;
        }
        Path bothTogether = recordingsFolder.resolve(recording.baseName + "_EMG-ECG.csv");
        Path emgOnly = recordingsFolder.resolve(recording.baseName + "_EMG.csv");
        Path ecgOnly = recordingsFolder.resolve(recording.baseName + "_ECG.csv");
        return Files.exists(bothTogether) || (Files.exists(emgOnly) && Files.exists(ecgOnly));
    }

    /** The channels of the blocks must agree with the signal saved in SUBMIT_MONITORING_SESSION */
    private static void checkChannelsMatchSignal(int[] channels, SignalMeasured signalMeasured) {
        boolean valid = switch (signalMeasured) {
            case ECG -> Arrays.equals(channels, new int[]{ECG_CHANNEL});
            case EMG -> Arrays.equals(channels, new int[]{EMG_CHANNEL});
            case BOTH -> true; // [0], [1] or [0, 1]: ServerProtocol already accepts only these three
            case NONE -> false;
        };
        if (!valid) {
            throw new IllegalArgumentException("The channels " + Arrays.toString(channels)
                    + " do not match the signal of this session (" + signalMeasured + ")");
        }
    }

    /** Name_Surname_yyyy-MM-dd_HH-mm-ss_session7 (the date and time are the start of the monitoring) */
    private static String buildBaseFileName(Patient patient, MonitoringSession session) {
        LocalDateTime start = session.getStartTime() != null ? session.getStartTime() : LocalDateTime.now();
        return cleanForFileName(patient.getName()) + "_" + cleanForFileName(patient.getSurname()) + "_"
                + start.format(FILE_DATE_TIME) + "_session" + session.getMonitoringSessionID();
    }

    /**
     * Makes a text safe for a file name on Windows, macOS and Linux: accents are removed ("Fandiño" becomes
     * "Fandino") and anything that is not a letter or a digit becomes "-".
     */
    private static String cleanForFileName(String text) {
        String withoutAccents = Normalizer.normalize(text.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String clean = withoutAccents.replaceAll("[^A-Za-z0-9]+", "-").replaceAll("^-+|-+$", "");
        return clean.isEmpty() ? "patient" : clean;
    }

    private static String recordingKey(int monitoringSessionID, int[] channels) {
        return monitoringSessionID + "-" + signalLabel(channels);
    }

    /** [0] = EMG, [1] = ECG, [0, 1] = EMG-ECG */
    private static String signalLabel(int[] channels) {
        StringBuilder label = new StringBuilder();
        for (int channel : channels) {
            if (!label.isEmpty()) {
                label.append('-');
            }
            label.append(channel == EMG_CHANNEL ? "EMG" : "ECG");
        }
        return label.toString();
    }

    /** sample,time_s,ECG (raw BITalino values 0-1023, one row per frame) */
    private static String csvHeader(int[] channels) {
        return "sample,time_s," + signalLabel(channels).replace('-', ',');
    }

    /**
     * One recording that is being received: its open file and the next block we expect.
     * It is only used inside this class.
     */
    private static final class RecordingInProgress {
        private final int monitoringSessionID;
        private final LocalDateTime sessionEndTime;
        private final SignalMeasured signalMeasured;
        private final int patientID;
        private final String baseName;
        private final Path partialFile;
        private final Path finalFile;
        private final BufferedWriter writer;
        private int nextBlockIndex = 0;
        private boolean closed = false;

        private RecordingInProgress(MonitoringSession session, int patientID, String baseName, Path partialFile,
                                    Path finalFile, BufferedWriter writer) {
            this.monitoringSessionID = session.getMonitoringSessionID();
            this.sessionEndTime = session.getEndTime();
            this.signalMeasured = session.getSignalMeasured();
            this.patientID = patientID;
            this.baseName = baseName;
            this.partialFile = partialFile;
            this.finalFile = finalFile;
            this.writer = writer;
        }

        /** Writes the 1000 frames of the block: sample number, time in seconds and one value per channel */
        private void append(MonitoringBlock block) throws IOException {
            int[][] frames = block.frames();
            for (int frameIndex = 0; frameIndex < frames.length; frameIndex++) {
                int sampleNumber = block.blockIndex() * FRAMES_PER_BLOCK + frameIndex;
                // At 100 Hz, sample 250 is at 2.50 s. Integer maths avoids decimal-comma problems on Spanish computers
                writer.write(sampleNumber + "," + (sampleNumber / SAMPLING_FREQUENCY) + "."
                        + String.format("%02d", sampleNumber % SAMPLING_FREQUENCY));
                for (int value : frames[frameIndex]) {
                    writer.write(',');
                    writer.write(Integer.toString(value));
                }
                writer.write('\n'); // always "\n", so the file is the same on Windows and on Mac
            }
            writer.flush();
            nextBlockIndex++;
        }

        private boolean isClosed() {
            return closed;
        }

        /** Closes the writer quietly and deletes the incomplete ".part" file */
        private void closeAndDelete() {
            closed = true;
            try {
                writer.close();
            } catch (IOException e) {
                // We are discarding the file anyway
            }
            try {
                Files.deleteIfExists(partialFile);
            } catch (IOException e) {
                System.err.println("Could not delete the incomplete file " + partialFile + ": " + e.getMessage());
            }
        }
    }
}
