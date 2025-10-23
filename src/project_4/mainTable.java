package project_4;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import com.mongodb.MongoClient;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import java.awt.*;
import java.util.*;

public class mainTable extends JFrame {

    private DefaultTableModel model;
    private JTable table;
    private JFrame menu;

    // Constructor for the mainTable class
    public mainTable(String username) {
        setTitle("Menu");
        setLocation(new Point(500, 300));
        setSize(new Dimension(1920, 1080));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Create a panel for the welcome message
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Welcome " + username);
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(welcomeLabel, BorderLayout.NORTH);
        add(topPanel, BorderLayout.NORTH);

        // Create a combo box to select the table to display
        String[] tables = {"Patients", "Doctors"};
        JComboBox<String> tableSelector = new JComboBox<>(tables);
        tableSelector.addActionListener(e -> {
            String selectedTable = (String) tableSelector.getSelectedItem();
            switch(selectedTable) {
                case "Doctors":
                    Doctors doctor_Table = new Doctors();
                    break;
                default:
                    // Do nothing
                    break;
            }
        });
        JPanel comboPanel = new JPanel(new FlowLayout());
        comboPanel.add(tableSelector);
        topPanel.add(comboPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Connect to the MongoDB database
        MongoClient mongoClient = new MongoClient("localhost", 27017);
        MongoDatabase database = mongoClient.getDatabase("Hospital");
        MongoCollection<Document> collection = database.getCollection("Patients");

        // Retrieve the data from the collection
        FindIterable<Document> documents = collection.find();

        // Create a JTable and fill it with data
        model = new DefaultTableModel();
        model.addColumn("Patient ID");
        model.addColumn("Name");
        model.addColumn("Gender");
        model.addColumn("Cellphone");
        model.addColumn("Diagnosis");
        model.addColumn("Amount Billed");
        model.addColumn("Amount paid");
        model.addColumn("Amount Standing");
        model.addColumn("Insurance");
        model.addColumn("Doctor ID");

        try {
            for (Document document : collection.find()) {
                String Patient_ID = document.getString("Patient_ID");
                String Name = document.getString("Name");
                String Gender = document.getString("Gender");
                String Cellphone = document.getString("Cellphone");
                String Diagnosis = document.getString("Diagnosis");
                Integer Amount_Billed = document.getInteger("Amount_Billed");
                Integer Amount_Paid = document.getInteger("Amount_Paid");
                Integer Amount_Remaining = document.getInteger("Amount_Remaining");
                String Insurance = document.getString("Insurance");
                String Doctor_ID = document.getString("Doctor_ID");
                model.addRow(new Object[]{Patient_ID, Name, Gender, Cellphone, Diagnosis, Amount_Billed, Amount_Paid, Amount_Remaining, Insurance, Doctor_ID});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error retrieving data from database: " + e.getMessage());
        } finally {
            mongoClient.close(); // Close the MongoClient object after use to avoid memory leaks
        }
       
     // Create a new JTable object with the specified model
        table = new JTable(model);
        // Create a new JScrollPane that wraps around the JTable object
        JScrollPane scrollPane = new JScrollPane(table);
        // Add the JScrollPane to the CENTER of the current container
        add(scrollPane, BorderLayout.CENTER);

        // Create a new JPanel to hold the buttons
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout());

        // Create a new JButton with the label "Add" and attach an ActionListener
        // that calls the addData() method when clicked
        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addData());

        // that calls the deleteData() method when clicked
        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteData());

        // that calls the sortData() method when clicked
        JButton sortButton = new JButton("Sort");
        sortButton.addActionListener(e -> sortData());

