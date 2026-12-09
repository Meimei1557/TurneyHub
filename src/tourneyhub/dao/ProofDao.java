package tourneyhub.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import tourneyhub.db.DataAccessException;
import tourneyhub.db.Database;
import tourneyhub.model.PaymentProof;

/** Akses tabel payment_proofs (satu bukti per pendaftaran; unggah ulang menimpa yang lama). */
public class ProofDao {

    public void save(int registrationId, String fileName, String mime, byte[] data, String uploadedBy) {
        String sql = "REPLACE INTO payment_proofs (registration_id, file_name, mime, data, uploaded_by, uploaded_at)"
                + " VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setInt(1, registrationId);
            ps.setString(2, fileName);
            ps.setString(3, mime);
            ps.setBytes(4, data);
            ps.setString(5, uploadedBy);
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Gagal menyimpan bukti: " + ex.getMessage(), ex);
        }
    }

    public PaymentProof find(int registrationId) {
        try (PreparedStatement ps = Database.get().prepareStatement(
                "SELECT * FROM payment_proofs WHERE registration_id = ?")) {
            ps.setInt(1, registrationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new PaymentProof(registrationId, rs.getString("file_name"), rs.getString("mime"),
                        rs.getBytes("data"), rs.getString("uploaded_by"), rs.getTimestamp("uploaded_at").toLocalDateTime());
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Gagal membaca bukti: " + ex.getMessage(), ex);
        }
    }

    public Set<Integer> idsWithProof() {
        Set<Integer> ids = new HashSet<Integer>();
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT registration_id FROM payment_proofs");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ids.add(rs.getInt(1));
        } catch (SQLException ex) {
            throw new DataAccessException("Gagal membaca bukti: " + ex.getMessage(), ex);
        }
        return ids;
    }

    public void delete(int registrationId) {
        try (PreparedStatement ps = Database.get().prepareStatement("DELETE FROM payment_proofs WHERE registration_id = ?")) {
            ps.setInt(1, registrationId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Gagal menghapus bukti: " + ex.getMessage(), ex);
        }
    }
}
