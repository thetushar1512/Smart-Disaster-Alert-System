package disaster;

class DataFileException extends Exception {
    public DataFileException(String message) {
        super(message);
    }
    public DataFileException(String message, Throwable cause) {
        super(message, cause);
    }
}


class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}

class AccessDeniedException extends Exception {
    public AccessDeniedException(String role, String action) {
        super("Access denied: Role '" + role + "' cannot perform '" + action + "'.");
    }
}

 class InsufficientDataException extends Exception {
    public InsufficientDataException(String disasterType, int count) {
        super("Only " + count + " record(s) found for " + disasterType +
              ". Need at least 3 to build a reliable model.");
    }
}
