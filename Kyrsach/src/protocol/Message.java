package protocol;

import java.io.Serializable;

/**
 * Класс для обмена сообщениями между клиентом и сервером
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private MessageType type;
    private Object data;
    private String sessionId;

    public Message(MessageType type, Object data) {
        this.type = type;
        this.data = data;
    }

    public Message(MessageType type, Object data, String sessionId) {
        this.type = type;
        this.data = data;
        this.sessionId = sessionId;
    }

    public MessageType getType() {
        return type;
    }

    public Object getData() {
        return data;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    @Override
    public String toString() {
        return "Message{type=" + type + ", sessionId=" + sessionId + "}";
    }
}