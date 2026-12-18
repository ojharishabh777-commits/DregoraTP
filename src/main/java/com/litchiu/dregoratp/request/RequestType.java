package com.litchiu.dregoratp.request;

public enum RequestType {
    /** Sender asks to teleport TO the receiver. */
    TPA,
    /** Sender asks the receiver to teleport to the sender. */
    TPAHERE
}
