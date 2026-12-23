package common;

import java.io.Serializable;

public class TcpEventMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    public String type;
    public String parkingId;
    public String details;
    public String timestamp;

    public TcpEventMessage() {
    }
}
