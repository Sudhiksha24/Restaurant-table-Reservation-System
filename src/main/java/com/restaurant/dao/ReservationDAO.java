package com.restaurant.dao;

import java.sql.*;
import java.util.Date;
import com.restaurant.bean.Reservation;

public class ReservationDAO {

    /* =========================================================
       1. GENERATE RESERVATION ID
    ========================================================== */
    public int generateReservationID(Connection con) throws Exception {

        String sql = "SELECT NVL(MAX(RESERVATION_ID),90000)+1 FROM RESERVATION_TBL";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            rs.next();
            return rs.getInt(1);
        }
    }

    /* =========================================================
       2. RECORD RESERVATION
    ========================================================== */
    public boolean recordReservation(Connection con, Reservation r) throws Exception {

        String sql = "INSERT INTO RESERVATION_TBL " +
                     "(RESERVATION_ID, TABLE_ID, CUSTOMER_NAME, PARTY_SIZE, " +
                     "RESERVATION_DATE, RESERVATION_TIME, STATUS) " +
                     "VALUES (?,?,?,?,?,?,?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, r.getReservationID());
            ps.setString(2, r.getTableID());
            ps.setString(3, r.getCustomerName());
            ps.setInt(4, r.getPartySize());
            ps.setDate(5, new java.sql.Date(r.getReservationDate().getTime()));
            ps.setString(6, r.getReservationTime());
            ps.setString(7, r.getStatus());

            return ps.executeUpdate() > 0;
        }
    }

    /* =========================================================
       3. CANCEL RESERVATION
    ========================================================== */
    public boolean cancelReservation(Connection con, int id) throws Exception {

        String sql = "UPDATE RESERVATION_TBL " +
                     "SET STATUS='CANCELLED' " +
                     "WHERE RESERVATION_ID=? AND STATUS='ACTIVE'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /* =========================================================
       4. CHECK ACTIVE RESERVATIONS (For Remove Table)
    ========================================================== */
    public boolean hasActiveReservations(Connection con, String tableID)
            throws Exception {

        String sql = "SELECT COUNT(*) FROM RESERVATION_TBL " +
                     "WHERE TABLE_ID=? AND STATUS='ACTIVE'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tableID);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /* =========================================================
       5. CHECK SLOT CONFLICT (Prevent Double Booking)
    ========================================================== */
    public boolean checkSlotConflict(Connection con,
                                     String tableID,
                                     Date date,
                                     String time)
            throws Exception {

        String sql = "SELECT COUNT(*) FROM RESERVATION_TBL " +
                     "WHERE TABLE_ID=? " +
                     "AND RESERVATION_DATE=? " +
                     "AND RESERVATION_TIME=? " +
                     "AND STATUS='ACTIVE'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tableID);
            ps.setDate(2, new java.sql.Date(date.getTime()));
            ps.setString(3, time);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}
