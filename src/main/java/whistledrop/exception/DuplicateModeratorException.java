package whistledrop.exception;

public class DuplicateModeratorException extends RuntimeException {
    public DuplicateModeratorException() {
        super("A moderator with this email already exists");
    }
}