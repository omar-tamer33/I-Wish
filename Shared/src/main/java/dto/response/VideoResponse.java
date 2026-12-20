/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

/**
 *
 * @author shima
 */
import java.io.Serializable;

public class VideoResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String message;
    private final String fileName;
    private final byte[] bytes;

    public VideoResponse(boolean success, String message, String fileName, byte[] bytes) {
        this.success = success;
        this.message = message;
        this.fileName = fileName;
        this.bytes = bytes;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getFileName() { return fileName; }
    public byte[] getBytes() { return bytes; }
}