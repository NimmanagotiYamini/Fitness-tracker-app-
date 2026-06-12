import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class FitnessTrackerApp extends JFrame {

    JTextField exerciseField, durationField, caloriesField, stepsField;
    JTable table;
    DefaultTableModel model;
    JProgressBar progressBar;
    JLabel summaryLabel;

    Connection conn;

    public FitnessTrackerApp() {
        setTitle("Fitness Tracker App");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        connectDatabase();
        createTable();

        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        exerciseField = new JTextField();
        durationField = new JTextField();
        caloriesField = new JTextField();
        stepsField = new JTextField();

        inputPanel.add(new JLabel("Exercise Type"));
        inputPanel.add(exerciseField);

        inputPanel.add(new JLabel("Workout Duration (min)"));
        inputPanel.add(durationField);

        inputPanel.add(new JLabel("Calories Burned"));
        inputPanel.add(caloriesField);

        inputPanel.add(new JLabel("Steps"));
        inputPanel.add(stepsField);

        JButton addButton = new JButton("Add Activity");
        inputPanel.add(addButton);

        summaryLabel = new JLabel("Daily Progress");
        inputPanel.add(summaryLabel);

        model = new DefaultTableModel(
                new String[]{"ID", "Exercise", "Duration", "Calories", "Steps"}, 0);

        table = new JTable(model);

        progressBar = new JProgressBar(0, 10000);
        progressBar.setStringPainted(true);

        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(progressBar, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addActivity());

        loadData();

        setVisible(true);
    }

    private void connectDatabase() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:sqlite:fitness.db");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createTable() {
        try {
            Statement st = conn.createStatement();

            st.execute(
                    "CREATE TABLE IF NOT EXISTS activities (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "exercise TEXT," +
                            "duration INTEGER," +
                            "calories INTEGER," +
                            "steps INTEGER)"
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addActivity() {

        try {

            String exercise = exerciseField.getText();
            int duration = Integer.parseInt(durationField.getText());
            int calories = Integer.parseInt(caloriesField.getText());
            int steps = Integer.parseInt(stepsField.getText());

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO activities(exercise,duration,calories,steps) VALUES(?,?,?,?)");

            ps.setString(1, exercise);
            ps.setInt(2, duration);
            ps.setInt(3, calories);
            ps.setInt(4, steps);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Activity Added Successfully");

            clearFields();
            loadData();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Please Enter Valid Data");
        }
    }

    private void loadData() {

        try {

            model.setRowCount(0);

            Statement st = conn.createStatement();

            ResultSet rs = st.executeQuery(
                    "SELECT * FROM activities");

            int totalSteps = 0;
            int totalCalories = 0;

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("exercise"),
                        rs.getInt("duration"),
                        rs.getInt("calories"),
                        rs.getInt("steps")
                });

                totalSteps += rs.getInt("steps");
                totalCalories += rs.getInt("calories");
            }

            progressBar.setValue(Math.min(totalSteps, 10000));

            summaryLabel.setText(
                    "Total Steps: " + totalSteps +
                            " | Calories Burned: " + totalCalories
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearFields() {
        exerciseField.setText("");
        durationField.setText("");
        caloriesField.setText("");
        stepsField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FitnessTrackerApp::new);
    }
}