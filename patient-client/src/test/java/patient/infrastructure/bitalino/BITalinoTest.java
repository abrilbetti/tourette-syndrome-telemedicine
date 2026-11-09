package patient.infrastructure.bitalino;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This class is intended to test the BITalino API communication with the device.
 */
public class BITalinoTest {
    private String macAddress = "98:D3:41:FD:4E:E8";
    private int samplingFrequency = 100;

    @Test
    public void shouldReceiveBitalinoFirmwareVersion(){
        /*
        * 1) Create Bitalino
        * 2) Open Bluetooth connection
        * 3) Request firmware version: firmware is software stored inside an electronic device that controls its hardware and basic operations.
        * If we request the firmware, we are testing bidirectional communication, because information travels from the computer to the bitalino and back
        * 4) Check the response
        * 5) Disconnect
        * NOTE: this is not something that our final application has to do, this is only for testing purposes
        * NOTE: with this test we are testing communication, we are not guaranteeing yet that the physiological acquisition works
        * */

        BITalino biTalino = new BITalino();
        boolean isOpenCompleted = false;

        try{
            biTalino.open(macAddress, samplingFrequency); // connects to a BITalino device
            isOpenCompleted = true;
            String firmwareVersion = biTalino.version();

            // Check if the firmware version is null or empty
            assertNotNull(firmwareVersion);
            assertFalse(firmwareVersion.isBlank());
            System.out.println("BITalino firmware version: " + firmwareVersion);
        } catch (BITalinoException e) {
            fail("BITalino communication failed: " + e.getMessage(), e);
            // NOTE: if open() throws an exception, Java skips version() and both asserts and goes to the corresponding
            //catch block. Therefore, the test would be pass even though it is incorrect. To avoid this, I enforce the failing in the catch blocks
        } catch (IOException e) {
            fail("BITalino communication failed: " + e.getMessage(), e);
        } finally {
            try{
                if(isOpenCompleted){
                    biTalino.close(); // close the Bluetooth connection MANUALLY since BITalino.java doesn't implement
                    //Autocloseable, so we cannot use a try-with-resources
                }
            } catch (BITalinoException e) {
                System.out.println("Error: " + e.getMessage());
                e.printStackTrace();;
            }
        }
    }
}
