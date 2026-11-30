package view;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import controller.controller;
import model.coachreport;
import model.matchreport;
import model.teamreport;
import model.topplayer;

import java.util.List;

public class ReportPanel extends JPanel {
    private controller controller = new controller();

    private JComboBox<String> reportType = new JComboBox<>(new String[]{
            "Team Performance Report",
            "Coach Performance Report",
            "Top Scorer Report",
            "Match Results Report"
    });

    private JTextField yearField = new JTextField("2026", 5);
    private JLabel monthLabel = new JLabel("Month:");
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
        top.add(monthLabel);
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
        updateDateFields();

        reportType.addActionListener(e->{
            updateColumns();
            updateDateFields();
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

    private void updateDateFields()
    {
        int type = reportType.getSelectedIndex();
        boolean month = (type ==2 || type == 3);
        monthLabel.setVisible(month);
        monthBox.setVisible(month);
        revalidate();
        repaint();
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
        int month = monthBox.getSelectedIndex()+1;

        updateColumns();

        int type = reportType.getSelectedIndex();

        switch (type)
        {
            case 0: 
            List<teamreport> teams = controller.team_performance_report(year); 
            for (teamreport c : teams) {
                tableModel.addRow(new Object[] {
                    c.getschoolCode(),
                    c.getteamName(),
                    c.gettotalmatches(),
                    c.getwins(),
                    c.getlosses(),
                    c.getwinrate(),
                });
            }
            
            
            break;
            case 1: 
            List<coachreport> coaches = controller.coach_performance_report(year); 
            for (coachreport c : coaches) {
                tableModel.addRow(new Object[] {
                    c.getFullName(),
                    c.getTeamChampionships(),
                    c.getTeamName(),
                    c.getTotalMatches(),
                    c.getWins(),
                    c.getLosses(),
                    c.getWinRate()
                });
            }
            
            
            break;
                        case 2: 
            List<topplayer> players = controller.player_performance_report(year, month); 
            for (topplayer c : players) {
                tableModel.addRow(new Object[] {
                    c.getTopPlayer(),
                    c.getJerseyNum(),
                    c.getMatchDate(),
                    c.getHomeTeamcode(),
                    c.getAwayTeamcode(),

                });
            }
            break;
            case 3: 
            List<matchreport> matches = controller.match_performance_report(year, month); 
            for (matchreport c : matches) {
                tableModel.addRow(new Object[] {
                    c.getMatchDate(),
                    c.getHomeTeam(),
                    c.getAwayTeam(),
                    c.getHomeScore(),
                    c.getAwayScore(),
                    c.getWinner(),
                    c.getVenue(),
                    c.getRound(),
                    c.getTotalMatches(),
                });
            }
            
        }

        String period = "Year: " + year;
        
        if(reportType.getSelectedIndex() >= 2){
            period += " | Month: " + monthBox.getSelectedItem();
        }
        
        

        // Actual report rows will come from the backend
        status.setText(period + " | Pending database connection.");
    }
}
