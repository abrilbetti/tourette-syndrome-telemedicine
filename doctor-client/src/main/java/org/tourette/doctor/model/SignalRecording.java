package org.tourette.doctor.model;

import org.tourette.doctor.model.enums.SignalMeasured;

/**
 * One physiological signal (ECG or EMG) of a monitoring session, as the server sends it in GET_MONITORING_SIGNAL:
 * the raw BITalino values (0-1023), one per sample, and the sampling frequency (100 Hz).
 * <p>
 * The doctor application converts the raw values to millivolts with the transfer functions of the BITalino
 * (r)evolution sensors (datasheets of the ECG and EMG sensors):
 * <pre>
 *     signal (V) = (ADC / 2^n - 1/2) * VCC / G       n = 10 bits, VCC = 3.3 V
 *     ECG: G = 1100 (range +-1.5 mV)                 EMG: G = 1009 (range +-1.64 mV)
 * </pre>
 * The field names are exactly the same as in the "data" of the server response (Gson matches them by name).
 */
public class SignalRecording {

    public static final int ADC_RESOLUTION_BITS = 10;  // channels A1-A4 of the BITalino
    public static final double VCC_VOLTS = 3.3;        // operating voltage of the BITalino
    public static final double ECG_GAIN = 1100;        //gain of the BITalino ECG sensor
    public static final double EMG_GAIN = 1009;        //gain of the BITalino EMG sensor

    private final int monitoringSessionID;
    private final SignalMeasured signal;   //ECG or EMG
    private final int samplingFrequency;   // samples per second (Hz)
    private final int[] values;            //raw values 0-1023, one per sample

    public SignalRecording(int monitoringSessionID, SignalMeasured signal, int samplingFrequency, int[] values) {
        this.monitoringSessionID = monitoringSessionID;
        this.signal = signal;
        this.samplingFrequency = samplingFrequency;
        this.values = values;
    }

    public int getMonitoringSessionID() {
        return monitoringSessionID;
    }

    public SignalMeasured getSignal() {
        return signal;
    }

    public int getSamplingFrequency() {
        return samplingFrequency;
    }

    public int getSampleCount() {
        return values.length;
    }

    /** @return the raw value of one sample (0-1023) */
    public int getRawValue(int sampleIndex) {
        return values[sampleIndex];
    }

    /** @return time of one sample in seconds (sample 250 at 100 Hz is at 2.5 s) */
    public double getTimeSeconds(int sampleIndex) {
        return (double) sampleIndex / samplingFrequency;
    }

    /** @return duration of the whole signal in seconds (600 for 60,000 samples at 100 Hz) */
    public double getDurationSeconds() {
        return (double) values.length / samplingFrequency;
    }

    /** @return the value of one sample converted to millivolts with the transfer function of its sensor */
    public double getMillivolts(int sampleIndex) {
        return toMillivolts(values[sampleIndex], signal);
    }

    /**
     * Transfer function of the BITalino ECG and EMG sensors.
     * @param rawValue value of the analog channel (0-1023)
     * @param signal   ECG or EMG (each sensor has its own gain)
     * @return the value in millivolts
     */
    public static double toMillivolts(int rawValue, SignalMeasured signal) {
        double gain = (signal == SignalMeasured.EMG) ? EMG_GAIN : ECG_GAIN;
        double volts = (rawValue / Math.pow(2, ADC_RESOLUTION_BITS) - 0.5) * VCC_VOLTS / gain;
        return volts * 1000;
    }
}