// importing required libraries
package project_4;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class project {

    public static void main(String[] args) {

        // creating a JPanel class to hold the user interface
        JPanel panel = new JPanel();
        panel.setLayout(null);

        // creating a JFrame class to hold the panel and display the user interface
        JFrame frame = new JFrame();
        frame.setTitle("LOGIN PAGE");  // setting title of the JFrame

        frame.setLocation(new Point(500, 300));  // setting the location of the JFrame on screen
        frame.add(panel);  // adding the panel to the JFrame
        frame.setSize(new Dimension(400, 200));  // setting the size of the JFrame
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // setting the close operation when user clicks the close button

        // creating a JLabel to show the username label
        JLabel label = new JLabel("Username");
        label.setBounds(100, 8, 70, 20);
        panel.add(label);

        // creating a JTextField to get the username from the user
        JTextField username = new JTextField();
        username.setBounds(100, 27, 193, 28);
        panel.add(username);

        // creating a JLabel to show the password label
        JLabel password1 = new JLabel("Password");
        password1.setBounds(100, 55, 70, 20);
        panel.add(password1);

        // creating a JPasswordField to get the password from the user
        JPasswordField Password = new JPasswordField();
        Password.setBounds(100, 75, 193, 28);
        panel.add(Password);

        // creating a JButton to handle the login action
        JButton loginButton = new JButton("Login");
        loginButton.setBounds(100, 110, 90, 25);
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(Color.BLACK);
        loginButton.addActionListener(new project_4(label, username, loginButton, Password, frame));  // adding action listener to the button
        panel.add(loginButton);

        // creating a JButton to handle the exit action
        JButton exitButton = new JButton("Exit");
        exitButton.setBounds(203, 110, 90, 25);
        exitButton.setForeground(Color.WHITE);
        exitButton.setBackground(Color.BLACK);
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);  // exiting the application
            }
        });
        panel.add(exitButton);  // adding the button to the panel

        // loading the image to be displayed on the panel
        ImageIcon imageIcon = new ImageIcon("hospital.jpg");

        // creating a JLabel to display the image
        JLabel imageLabel = new JLabel(imageIcon);
        imageLabel.setBounds(0, 0, imageIcon.getIconWidth(), imageIcon.getIconHeight());

        // adding the image label to the panel
        panel.add(imageLabel);

        frame.setVisible(true);  // displaying the JFrame
    }
}

// Implementing an action event listener class with conditional statement
class project_4 implements ActionListener {

 // Declare instance variables
 private JLabel password1, label;
 private JTextField username;
 private JButton loginButton;
 private JPasswordField Password;
 private JFrame loginFrame;

 // Constructor for initilization 
 public project_4(JLabel password1, JTextField username, JButton loginButton, JPasswordField password, JFrame loginFrame) {
     this.password1 = password1;
     this.username = username;
     this.loginButton = loginButton;
     Password = password;
     this.loginFrame = loginFrame;
 }

 // Override the actionPerformed method of the ActionListener interface
 @Override
 public void actionPerformed(ActionEvent e) {

     // Get the text entered in the Username and Password fields
     String Username = username.getText();
     String Password1 = Password.getText();

     // Check if the entered username and password match a specific value
     if (Username.equals("joshua") && Password1.equals("123")) {

         // Show a pop-up message indicating that login was successful
         JOptionPane.showMessageDialog(null, "Login Successful");

         // Close the login window
         loginFrame.dispose();

         // Create and show the mainTable window with the logged-in user's username
         mainTable menu = new mainTable(Username);
         menu.setVisible(true);

     } else {

         // Show a pop-up message indicating that the entered username or password is incorrect
         JOptionPane.showMessageDialog(null, "Username or Password mismatch ");
     }
 }
}