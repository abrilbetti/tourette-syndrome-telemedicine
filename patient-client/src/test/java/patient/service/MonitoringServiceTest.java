package patient.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import patient.infrastructure.bitalino.BITalino;
import patient.infrastructure.bitalino.Frame;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MonitoringServiceTest {
    private MonitoringService monitoringService;

    @BeforeEach // runs before each test method
    public void setUp(){
        BITalino bitalino = new BITalino();
        monitoringService = new MonitoringService(bitalino);
    }

    // -------------> GUARD CLAUSES TESTS
    @Test
    public void constructorShouldRejectNullBitalino(){
        assertThrows(NullPointerException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new MonitoringService(null);
            }
        });

        // We can also rewrite the previous code in a shorter way using lambda expressions:
        //assertThrows(NullPointerException.class,() -> new MonitoringService(null));
    }

    @Test
    public void startMonitoringShouldRejectNullMacAddress(){
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                monitoringService.startMonitoring(null, 100, new int[]{0,1});
            }
        });
    }

    @Test
    public void startMonitoringShouldRejectNullChannels(){
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                monitoringService.startMonitoring("98:D3:41:FD:4E:E8", 100, null);
            }
        });
    }

    @Test
    public void startMonitoringShouldRejectEmptyChannels(){
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                monitoringService.startMonitoring("98:D3:41:FD:4E:E8", 100, new int[]{});
            }
        });
    }

    @Test
    public void stopMonitoringShouldFailIfNoRecordingStarted(){
        assertThrows(IllegalStateException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                monitoringService.stopMonitoring();
            }
        });
    }

    @Test
    public void getRecordedFramesShouldFailIfMonitoringNotStarted(){
        assertThrows(IllegalStateException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                monitoringService.getRecordedFrames();
            }
        });
    }

    // -------------> HARDWARE INTEGRATION TESTS
    @Test
    public void shouldStartAndStopMonitoring(){
        // The setup has already been initialized under the BeforeEach tag

        // Define the parameters to use in this monitoring
        String macAddress = "98:D3:41:FD:4E:E8";
        int samplingFrequency = 100;
        int[] channelsToAcquire = {0}; // EMG

        // Start monitoring
        monitoringService.startMonitoring(macAddress, samplingFrequency, channelsToAcquire);
        assertTrue(monitoringService.isAcquisitionThreadAlive(), "Acquisition thread should be active after starting");

        // We let the Bitalino device run for 10 seconds to gather real data from the electrodes
        try {
            Thread.sleep(10000); // throws InterruptedException
        } catch (InterruptedException e) {
            e.getMessage();
        }

        // Request stop monitoring
        // NOTE: stopMonitoring DOES NOT immediately stop the acquisition thread.
        // This thread must finish its current read() operation (until the block size has finished), exit the while loop
        //and execute the finally block to stop and close the Bitalino
        monitoringService.stopMonitoring();

        // Therefore, wait for the acquisition thread to wrap up before retrieving the frames (if not, an exception will be thrown)
        try {
            Thread.sleep(3000); // wait 3 seconds
            assertFalse(monitoringService.isAcquisitionThreadAlive(), "Acquisition thread should have terminated");
        } catch (InterruptedException e) {
            e.getMessage();
        }

        // Retrieve and verify the recorded frames
        List<Frame> recordedFrames = monitoringService.getRecordedFrames();
        assertNotNull(recordedFrames, "The recorded frames list shouldn't be null");
        assertFalse(recordedFrames.isEmpty(), "No frames were recorded. Should have successfully recorded frames from Bitalino");

        // Display the results -> this is not correct because we are mixing input, processing and output
        // We are only doing this for testing purposes
        System.out.println("Frames recorded: " + recordedFrames.size());

//        for(int i = 0; i<Math.min(10, recordedFrames.size()); i++){ // to visualize only the first 10 frames as a representative example
//            Frame frame = recordedFrames.get(i);
//            System.out.println("Frame " + i
//                    + " // A1: " + frame.analog[0]);
//        }
        for(int i = 0; i<recordedFrames.size(); i++){ // to visualize only the first 10 frames as a representative example
            Frame frame = recordedFrames.get(i);
            System.out.println("Frame " + i
                    + " // A1: " + frame.analog[0]);
        }
    }

    @Test
    public void getRecordedFramesShouldFailWhileAcquisitionIsRunning(){
        // The setup has already been initialized under the BeforeEach tag

        // Define the parameters to use in this monitoring
        String macAddress = "98:D3:41:FD:4E:E8";
        int samplingFrequency = 100;
        int[] channelsToAcquire = {0}; // EMG

        // Start monitoring
        monitoringService.startMonitoring(macAddress, samplingFrequency, channelsToAcquire);
        assertTrue(monitoringService.isAcquisitionThreadAlive(), "Acquisition thread should be active after starting");

        // Attempt to retrieve frames WHILE the acquisition thread is still alive
        // This should trigger the guard clause in getRecordedFrames() and throw an IllegalStateException
        assertThrows(IllegalStateException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                monitoringService.getRecordedFrames();
            }
        });

        // Request stop monitoring
        // NOTE: stopMonitoring DOES NOT immediately stop the acquisition thread.
        // This thread must finish its current read() operation (until the block size has finished), exit the while loop
        //and execute the finally block to stop and close the Bitalino
        monitoringService.stopMonitoring();

        // Therefore, wait for the acquisition thread to wrap up
        try {
            Thread.sleep(5000); // wait 5 seconds
            assertFalse(monitoringService.isAcquisitionThreadAlive(), "Acquisition thread should have terminated");
        } catch (InterruptedException e) {
            e.getMessage();
        }
    }

}
