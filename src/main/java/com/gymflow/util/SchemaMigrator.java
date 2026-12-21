package com.gymflow.util;

import java.sql.Connection;
import java.sql.Statement;

/**
 * Migration-safe schema upgrades, applied automatically the first time a
 * feature that needs them is used, so existing installs keep working
 * without re-running database.sql:
 *   - settings table (owner's gym name + UPI ID for fee payments)
 *   - fee_schedule.status widened to VARCHAR(20) so it can hold
 *     'VERIFY_PENDING' (member paid via UPI, owner yet to verify)
 */
public class SchemaMigrator {

    private static volatile boolean done = false;

    public static void ensure() {
        if (done) return;
        synchronized (SchemaMigrator.class) {
            if (done) return;
            try (Connection con = DBConnection.getConnection();
                 Statement st = con.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS settings ("
                        + "id INT PRIMARY KEY, "
                        + "gym_name VARCHAR(100) NOT NULL DEFAULT 'GymFlow (Demo)', "
                        + "upi_id VARCHAR(100) NOT NULL DEFAULT 'gymflow@upi')");
                st.execute("INSERT IGNORE INTO settings (id, gym_name, upi_id) "
                        + "VALUES (1, 'GymFlow (Demo)', 'gymflow@upi')");
                st.execute("ALTER TABLE fee_schedule MODIFY status VARCHAR(20) "
                        + "NOT NULL DEFAULT 'PENDING'");
                done = true;
            } catch (Exception e) {
                // Leave done=false so the next request retries; the calling
                // DAO will surface its own error if the DB is unreachable.
                e.printStackTrace();
            }
        }
    }
}
