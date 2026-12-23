package dao.mysql;

import java.sql.SQLException;

public class DatabaseException extends RuntimeException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    public static DatabaseException fromSql(String action, SQLException e) {
        // MySQL error 1451: Cannot delete or update a parent row (foreign key constraint)
        if (e.getErrorCode() == 1451) {
            return new DatabaseException(
                    "Impossible de supprimer cet élément car il est référencé par des commandes existantes.",
                    e
            );
        }
        return new DatabaseException(action + " : " + e.getMessage(), e);
    }
}