        // that exits the program when clicked
        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));

        // that calls the filterData() method when clicked
        JButton filterButton = new JButton("Filter");
        filterButton.addActionListener(e -> filterData());

        // that calls the editData() method when clicked
        JButton editButton = new JButton("Edit");
        editButton.addActionListener(e -> editData());

        // that calls the resetData() method when clicked
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> resetData());

        // Add the buttons to the bottom panel
        bottomPanel.add(resetButton);
        bottomPanel.add(filterButton);
        bottomPanel.add(addButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(sortButton);
        bottomPanel.add(editButton);
        bottomPanel.add(exitButton);

        // Add the bottom panel to the SOUTH of the current container
        add(bottomPanel, BorderLayout.SOUTH);

        // Set the visibility of the container to true
        setVisible(true);


    }
   
    private void addData() {
        // Connect to the MongoDB database
        MongoClient mongoClient = new MongoClient("localhost", 27017);
        MongoDatabase database = mongoClient.getDatabase("Hospital");
        MongoCollection<Document> collection = database.getCollection("Patients");
           
        // Get user input for the new row to add to the table
        Vector<String> data = new Vector<String>();
        data.add(JOptionPane.showInputDialog("Enter Patient ID:"));
        data.add(JOptionPane.showInputDialog("Enter Name:"));
        data.add(JOptionPane.showInputDialog("Enter Gender:"));
        data.add(JOptionPane.showInputDialog("Enter Cellphone:"));
        data.add(JOptionPane.showInputDialog("Enter Diagnosis:"));
        data.add(JOptionPane.showInputDialog("Enter Amount Billed:"));
        data.add(JOptionPane.showInputDialog("Enter Amount Paid:"));
        data.add(JOptionPane.showInputDialog("Enter Amount Remaining:"));
        data.add(JOptionPane.showInputDialog("Enter Insurance:"));
        data.add(JOptionPane.showInputDialog("Enter Doctor ID:"));
           
        // Create a new document with the user input data and insert it into the database
        Document doc = new Document("Patient_ID", data.get(0))
            .append("Name", data.get(1))
            .append("Gender", data.get(2))
            .append("Cellphone", data.get(3))
            .append("Diagnosis", data.get(4))
            .append("Amount_Billed", Integer.parseInt(data.get(5)))
            .append("Amount_Paid", Integer.parseInt(data.get(6)))
            .append("Amount_Remaining", Integer.parseInt(data.get(7)))
            .append("Insurance", data.get(8))
            .append("Doctor_ID", data.get(9));
        collection.insertOne(doc);
           
        // Add the new row to the table
        model.addRow(data);
       
        // Repaint the table to show the new data
        table.repaint();
    }
   
    private void deleteData() {
        // Create a new MongoClient object to connect to the MongoDB instance running on localhost
        MongoClient mongoClient = new MongoClient("localhost", 27017);
        // Get a reference to the "Hospital" database
        MongoDatabase database = mongoClient.getDatabase("Hospital");
        // Get a reference to the "Patients" collection in the "Hospital" database
        MongoCollection<Document> collection = database.getCollection("Patients");
       
        // Get the indices of the selected rows in the JTable
        int[] selectedRows = table.getSelectedRows();
        // Iterate through the selected rows in reverse order
        for (int i = selectedRows.length - 1; i >= 0; i--) {
            // Get the patient ID of the selected row
            String patientID = (String) model.getValueAt(selectedRows[i], 0);
            // Delete the corresponding document from the "Patients" collection
            collection.deleteOne(new Document("Patient_ID", patientID));
            // Remove the selected row from the JTable
            model.removeRow(selectedRows[i]);
        }
    }
       
    private void sortData() {
        // Get the index of the selected column in the JTable
        int columnIndex = table.getSelectedColumn();
        // If no column is selected, show an error message and return
        if (columnIndex == -1) {
            JOptionPane.showMessageDialog(null, "Please select a column to sort.");
            return;
        }
        // Get the name of the selected column
        String columnName = table.getColumnName(columnIndex);
        // Create a new TableRowSorter with the current table model
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        // Set the TableRowSorter as the row sorter for the JTable
        table.setRowSorter(sorter);
        // Create a list of sort keys with the selected column and ascending order
        ArrayList<RowSorter.SortKey> sortKeys = new ArrayList<>();
        sortKeys.add(new RowSorter.SortKey(columnIndex, SortOrder.ASCENDING));
        // Set the sort keys for the TableRowSorter
        sorter.setSortKeys(sortKeys);
        // Sort the JTable using the TableRowSorter
        sorter.sort();
    }
   
    private void filterData() {
        // Create a pop-up window to prompt the user to select the column to filter by and enter the search term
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
        // Get the selected row
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to edit.");
            return;
        }

        // Get the values of each column in the selected row
        String patientId = (String) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        String gender = (String) model.getValueAt(row, 2);
        String cellphone = (String) model.getValueAt(row, 3);
        String diagnosis = (String) model.getValueAt(row, 4);
        int amountBilled = (int) model.getValueAt(row, 5);
        int amountPaid = (int) model.getValueAt(row, 6);
        int amountStanding = (int) model.getValueAt(row, 7);
        String insurance = (String) model.getValueAt(row, 8);
        String doctorId = (String) model.getValueAt(row, 9);

        // Create text fields to edit each value
        JTextField patientIdField = new JTextField(patientId);
        JTextField nameField = new JTextField(name);
        JTextField genderField = new JTextField(gender);
        JTextField cellphoneField = new JTextField(cellphone);
        JTextField diagnosisField = new JTextField(diagnosis);
        JTextField amountBilledField = new JTextField(String.valueOf(amountBilled));
        JTextField amountPaidField = new JTextField(String.valueOf(amountPaid));
        JTextField amountStandingField = new JTextField(String.valueOf(amountStanding));
        JTextField insuranceField = new JTextField(insurance);
        JTextField doctorIdField = new JTextField(doctorId);

        // Create a dialog to show the text fields
        Object[] message = {
                "Patient ID:", patientIdField,
                "Name:", nameField,
                "Gender:", genderField,
                "Cellphone:", cellphoneField,
                "Diagnosis:", diagnosisField,
                "Amount Billed:", amountBilledField,
                "Amount Paid:", amountPaidField,
                "Amount Standing:", amountStandingField,
                "Insurance:", insuranceField,
                "Doctor ID:", doctorIdField
        };
        int option = JOptionPane.showConfirmDialog(this, message, "Edit Data", JOptionPane.OK_CANCEL_OPTION);

        // If the user clicks OK, update the values in the table model with the values from the text fields
        if (option == JOptionPane.OK_OPTION) {
            model.setValueAt(patientIdField.getText(), row, 0);
            model.setValueAt(nameField.getText(), row, 1);
            model.setValueAt(genderField.getText(), row, 2);
            model.setValueAt(cellphoneField.getText(), row, 3);
            model.setValueAt(diagnosisField.getText(), row, 4);
            model.setValueAt(Integer.parseInt(amountBilledField.getText()), row, 5);
            model.setValueAt(Integer.parseInt(amountPaidField.getText()),row, 6);
            model.setValueAt(Integer.parseInt(amountStandingField.getText()), row, 7);
            model.setValueAt(insuranceField.getText(), row, 8);
            model.setValueAt(doctorIdField.getText(), row, 9);
        }
    }
   
    private void resetData() {
        // Clear any filters on the table
        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>)table.getRowSorter();
        sorter.setRowFilter(null);

        // Retrieve the data from the collection again
        MongoClient mongoClient = new MongoClient("localhost", 27017);
        MongoDatabase database = mongoClient.getDatabase("Hospital");
        MongoCollection<Document> collection = database.getCollection("Patients");
        FindIterable<Document> documents = collection.find();

        // Clear the current rows in the table
        model.setRowCount(0);

        // Add the new data to the table
        for (Document doc : documents) {
            // Retrieve the patient information from the database
            String patientID = doc.getString("Patient_ID");
            String name = doc.getString("Name");
            String gender = doc.getString("Gender");
            String cellphone = doc.getString("Cellphone");
            String diagnosis = doc.getString("Diagnosis");
            Integer amountBilled = doc.getInteger("Amount_Billed");
            Integer amountPaid = doc.getInteger("Amount_Paid");
            Integer amountRemaining = doc.getInteger("Amount_Remaining");
            String insurance = doc.getString("Insurance");
            String doctorID = doc.getString("Doctor_ID");

            // Add the patient information to the table
            model.addRow(new Object[] {
                patientID, name, gender, cellphone, diagnosis, amountBilled, amountPaid, amountRemaining, insurance, doctorID
            });
        }
    }
}