import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ReportPanel extends JPanel {

    private JComboBox<String> reportType = new JComboBox<>(new String[]{
            "Team Performance Report",
            "Coach Performance Report",
            "Top Scorer Report",
            "Match Results Report"
    });

    private JTextField yearField = new JTextField("2026", 5);

     private JComboBox<String> monthBox = new JComboBox<>(new String[]{
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    });
    
   

    private DefaultTableModel tableModel = new DefaultTableModel(){
        public boolean isCellEditable(int row, int column){
            return false;
        }
    };

    private JTable table = new JTable(tableModel);

    private JLabel status = new JLabel(
            "Select a report and click Generate Report."
    );

    public ReportPanel(){
        setLayout(new BorderLayout(0, 8));
        setBackground(Theme.WHITE);

        JPanel top = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 8)
        );

        top.setBackground(Theme.WHITE);

        JButton generate = Theme.button("Generate Report", true);

        top.add(new JLabel("Report:"));
        top.add(reportType);
        top.add(new JLabel("Year:"));
        top.add(yearField);
        top.add(new JLabel("Month:"));
        top.add(monthBox);
        top.add(generate);

        add(top, BorderLayout.NORTH);

        // Report table
        table.setFont(Theme.font(13, Font.PLAIN));
        table.setRowHeight(45);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(Theme.font(13, Font.BOLD));
        table.getTableHeader().setBackground(Theme.TABLE_HEADER);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(
                BorderFactory.createLineBorder(Theme.LINE)
        );

        add(scroll, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        updateColumns();

        reportType.addActionListener(e->{
            updateColumns();
            status.setText("Select a report and click Generate Report.");
        });

        generate.addActionListener(e->generateReport());
    }

    // Change table columns depending on selected report
    private void updateColumns(){
        int type = reportType.getSelectedIndex();

        String[] columns;

        if(type == 0){
            columns = new String[]{
                    "School Code", "Team Name", "Total Matches",
                    "Wins", "Losses", "Win Rate"
            };
        }
        else if(type == 1){
            columns = new String[]{
                    "Coach Name", "Championships", "Team Name",
                    "Total Matches", "Wins", "Losses", "Win Rate"
            };
        }
        else if(type == 2){
            columns = new String[]{
                    "Top Player", "Jersey No.", "Match Date",
                    "Home Team", "Away Team"
            };
        }
        else{
            columns = new String[]{
                    "Match Date", "Home Team", "Away Team",
                    "Home Score", "Away Score", "Winner",
                    "Venue", "Round", "Total Matches"
            };
        }

        tableModel.setRowCount(0);
        tableModel.setColumnIdentifiers(columns);
    }

    private void generateReport(){
        int year;

        try{
            year = Integer.parseInt(yearField.getText().trim());

            if(year < 1 || year > 9999){
                throw new NumberFormatException();
            }
        }
        catch(NumberFormatException ex){
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid year.");
            return;
        }

        updateColumns();

        String period = "Year: " + year;
        
        if(reportType.getSelectedIndex() >= 2){
            period += " | Month: " + monthBox.getSelectedItem();
        }
        
        

        // Actual report rows will come from the backend
        status.setText(period + " | Pending database connection.");
    }
}
