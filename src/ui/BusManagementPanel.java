package ui;

import dao.BusDAO;
import dao.RouteDAO;
import dao.TicketDAO;
import model.Bus;
import model.Route;
import util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BusManagementPanel extends JPanel {
    private final BusDAO   busDAO   = new BusDAO();
    private final RouteDAO routeDAO = new RouteDAO();
    private final TicketDAO tripDAO = new TicketDAO();

    public BusManagementPanel() {
        setLayout(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Buses",     busTab());
        tabs.addTab("Routes",    routeTab());
        tabs.addTab("Schedules", scheduleTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel busTab() {
        JTextField plate = new JTextField(); JTextField cap = new JTextField();
        JTextField drv   = new JTextField();
        JComboBox<String> type = new JComboBox<>(new String[]{"AC","Non-AC","Luxury","Mini"});

        DefaultTableModel m = new DefaultTableModel(new String[]{"ID","Plate","Capacity","Type","Status","Driver"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(m); UIConstants.styleTable(t);

        Runnable load = () -> { m.setRowCount(0); try { busDAO.getAll().forEach(b -> m.addRow(
            new Object[]{b.getId(),b.getPlate(),b.getCapacity(),b.getType(),b.getStatus(),b.getDriver()}));
        } catch (Exception ex) { JOptionPane.showMessageDialog(null, ex.getMessage()); } };
        load.run();

        JButton add = UIConstants.btn("Add Bus", UIConstants.GREEN);
        JButton del = UIConstants.btn("Delete",  UIConstants.RED);
        add.addActionListener(e -> {
            try { busDAO.add(plate.getText(), Integer.parseInt(cap.getText().trim()), (String)type.getSelectedItem(), drv.getText());
                plate.setText(""); cap.setText(""); drv.setText(""); load.run();
            } catch (Exception ex) { JOptionPane.showMessageDialog(null, ex.getMessage()); }
        });
        del.addActionListener(e -> {
            int row = t.getSelectedRow(); if (row < 0) { JOptionPane.showMessageDialog(null,"Select a bus."); return; }
            if (JOptionPane.showConfirmDialog(null,"Delete this bus?","Confirm",JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                try { busDAO.delete((int)m.getValueAt(row,0)); load.run(); } catch (Exception ex) { JOptionPane.showMessageDialog(null,ex.getMessage()); }
        });
        return buildTab(new JComponent[]{new JLabel("Plate"),plate,new JLabel("Capacity"),cap,new JLabel("Type"),type,new JLabel("Driver"),drv}, add, del, t);
    }

    private JPanel routeTab() {
        JTextField src=new JTextField(), dst=new JTextField(), dist=new JTextField(), fare=new JTextField(), time=new JTextField();

        DefaultTableModel m = new DefaultTableModel(new String[]{"ID","From","To","Dist(km)","Fare(Rs.)","Time"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(m); UIConstants.styleTable(t);

        Runnable load = () -> { m.setRowCount(0); try { routeDAO.getAll().forEach(r -> m.addRow(
            new Object[]{r.getId(),r.getSrc(),r.getDst(),r.getDist(),r.getFare(),r.getTime()}));
        } catch (Exception ex) { JOptionPane.showMessageDialog(null,ex.getMessage()); } };
        load.run();

        JButton add = UIConstants.btn("Add Route", UIConstants.GREEN);
        JButton del = UIConstants.btn("Delete",    UIConstants.RED);
        add.addActionListener(e -> {
            try { routeDAO.add(src.getText(),dst.getText(),Double.parseDouble(dist.getText().trim()),Double.parseDouble(fare.getText().trim()),time.getText());
                src.setText(""); dst.setText(""); dist.setText(""); fare.setText(""); time.setText(""); load.run();
            } catch (Exception ex) { JOptionPane.showMessageDialog(null,ex.getMessage()); }
        });
        del.addActionListener(e -> {
            int row = t.getSelectedRow(); if (row < 0) { JOptionPane.showMessageDialog(null,"Select a route."); return; }
            if (JOptionPane.showConfirmDialog(null,"Delete?","Confirm",JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                try { routeDAO.delete((int)m.getValueAt(row,0)); load.run(); } catch (Exception ex) { JOptionPane.showMessageDialog(null,ex.getMessage()); }
        });
        return buildTab(new JComponent[]{new JLabel("From"),src,new JLabel("To"),dst,new JLabel("Distance(km)"),dist,new JLabel("Fare(Rs.)"),fare,new JLabel("Travel Time"),time}, add, del, t);
    }

    private JPanel scheduleTab() {
        List<Bus>   buses;  try { buses   = busDAO.getAll();   } catch (Exception e) { buses   = new ArrayList<>(); }
        List<Route> routes; try { routes  = routeDAO.getAll(); } catch (Exception e) { routes  = new ArrayList<>(); }
        JComboBox<String> busC   = new JComboBox<>(buses.stream().map(Bus::toString).toArray(String[]::new));
        JComboBox<String> routeC = new JComboBox<>(routes.stream().map(Route::toString).toArray(String[]::new));
        JTextField dep = new JTextField("YYYY-MM-DD HH:MM");
        JTextField arr = new JTextField("YYYY-MM-DD HH:MM");

        DefaultTableModel m = new DefaultTableModel(new String[]{"ID","Bus","Route","Departure","Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(m); UIConstants.styleTable(t);

        Runnable load = () -> { m.setRowCount(0); try { tripDAO.allSchedules().forEach(m::addRow);
        } catch (Exception ex) { JOptionPane.showMessageDialog(null,ex.getMessage()); } };
        load.run();

        JButton add = UIConstants.btn("Add Schedule", UIConstants.GREEN);
        JButton del = UIConstants.btn("Delete",       UIConstants.RED);
        List<Bus> finalBuses = buses;
        List<Route> finalRoutes = routes;
        add.addActionListener(e -> {
            if (finalBuses.isEmpty()|| finalRoutes.isEmpty()) { JOptionPane.showMessageDialog(null,"Add buses and routes first."); return; }
            try { tripDAO.addSchedule(finalBuses.get(busC.getSelectedIndex()).getId(), finalRoutes.get(routeC.getSelectedIndex()).getId(), dep.getText(), arr.getText());
                dep.setText(""); arr.setText(""); load.run();
            } catch (Exception ex) { JOptionPane.showMessageDialog(null,ex.getMessage()); }
        });
        del.addActionListener(e -> {
            int row = t.getSelectedRow(); if (row < 0) { JOptionPane.showMessageDialog(null,"Select a schedule."); return; }
            if (JOptionPane.showConfirmDialog(null,"Delete?","Confirm",JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                try { tripDAO.deleteSchedule((int)m.getValueAt(row,0)); load.run(); } catch (Exception ex) { JOptionPane.showMessageDialog(null,ex.getMessage()); }
        });
        return buildTab(new JComponent[]{new JLabel("Bus"),busC,new JLabel("Route"),routeC,new JLabel("Departure"),dep,new JLabel("Arrival"),arr}, add, del, t);
    }

    private JPanel buildTab(JComponent[] formItems, JButton addBtn, JButton delBtn, JTable table) {
        JPanel form = new JPanel(); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        form.setPreferredSize(new Dimension(210, 0));
        for (JComponent c : formItems) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30)); c.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(c); form.add(Box.createVerticalStrut(5));
        }
        form.add(Box.createVerticalStrut(8));
        addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30)); addBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        delBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30)); delBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(addBtn); form.add(Box.createVerticalStrut(5)); form.add(delBtn);

        JPanel tab = new JPanel(new BorderLayout(8, 0));
        tab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tab.add(form, BorderLayout.WEST); tab.add(new JScrollPane(table), BorderLayout.CENTER);
        return tab;
    }
}
