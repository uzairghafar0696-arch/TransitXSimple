package ui;

import auth.SessionManager;
import dao.TicketDAO;
import exception.DatabaseException;
import exception.ValidationException;
import util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PassengerPanel extends JPanel {
    private final JTextField fromF = new JTextField(10);
    private final JTextField toF   = new JTextField(10);
    private final JComboBox<String> typeC = new JComboBox<>(new String[]{"ALL","AC","Non-AC","Luxury","Mini"});

    private final DefaultTableModel tripsM = new DefaultTableModel(
        new String[]{"#","Bus","Type","From","To","Fare(Rs.)","Departure","Arrival","Duration","Seats Left"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel myM = new DefaultTableModel(
        new String[]{"Ticket No.","Route","Departure","Seat","Status","Fare"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JTable tripsT = new JTable(tripsM);
    private final JTable myT    = new JTable(myM);
    private int[] schedIds = {};
    private final int uid = SessionManager.get().getUserId();
    private final TicketDAO dao = new TicketDAO();

    public PassengerPanel() {
        setLayout(new BorderLayout(0, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        searchBar.add(new JLabel("From:")); searchBar.add(fromF);
        searchBar.add(new JLabel("To:"));   searchBar.add(toF);
        searchBar.add(new JLabel("Type:")); searchBar.add(typeC);
        JButton search  = UIConstants.btn("Search",   UIConstants.BLUE);
        JButton showAll = UIConstants.btn("Show All", UIConstants.GRAY);
        search.addActionListener(e  -> loadTrips(fromF.getText().trim(), toF.getText().trim(),
            typeC.getSelectedIndex() == 0 ? "ALL" : (String) typeC.getSelectedItem()));
        showAll.addActionListener(e -> { fromF.setText(""); toF.setText(""); typeC.setSelectedIndex(0); loadTrips("","","ALL"); });
        searchBar.add(search); searchBar.add(showAll);
        add(searchBar, BorderLayout.NORTH);

        UIConstants.styleTable(tripsT); UIConstants.styleTable(myT);

        JButton book   = UIConstants.btn("Book Selected Trip", UIConstants.GREEN);
        JButton cancel = UIConstants.btn("Cancel Booking",     UIConstants.RED);
        JButton ref    = UIConstants.btn("Refresh",            UIConstants.BLUE);
        book.addActionListener(e   -> bookTrip());
        cancel.addActionListener(e -> cancelBooking());
        ref.addActionListener(e    -> { loadTrips("","","ALL"); loadMyTickets(); });

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
        topRow.add(new JLabel("Available Trips:")); topRow.add(book);
        JPanel tripsPanel = new JPanel(new BorderLayout(0, 4));
        tripsPanel.add(topRow, BorderLayout.NORTH);
        tripsPanel.add(new JScrollPane(tripsT), BorderLayout.CENTER);

        JPanel botRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
        botRow.add(new JLabel("My Tickets:")); botRow.add(cancel); botRow.add(ref);
        JPanel myPanel = new JPanel(new BorderLayout(0, 4));
        myPanel.add(botRow, BorderLayout.NORTH);
        myPanel.add(new JScrollPane(myT), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tripsPanel, myPanel);
        split.setDividerLocation(290);
        add(split, BorderLayout.CENTER);

        try { loadTrips("","","ALL"); } catch (Exception ignored) {}
        try { loadMyTickets(); } catch (Exception ignored) {}
    }

    private void loadTrips(String from, String to, String type) {
        tripsM.setRowCount(0);
        List<Object[]> list = dao.getTrips(from, to, type);
        schedIds = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            Object[] s = list.get(i);
            schedIds[i] = (int) s[0];
            tripsM.addRow(new Object[]{i+1, s[1], s[2], s[3], s[4],
                String.format("%.0f", (double)s[5]), s[6], s[7], s[8], s[9]});
        }
    }

    private void bookTrip() {
        int row = tripsT.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a trip first."); return; }
        String route = tripsM.getValueAt(row,3) + " to " + tripsM.getValueAt(row,4);
        if (JOptionPane.showConfirmDialog(this, "Book: " + route + "\nFare: Rs." + tripsM.getValueAt(row,5),
            "Confirm Booking", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            String no = dao.book(uid, schedIds[row]);
            JOptionPane.showMessageDialog(this, "Ticket booked! Number: " + no);
            loadTrips("","","ALL"); loadMyTickets();
        } catch (ValidationException | DatabaseException e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
    }

    private void loadMyTickets() {
        myM.setRowCount(0);
        List<Object[]> list = dao.myTickets(uid);
        for (int i = 0; i < list.size(); i++) {
            Object[] b = list.get(i);
            myT.putClientProperty("id_" + i, b[0]);
            myM.addRow(new Object[]{b[1], b[2], b[3], b[4], b[5], b[6]});
        }
    }

    private void cancelBooking() {
        int row = myT.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a ticket to cancel."); return; }
        Object val = myT.getClientProperty("id_" + row);
        if (!(val instanceof Integer)) { JOptionPane.showMessageDialog(this, "Could not identify ticket."); return; }
        if (!"CONFIRMED".equals(myM.getValueAt(row, 4))) { JOptionPane.showMessageDialog(this, "Only CONFIRMED tickets can be cancelled."); return; }
        if (JOptionPane.showConfirmDialog(this, "Cancel ticket " + myM.getValueAt(row,0) + "?",
            "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (dao.cancel((int) val, uid)) { JOptionPane.showMessageDialog(this, "Booking cancelled."); loadTrips("","","ALL"); loadMyTickets(); }
        else JOptionPane.showMessageDialog(this, "Could not cancel. It may already be cancelled.");
    }
}
