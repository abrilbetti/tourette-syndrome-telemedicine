package patient.service;

import patient.infrastructure.bitalino.BITalino;
import patient.infrastructure.bitalino.BITalinoErrorTypes;
import patient.infrastructure.bitalino.BITalinoException;
import patient.infrastructure.bitalino.Frame;

import java.util.ArrayList;
import java.util.List;

/**
 * This class implements Runnable and is exclusively responsible for acquiring physiological signals.
 * It is responsible for communicating with the Bitalino device and collect frames.
 */
public class AcquisitionTask implements Runnable{
    private final BITalino bitalino;
    private final String macAddress;
    private int samplingFrequency;
    private int[] channelsToAcquire;
    private final List<Frame> recordedFrames;
    // Volatile keyword is used to ensure that changes made to a variable are immediately visible to all threads!
    // Here, isStopRequired must be visible for both Swing thread and acquisition thread
    private volatile boolean isStopRequested = false;
    private volatile Throwable acquisitionError;

    /**
     * Constructor that initializes an empty list of recorded frames.
     * @param bitalino
     * @param macAddress
     * @param samplingFrequency
     * @param channelsToAcquire
     */
    public AcquisitionTask(BITalino bitalino, String macAddress, int samplingFrequency, int[] channelsToAcquire) {
        this.bitalino = bitalino;
        this.macAddress = macAddress;
        this.samplingFrequency = samplingFrequency;
        this.channelsToAcquire = channelsToAcquire;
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
                while(!isStopRequested){ // this becomes false when stop is requested by stopMonitoring() => the finally block executes immediately to stop everything
                    Frame[] frames = bitalino.read(blockSize);

                    // Store the recorded frames
                    for(Frame frame : frames){
                        recordedFrames.add(frame);
                    }
                }
            }
        } catch (Throwable e) {
            acquisitionError = e;
            // NOTE: I cannot rethrow the Bitalino exception because I cannot modify the signature of the run() method!
            // TODO RETHROW THIS EXCEPTION IN MonitoringService
        } finally{
            if(isAcquiring){
                try{
                    bitalino.stop(); // stops the acquisition process
                } catch (BITalinoException e) {
                    acquisitionError = e;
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
