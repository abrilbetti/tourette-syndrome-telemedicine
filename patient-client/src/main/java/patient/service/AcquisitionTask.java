package patient.service;

import patient.infrastructure.bitalino.BITalino;
import patient.infrastructure.bitalino.BITalinoErrorTypes;
import patient.infrastructure.bitalino.BITalinoException;
import patient.infrastructure.bitalino.Frame;

import java.util.ArrayList;
import java.util.List;

/**
 * This class runs in a background thread.
 * It implements Runnable and is exclusively responsible for acquiring physiological signals.
 * It is responsible for communicating with the Bitalino device and collect frames.
 */
class AcquisitionTask implements Runnable{ // Clase "amistosa" so it can only be accessed by the other classes in this same package
    private final BITalino bitalino;
    private final String macAddress;
    private int samplingFrequency;
    private int[] channelsToAcquire;
    private final List<Frame> recordedFrames;
    private final int maxFrames;
    // Volatile keyword is used to ensure that changes made to a variable are immediately visible to all threads!
    // Here, isStopRequired must be visible for both Swing thread and acquisition thread
    private volatile boolean isStopRequested = false;
    private volatile Throwable acquisitionError; // Throwable because some BITalino methods throws this exception.
    //Moreover, Throwable is the superclass of Exception

    /**
     * Constructor that initializes an empty list of frames for unlimited acquisition until stop is requested.
     * @param bitalino Bitalino device
     * @param macAddress Bitalino device MAC address
     * @param samplingFrequency sampling frequency (in Hz) at which samples are taken
     * @param channelsToAcquire channel numbers to perform the monitoring of a physiological parameter
     */
    AcquisitionTask(BITalino bitalino, String macAddress, int samplingFrequency, int[] channelsToAcquire) {
        this(bitalino, macAddress, samplingFrequency, channelsToAcquire, Integer.MAX_VALUE);
        // NOTE: we use Integer.MAX_VALUE to represent the absence of a frame limit in the acquisition
    }

    /**
     * Constructor that initializes an empty list of frames for acquisition until a desired number of frames is reached.
     * @param bitalino Bitalino device
     * @param macAddress Bitalino device MAC address
     * @param samplingFrequency sampling frequency (in Hz) at which samples are taken
     * @param channelsToAcquire channel numbers to perform the monitoring of a physiological parameter
     * @param maxFrames desired number of frames to acquire
     */
    AcquisitionTask(BITalino bitalino, String macAddress, int samplingFrequency, int[] channelsToAcquire, int maxFrames) {
        // Guard clause
        if(maxFrames <= 0){
            throw new IllegalArgumentException("The maximum number of frames must be positive");
        }
        this.bitalino = bitalino;
        this.macAddress = macAddress;
        this.samplingFrequency = samplingFrequency;
        this.channelsToAcquire = channelsToAcquire;
        this.maxFrames = maxFrames;
        this.recordedFrames = new ArrayList<>();
    }

    @Override
    public void run() {
        boolean isConnected = false;
        boolean isAcquiring = false;
        // NOTE: I have used these booleans to close the resources in the inverse order as they were opened.
        // They also avoid using several nested try-catch-finally blocks

        try{
            bitalino.open(macAddress, samplingFrequency); // throws BITalinoException
            isConnected = true;

            if(!isStopRequested){
                bitalino.start(channelsToAcquire); // throws Throwable
                isAcquiring = true;
                int blockSize = 10; // number of frames the bitalino read() method pulls from the Bluetooth stream in a single read cycle
                while(!isStopRequested && recordedFrames.size() < maxFrames){ // this line becomes false when stop is requested by stopMonitoring() => the finally block executes immediately to stop everything
                    int remainingFrames = maxFrames-recordedFrames.size();
                    int framesToRead = Math.min(blockSize, remainingFrames);
                    Frame[] frames = bitalino.read(framesToRead);

                    // Store the recorded frames
                    for(Frame frame : frames){
                        recordedFrames.add(frame);
                    }
                }
            }
        } catch (Throwable e) {
            acquisitionError = e;
            // NOTE: I cannot rethrow the Bitalino exception because I cannot modify the signature of the run() method!
        } finally{
            if(isAcquiring){
                try{
                    bitalino.stop(); // stops the acquisition process
                } catch (BITalinoException e) {
                    if(acquisitionError == null){
                        acquisitionError = e;
                    } else{
                        acquisitionError.addSuppressed(e); // attaches the new "e" exception to the exception already
                        //contained in "acquisitionError" so that no information is lost
                    }
                }
            }

            if(isConnected){
                try{
                    bitalino.close(); // closes the Bluetooth connection
                } catch (BITalinoException e) {
                    acquisitionError = e;
                }
            }

        }
        /* NOTE:
        * When this method returns, then the acquisitionThread is not alive anymore.
        * If the thread is not alive it DOES NOT necessarily mean that the monitoring session finished successfully. It could mean either:
        *   The patient requested Stop and the monitoring finished normally
        *   An error occurred and the acquisition thread terminated
        * */
    }

    /**
     * Returns the error that occurred during acquisition.
     * @return the original Throwable, or null if no error occurred
     */
    public Throwable getAcquisitionError() {
        return acquisitionError;
    }

    public void requestStop(){
        isStopRequested = true;
    }

    public List<Frame> getRecordedFrames() {
        // Return a copy of the recorded frames to prevent another class from modifying the internal list
        return new ArrayList<>(recordedFrames);
    }
}
