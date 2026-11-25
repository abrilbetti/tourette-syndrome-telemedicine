package org.tourette.common.model.enums;

public enum SignalMeasured {
    ECG, EMG, BOTH, NONE;
    /*
    * NOTE:
    * EMG: channels to acquire is {0}
    * ECG: channels to acquire is {1}
    * BOTH: channels to acquire is {0, 1}
    * NONE: no channels to acquire defined
    * */
}
