package server.protocol;

/**
 * One block of a monitoring recording, as received in a SUBMIT_MONITORING request, after ServerProtocol
 * has checked it. A full recording is 60 blocks of 1000 frames (10 minutes at 100 Hz).
 * <p>
 * A record is a short immutable class: Java creates the constructor, the getters
 * (monitoringSessionID(), channels(), ...), equals, hashCode and toString automatically.
 *
 * @param monitoringSessionID ID of the monitoring session in the database (returned by SUBMIT_MONITORING_SESSION)
 * @param channels            BITalino channels of the samples, in ascending order: [0] = EMG, [1] = ECG, [0, 1] = both
 * @param blockIndex          position of this block in the recording, from 0 to 59
 * @param frames              the 1000 frames of the block; frames[i][c] is the raw value (0-1023) of channel c in frame i
 */
public record MonitoringBlock(int monitoringSessionID, int[] channels, int blockIndex, int[][] frames) {
}
