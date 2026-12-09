package tourneyhub.model;

import java.time.LocalDateTime;

/** Foto / file bukti pembayaran milik satu pendaftaran. */
public class PaymentProof {
    private final int registrationId;
    private final String fileName;
    private final String mime;
    private final byte[] data;
    private final String uploadedBy;
    private final LocalDateTime uploadedAt;

    public PaymentProof(int registrationId, String fileName, String mime, byte[] data,
                        String uploadedBy, LocalDateTime uploadedAt) {
        this.registrationId = registrationId;
        this.fileName = fileName;
        this.mime = mime;
        this.data = data;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = uploadedAt;
    }

    public int getRegistrationId() { return registrationId; }
    public String getFileName() { return fileName; }
    public String getMime() { return mime; }
    public byte[] getData() { return data; }
    public String getUploadedBy() { return uploadedBy; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public boolean isImage() { return mime.startsWith("image/"); }
}
