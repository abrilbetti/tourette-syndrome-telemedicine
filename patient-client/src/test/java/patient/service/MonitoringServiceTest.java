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

    @BeforeEach // runs before each test method TODO SHOULD I USE BEFOREALL?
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
//    @Test
//    public void shouldStartAndStopMonitoring(){
//        // The setup has already been initialized under the BeforeEach tag
//
//        // Start monitoring
//        String macAddress = "98:D3:41:FD:4E:E8";
//        int samplingFrequency = 100;
//        int[] channelsToAcquire = {0};
//        monitoringService.startMonitoring(macAddress, samplingFrequency, channelsToAcquire);
//
//        // Establish the acquisition time for 5 seconds
//        try {
//            Thread.sleep(5000); // throws InterruptedException
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//
//        // Check that frames cannot be retrieved when the acquisition thread is still running
//        if(monitoringService.isAcquisitionThreadAlive()){
//            assertThrows(IllegalStateException.class, new Executable() {
//                @Override
//                public void execute() throws Throwable {
//                    monitoringService.getRecordedFrames();
//                }
//            });
//        }
//
//        // Request stop
//        monitoringService.stopMonitoring();
//
//        // Retrieve the recorded frames
//        List<Frame> recordedFrames = monitoringService.getRecordedFrames();
//        assertFalse(recordedFrames.isEmpty(), "No frames were recorded");
//
//        // Display the results -> this is not correct because we are mixing input, processing and output
//        // We are only doing this for testing purposes
//        System.out.println("Frames recorded: " + recordedFrames.size());
//        for(int i = 0; i<Math.min(10, recordedFrames.size()); i++){
//            Frame frame = recordedFrames.get(i);
//            System.out.println("Frame " + i + " // A1: "
//                    + frame.analog[0]
//                    + " // A2: " + frame.analog[1]);
//        }
//    }
}
