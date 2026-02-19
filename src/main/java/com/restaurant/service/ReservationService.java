package com.restaurant.service;

import java.sql.*;
import java.util.*;
import java.util.Date;

import com.restaurant.dao.*;
import com.restaurant.bean.*;
import com.restaurant.util.*;

public class ReservationService {

    private TableDAO tableDAO = new TableDAO();
    private ReservationDAO reservationDAO = new ReservationDAO();

    public Table viewTableDetails(String tableID) throws Exception {

        if (tableID == null || tableID.trim().isEmpty())
            throw new ValidationException("Table ID cannot be empty");

        Connection con = DBUtil.getDBConnection();

        try {
            return tableDAO.findTable(con, tableID);
        } finally {
            con.close();
        }
    }

    public List<Table> viewAllTables() throws Exception {

        Connection con = DBUtil.getDBConnection();

        try {
            return tableDAO.viewAllTables(con);
        } finally {
            con.close();
        }
    }

    public boolean addNewTable(Table table) throws Exception {

        if (table == null)
            throw new ValidationException("Table object is null");

        if (table.getTableID() == null || table.getTableID().trim().isEmpty())
            throw new ValidationException("Table ID required");

        if (table.getCapacity() <= 0)
            throw new ValidationException("Capacity must be greater than 0");

        Connection con = DBUtil.getDBConnection();

        try {

            // Check uniqueness
            Table existing = tableDAO.findTable(con, table.getTableID());
            if (existing != null)
                throw new ValidationException("Table ID already exists");

            boolean inserted = tableDAO.insertTable(con, table);

            con.commit();
            return inserted;

        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.close();
        }
    }

    public boolean removeTable(String tableID) throws Exception {

        if (tableID == null || tableID.trim().isEmpty())
            throw new ValidationException("Table ID required");

        Connection con = DBUtil.getDBConnection();

        try {

            // Check active reservations
            boolean hasActive = reservationDAO.hasActiveReservations(con, tableID);

            if (hasActive)
                throw new ActiveReservationException(
                        "Cannot remove table with ACTIVE reservations");

            boolean deleted = tableDAO.deleteTable(con, tableID);

            con.commit();
            return deleted;

        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.close();
        }
    }

    public boolean reserveTable(String tableID, String customerName,
                                int partySize, Date date, String time)
            throws Exception {

        if (tableID == null || tableID.trim().isEmpty())
            throw new ValidationException("Table ID required");

        if (customerName == null || customerName.trim().isEmpty())
            throw new ValidationException("Customer name required");

        if (partySize <= 0)
            throw new ValidationException("Invalid party size");

        if (date == null)
            throw new ValidationException("Reservation date required");

        if (time == null || time.trim().isEmpty())
            throw new ValidationException("Reservation time required");

        Connection con = DBUtil.getDBConnection();

        try {

            Table table = tableDAO.findTable(con, tableID);

            if (table == null)
                return false;

            if (!table.getStatus().equalsIgnoreCase("Available"))
                throw new TableUnavailableException("Table is unavailable");

            if (partySize > table.getCapacity())
                return false;
            boolean conflict = reservationDAO.checkSlotConflict(
                    con, tableID, date, time);

            if (conflict)
                throw new TableUnavailableException(
                        "Table already reserved for this slot");

            int id = reservationDAO.generateReservationID(con);

            Reservation r = new Reservation();
            r.setReservationID(id);
            r.setTableID(tableID);
            r.setCustomerName(customerName);
            r.setPartySize(partySize);
            r.setReservationDate(date);
            r.setReservationTime(time);
            r.setStatus("ACTIVE");

            reservationDAO.recordReservation(con, r);

            tableDAO.updateStatus(con, tableID, "Unavailable");

            con.commit();
            return true;

        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.close();
        }
    }

    public boolean cancelReservation(int reservationID) throws Exception {

        if (reservationID <= 0)
            throw new ValidationException("Invalid reservation ID");

        Connection con = DBUtil.getDBConnection();

        try {

            boolean cancelled = reservationDAO.cancelReservation(con, reservationID);

            con.commit();
            return cancelled;

        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.close();
        }
    }
}
