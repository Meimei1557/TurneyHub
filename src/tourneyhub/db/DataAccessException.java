package tourneyhub.db;

/** Pembungkus SQLException agar kode DAO tidak penuh try-catch. */
public class DataAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
