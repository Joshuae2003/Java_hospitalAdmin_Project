package project_4;

import java.awt.*;
import java.awt.Point;
import java.util.ArrayList;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import org.bson.Document;

import com.mongodb.MongoClient;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class Doctors extends JFrame {
    private DefaultTableModel model;
    private JTable table;

    // Constructor for the Doctors class
    public Doctors() {
    	
    	// Set JFrame properties
    	setTitle("Menu");
        setLocation(new Point(500, 300));
        setSize(new Dimension(1920, 1080));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Create the welcome label and add it to the top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Welcome to the Medical Staff database");
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(welcomeLabel, BorderLayout.NORTH);
        add(topPanel, BorderLayout.NORTH);
        
        // Create the table selector combo box
        String[] tables = {"Patients", "Doctors"};
        JComboBox<String> tableSelector = new JComboBox<>(tables);
        tableSelector.setSelectedItem("Doctors");
        
        // Add an action listener to the combo box
        tableSelector.addActionListener(e -> {
            String selectedTable = (String) tableSelector.getSelectedItem();
            switch(selectedTable) {
                case "Patients":
                    // If "Patients" is selected, create a new mainTable object with "Patients" as the parameter
                    mainTable menu = new mainTable(selectedTable);
                    break;
                default:
                    // If anything else is selected, do nothing
                    break;
            }
        });
        JPanel comboPanel = new JPanel(new FlowLayout());
        comboPanel.add(tableSelector);
        topPanel.add(comboPanel, BorderLayout.SOUTH);
        
        // Add the top panel to the JFrame
        add(topPanel, BorderLayout.NORTH);
        
        // Connect to the MongoDB database
        MongoClient mongoClient = new MongoClient("localhost", 27017);
        MongoDatabase database = mongoClient.getDatabase("Hospital");
        MongoCollection<Document> collection = database.getCollection("Medical_Staff");

        // Retrieve the data from the collection
        FindIterable<Document> documents = collection.find();

        // Create a new DefaultTableModel for the JTable and add columns to it
        model = new DefaultTableModel();
        model.addColumn("Doctor ID");
        model.addColumn("Name");
        model.addColumn("Cellphone");
        model.addColumn("Gmail");
        model.addColumn("Department");
        model.addColumn("Availability");
        
        // Loop through the documents retrieved from the database and add rows to the model
        for (Document document : documents) {
        	String Doctor_ID = document.getString("Doctor_ID");
            String Doctor_Name = document.getString("Doctor_Name");
            String Phone_Number = document.getString("Phone_Number");
            String Gmail = document.getString("Gmail");
            String Department = document.getString("Department");
            String Availability = document.getString("Availability");
            model.addRow(new Object[] { Doctor_ID, Doctor_Name, Phone_Number, Gmail, Department, Availability});
        }
        
     // Create a JTable with the data from the DefaultTableModel and add it to a scroll pane
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Create a panel for buttons and add buttons to it
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout());

        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addData());

        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteData());

        JButton sortButton = new JButton("Sort");
        sortButton.addActionListener(e -> sortData());

        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));

        JButton filterButton = new JButton("Filter");
        filterButton.addActionListener(e -> filterData());

        JButton editButton = new JButton("Edit");
        editButton.addActionListener(e -> editData());

        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> resetData());

        // Add buttons to the bottom panel and add the panel to the JFrame
        bottomPanel.add(resetButton);
        bottomPanel.add(filterButton);
        bottomPanel.add(addButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(sortButton);
        bottomPanel.add(editButton);
        bottomPanel.add(exitButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Make the JFrame visible
        setVisible(true);
    }

    private void addData() {
        // Create a new MongoDB client and connect to the "Hospital" database
        MongoClient mongoClient = new MongoClient("localhost", 27017);
        MongoDatabase database = mongoClient.getDatabase("Hospital");

        // Get the "Patients" collection from the database
        MongoCollection<Document> collection = database.getCollection("Patients");

        // Prompt the user to enter data for the new patient
        String Patient_ID = JOptionPane.showInputDialog("Enter Patient ID:");
        String Name = JOptionPane.showInputDialog("Enter Name:");
        String Gender = JOptionPane.showInputDialog("Enter Gender:");
        String Cellphone = JOptionPane.showInputDialog("Enter Cellphone:");
        String Diagnosis = JOptionPane.showInputDialog("Enter Diagnosis:");
        Integer Amount_Billed = null;
        Integer Amount_Paid = null;
        boolean inputValid = false;
        // Validate that the amount fields contain integer values
        while (!inputValid) {
            try {
                Amount_Billed = Integer.parseInt(JOptionPane.showInputDialog("Enter Amount Billed:"));
                Amount_Paid = Integer.parseInt(JOptionPane.showInputDialog("Enter Amount Paid:"));
                inputValid = true;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Please enter an integer value.");
            }
        }
        Integer Amount_Remaining = Amount_Billed - Amount_Paid;
        String Insurance = JOptionPane.showInputDialog("Enter Insurance:");
        String Doctor_ID = JOptionPane.showInputDialog("Enter Doctor ID:");

        // Create a new MongoDB Document object to store the new patient data
        Document document = new Document();
        document.append("Patient_ID", Patient_ID);
        document.append("Name", Name);
        document.append("Gender", Gender);
        document.append("Cellphone", Cellphone);
        document.append("Diagnosis", Diagnosis);
        document.append("Amount_Billed", Amount_Billed);
        document.append("Amount_Paid", Amount_Paid);
        document.append("Amount_Remaining", Amount_Remaining);
        document.append("Insurance", Insurance);
        document.append("Doctor_ID", Doctor_ID);

        // Insert the new patient document into the "Patients" collection
        collection.insertOne(document);

        // Add the new patient data to the table view
        model.addRow(new Object[]{Patient_ID, Name, Gender, Cellphone, Diagnosis, Amount_Billed, Amount_Paid, Amount_Remaining, Insurance, Doctor_ID});

        // Close the MongoDB client connection
        mongoClient.close();
    }
    
    private void deleteData() {
        // Connect to the MongoDB server and database
        MongoClient mongoClient = new MongoClient("localhost", 27017);
        MongoDatabase database = mongoClient.getDatabase("Hospital");
        // Get the collection to delete data from
        MongoCollection<Document> collection = database.getCollection("Medical_Staff");

        // Get the indices of the selected rows in the JTable
        int[] selectedRows = table.getSelectedRows();
        // Loop over the selected rows in reverse order and delete each one from the database and the JTable
        for (int i = selectedRows.length - 1; i >= 0; i--) {
            String doctorID = (String) model.getValueAt(selectedRows[i], 0);
            // Delete the document from the collection that has the same Doctor_ID as the selected row
            collection.deleteOne(new Document("Doctor_ID", doctorID));
            // Remove the selected row from the JTable model
            model.removeRow(selectedRows[i]);
        }
    }
    
    private void sortData() {
        // Get the index of the selected column in the JTable
        int columnIndex = table.getSelectedColumn();
        if (columnIndex == -1) {
            JOptionPane.showMessageDialog(null, "Please select a column to sort.");
            return;
        }
        // Get the name of the selected column
        String columnName = table.getColumnName(columnIndex);
        // Create a TableRowSorter for the JTable model
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        // Set the sort keys for the TableRowSorter
        ArrayList<RowSorter.SortKey> sortKeys = new ArrayList<>();
        sortKeys.add(new RowSorter.SortKey(columnIndex, SortOrder.ASCENDING));
        sorter.setSortKeys(sortKeys);
        // Sort the JTable using the TableRowSorter
        sorter.sort();
    }
    
    private void filterData() {
        // Create a pop up window to prompt the user to select the column to filter by and enter the search term
        JPanel filterPanel = new JPanel(new GridLayout(0, 1));
        int numColumns = model.getColumnCount();
        String[] columnNames = new String[numColumns];
        for (int i = 0; i < numColumns; i++) {
            columnNames[i] = model.getColumnName(i);
        }
        JComboBox<String> columnComboBox = new JComboBox<>(columnNames);
        
        JTextField searchField = new JTextField();
        filterPanel.add(new JLabel("Select column to filter:"));
        filterPanel.add(columnComboBox);
        filterPanel.add(new JLabel("Enter search term:"));
        filterPanel.add(searchField);
        int result = JOptionPane.showConfirmDialog(null, filterPanel, "Filter Data", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        // Get the selected column and search term
        int columnIndex = columnComboBox.getSelectedIndex();
        String searchTerm = searchField.getText().toLowerCase();

        // Create a sorter and set it on the table
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // Create a filter to match the search term in the selected column
        sorter.setRowFilter(RowFilter.regexFilter("(?i)^" + searchTerm + "$", columnIndex));
    }
    
    private void editData() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "Please select a row to edit.");
            return;
        }

        // Retrieve the data from the selected row
        String Doctor_ID = (String) model.getValueAt(row, 0);
        String Doctor_Name = (String) model.getValueAt(row, 1);
        String Phone_Number = (String) model.getValueAt(row, 2);
        String Gmail = (String) model.getValueAt(row, 3);
        String Department = (String) model.getValueAt(row, 4);
        String Availability = (String) model.getValueAt(row, 5);

        // Prompt the user to edit the data
        JTextField Doctor_NameField = new JTextField(Doctor_Name);
        JTextField Phone_NumberField = new JTextField(Phone_Number);
        JTextField GmailField = new JTextField(Gmail);
        JTextField DepartmentField = new JTextField(Department);
        JTextField AvailabilityField = new JTextField(Availability);
        Object[] fields = {"Doctor Name:", Doctor_NameField, "Phone Number:", Phone_NumberField,
                "Gmail:", GmailField, "Department:", DepartmentField, "Availability:", AvailabilityField};
        int result = JOptionPane.showConfirmDialog(null, fields, "Edit Data", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            Doctor_Name = Doctor_NameField.getText();
            Phone_Number = Phone_NumberField.getText();
            Gmail = GmailField.getText();
            Department = DepartmentField.getText();
            Availability = AvailabilityField.getText();

            // Update the selected row with the edited data
            MongoClient mongoClient = new MongoClient("localhost", 27017);
            MongoDatabase database = mongoClient.getDatabase("Hospital");
            MongoCollection<Document> collection = database.getCollection("Medical_Staff");
            Document query = new Document("Doctor_ID", Doctor_ID);
            Document setData = new Document();
            setData.append("Doctor_Name", Doctor_Name);
            setData.append("Cellphone", Phone_Number);
            setData.append("Gmail", Gmail);
            setData.append("Department", Department);
            setData.append("Availability", Availability);
            Document update = new Document("$set", setData);
            collection.updateOne(query, update);

            // Refresh the table with the updated data
            FindIterable<Document> documents = collection.find();
            model.setRowCount(0);
            for (Document doc : documents) {
                String Doctor_ID1 = doc.getString("Doctor_ID");
                String Doctor_Name1 = doc.getString("Doctor_Name");
                String Phone_Number1 = doc.getString("Cellphone");
                String Gmail1 = doc.getString("Gmail");
                String Department1 = doc.getString("Department");
                String Availability1 = doc.getString("Availability");
                model.addRow(new Object[]{Doctor_ID1, Doctor_Name1, Phone_Number1, Gmail1, Department1, Availability1});
            }
        }
    }
    
    private void resetData() {
        // Clear any filters on the table
        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>)table.getRowSorter();
        sorter.setRowFilter(null);

        // Retrieve the data from the collection again
        MongoClient mongoClient = new MongoClient("localhost", 27017);
        MongoDatabase database = mongoClient.getDatabase("Hospital");
        MongoCollection<Document> collection = database.getCollection("Medical_Staff");
        FindIterable<Document> documents = collection.find();

        // Clear the current rows in the table
        model.setRowCount(0);

        // Add the new data to the table
        for (Document document : documents) {
        	String Doctor_ID = document.getString("Doctor_ID");
            String Doctor_Name = document.getString("Doctor_Name");
            String Phone_Number = document.getString("Phone_Number");
            String Gmail = document.getString("Gmail");
            String Department = document.getString("Department");
            String Availability = document.getString("Availability");
            model.addRow(new Object[] { Doctor_ID, Doctor_Name, Phone_Number, Gmail, Department, Availability});
        }

    }
}