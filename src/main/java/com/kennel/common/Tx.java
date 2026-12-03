package com.kennel.common;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Runs a block of database work as ONE transaction.
 * If everything works, it does commit. If anything fails, it does rollback
 * so the database never stays half updated.
 *
 * Example:
 *   Tx.run(conn -> {
 *       // use the same conn for every statement of the process
 *       dao.insertSomething(conn, ...);
 *       dao.updateSomethingElse(conn, ...);
 *       return null;
 *   });
 */
public final class Tx {

    @FunctionalInterface
    public interface Work<T> {
        T run(Connection conn) throws SQLException;
    }

    private Tx() {
    }

    public static <T> T run(Work<T> work) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);          // start the transaction
            try {
                T result = work.run(conn);
                conn.commit();                  // everything worked: save changes
                return result;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();                // something failed: undo everything
                throw e;
            }
        }
    }
}
