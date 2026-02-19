package com.restaurant.dao;

import java.sql.*;
import java.util.*;
import com.restaurant.bean.Table;

public class TableDAO {

    /* =========================================================
       1. FIND TABLE BY ID
    ========================================================== */
    public Table findTable(Connection con, String tableID) throws Exception {

        String sql = "SELECT TABLE_ID, CAPACITY, LOCATION, STATUS " +
                     "FROM TABLE_TBL WHERE TABLE_ID=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tableID);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Table t = new Table();
                    t.setTableID(rs.getString("TABLE_ID"));
                    t.setCapacity(rs.getInt("CAPACITY"));
                    t.setLocation(rs.getString("LOCATION"));
                    t.setStatus(rs.getString("STATUS"));
                    return t;
                }
            }
        }
        return null;
    }

    /* =========================================================
       2. VIEW ALL TABLES
    ========================================================== */
    public List<Table> viewAllTables(Connection con) throws Exception {

        List<Table> list = new ArrayList<>();

        String sql = "SELECT TABLE_ID, CAPACITY, LOCATION, STATUS FROM TABLE_TBL";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Table t = new Table();
                t.setTableID(rs.getString("TABLE_ID"));
                t.setCapacity(rs.getInt("CAPACITY"));
                t.setLocation(rs.getString("LOCATION"));
                t.setStatus(rs.getString("STATUS"));

                list.add(t);
            }
        }

        return list;
    }

    /* =========================================================
       3. INSERT TABLE
    ========================================================== */
    public boolean insertTable(Connection con, Table table) throws Exception {

        String sql = "INSERT INTO TABLE_TBL " +
                     "(TABLE_ID, CAPACITY, LOCATION, STATUS) " +
                     "VALUES (?,?,?,?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, table.getTableID());
            ps.setInt(2, table.getCapacity());
            ps.setString(3, table.getLocation());
            ps.setString(4, table.getStatus());

            return ps.executeUpdate() > 0;
        }
    }

    /* =========================================================
       4. UPDATE STATUS
    ========================================================== */
    public boolean updateStatus(Connection con,
                                String tableID,
                                String status) throws Exception {

        String sql = "UPDATE TABLE_TBL SET STATUS=? WHERE TABLE_ID=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, tableID);

            return ps.executeUpdate() > 0;
        }
    }

    /* =========================================================
       5. DELETE TABLE
    ========================================================== */
    public boolean deleteTable(Connection con, String tableID) throws Exception {

        String sql = "DELETE FROM TABLE_TBL WHERE TABLE_ID=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tableID);
            return ps.executeUpdate() > 0;
        }
    }
}
