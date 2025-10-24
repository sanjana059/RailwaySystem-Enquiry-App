package com.railway.app;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Simple Railway Management System (Simple Version)
 * - One file: RailwayApp.java
 * - Basic features: add train, book ticket, view bookings
 * - Save/Run instructions included in README
 */

public class RailwayApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new RailwayGUI().createAndShowGUI();
        });
    }
}

class Train {
    private final String id;
    private final String number;
    private final String name;
    private int seats;

    public Train(String number, String name, int seats) {
        this.id = UUID.randomUUID().toString();
        this.number = number;
        this.name = name;
        this.seats = seats;
    }

    public String getId() { return id; }
    public String getNumber() { return number; }
    public String getName() { return name; }
    public int getSeats() { return seats; }
    public void setSeats(int s) { this.seats = s; }
}

class Booking {
    private final String id;
    private final String trainId;
    private final String passenger;
    private final int seatsBooked;

    public Booking(String trainId, String passenger, int seatsBooked) {
        this.id = UUID.randomUUID().toString();
        this.trainId = trainId;
        this.passenger = passenger;
        this.seatsBooked = seatsBooked;
    }

    public String getId() { return id; }
    public String getTrainId() { return trainId; }
    public String getPassenger() { return passenger; }
    public int getSeatsBooked() { return seatsBooked; }
}

class DataManager {
    private final List<Train> trains = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();

    public synchronized void addTrain(Train t) { trains.add(t); }
    public synchronized List<Train> getTrains() { return new ArrayList<>(trains); }
    public synchronized List<Booking> getBookings() { return new ArrayList<>(bookings); }

    public synchronized boolean book(String trainId, String passenger, int seats) {
        for (Train t : trains) {
            if (t.getId().equals(trainId)) {
                if (seats <= 0 || t.getSeats() < seats) return false;
                t.setSeats(t.getSeats() - seats);
                bookings.add(new Booking(trainId, passenger, seats));
                return true;
            }
        }
        return false;
    }
}

class RailwayGUI {
    private final DataManager dm = new DataManager();
    private JFrame frame;
    private DefaultTableModel trainsModel;
    private DefaultTableModel bookingsModel;
    private JComboBox<ComboItem> comboTrains;

    public void createAndShowGUI() {
        frame = new JFrame("Simple Railway App");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 450);
        frame.setLocationRelativeTo(null);

        // sample data
        dm.addTrain(new Train("12001", "Shatabdi Express", 50));
        dm.addTrain(new Train("12627", "Rajdhani Express", 80));

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Manage Trains", manageTrainsPanel());
        tabs.add("Book Ticket", bookPanel());
        tabs.add("View Bookings", viewBookingsPanel());

        frame.add(tabs);
        refreshAll();
        frame.setVisible(true);
    }

    private JPanel manageTrainsPanel() {
        JPanel p = new JPanel(new BorderLayout(8,8));
        JPanel top = new JPanel(new GridLayout(2,5,6,6));
        JTextField tfNo = new JTextField();
        JTextField tfName = new JTextField();
        JTextField tfSeats = new JTextField();
        JButton btnAdd = new JButton("Add Train");
        top.add(new JLabel("Number")); top.add(new JLabel("Name")); top.add(new JLabel("Seats"));
        top.add(new JLabel("")); top.add(new JLabel(""));
        top.add(tfNo); top.add(tfName); top.add(tfSeats); top.add(btnAdd); top.add(new JLabel(""));
        p.add(top, BorderLayout.NORTH);

        String[] cols = {"ID","Number","Name","Seats"};
        trainsModel = new DefaultTableModel(cols,0) {
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        JTable table = new JTable(trainsModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            try {
                String no = tfNo.getText().trim();
                String name = tfName.getText().trim();
                int s = Integer.parseInt(tfSeats.getText().trim());
                if (no.isEmpty() || name.isEmpty()) { JOptionPane.showMessageDialog(frame,"Fill all fields"); return; }
                dm.addTrain(new Train(no,name,s));
                tfNo.setText(""); tfName.setText(""); tfSeats.setText("");
                refreshAll();
            } catch (Exception ex) { JOptionPane.showMessageDialog(frame,"Invalid seats number"); }
        });

        return p;
    }

    private JPanel bookPanel() {
        JPanel p = new JPanel(new BorderLayout(8,8));
        JPanel form = new JPanel(new GridLayout(4,2,6,6));
        comboTrains = new JComboBox<>();
        JTextField tfPassenger = new JTextField();
        JTextField tfSeats = new JTextField();
        JButton btnBook = new JButton("Book");

        form.add(new JLabel("Select Train")); form.add(comboTrains);
        form.add(new JLabel("Passenger Name")); form.add(tfPassenger);
        form.add(new JLabel("Seats")); form.add(tfSeats);
        form.add(new JLabel("")); form.add(btnBook);
        p.add(form, BorderLayout.NORTH);

        bookingsModel = new DefaultTableModel(new String[]{"ID","TrainNo","Passenger","Seats"},0) {
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        JTable btable = new JTable(bookingsModel);
        p.add(new JScrollPane(btable), BorderLayout.CENTER);

        btnBook.addActionListener(e -> {
            ComboItem item = (ComboItem) comboTrains.getSelectedItem();
            if (item == null) return;
            String passenger = tfPassenger.getText().trim();
            int s;
            try { s = Integer.parseInt(tfSeats.getText().trim()); }
            catch (Exception ex) { JOptionPane.showMessageDialog(frame,"Invalid seats"); return; }
            if (passenger.isEmpty()) { JOptionPane.showMessageDialog(frame,"Enter passenger"); return; }
            boolean ok = dm.book(item.id, passenger, s);
            if (ok) {
                JOptionPane.showMessageDialog(frame,"Booking success");
                tfPassenger.setText(""); tfSeats.setText("");
                refreshAll();
            } else JOptionPane.showMessageDialog(frame,"Booking failed (not enough seats)");
        });

        return p;
    }

    private JPanel viewBookingsPanel() {
        JPanel p = new JPanel(new BorderLayout(8,8));
        JTable tbl = new JTable(bookingsModel);
        p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }

    private void refreshAll() {
        // refresh trains table
        if (trainsModel != null) {
            trainsModel.setRowCount(0);
            for (Train t : dm.getTrains()) {
                trainsModel.addRow(new Object[]{t.getId(), t.getNumber(), t.getName(), t.getSeats()});
            }
        }
        // refresh combo
        if (comboTrains != null) {
            comboTrains.removeAllItems();
            for (Train t : dm.getTrains()) {
                comboTrains.addItem(new ComboItem(t.getId(), t.getNumber()+" - "+t.getName()+" ("+t.getSeats()+" seats)"));
            }
        }
        // refresh bookings
        if (bookingsModel != null) {
            bookingsModel.setRowCount(0);
            for (Booking b : dm.getBookings()) {
                Train t = null;
                for (Train x : dm.getTrains()) if (x.getId().equals(b.getTrainId())) { t = x; break; }
                String trainNo = t != null ? t.getNumber() : "-";
                bookingsModel.addRow(new Object[]{b.getId(), trainNo, b.getPassenger(), b.getSeatsBooked()});
            }
        }
    }
}

class ComboItem {
    public String id;
    public String label;
    public ComboItem(String id, String label){ this.id = id; this.label = label; }
    @Override public String toString(){ return label; }
}
