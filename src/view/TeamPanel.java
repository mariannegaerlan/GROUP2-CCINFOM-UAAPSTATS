package view;

import javax.swing.*;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays; 
import controller.controller;
import model.team;

// draft or placeholder lang 
public class TeamPanel extends Theme.BaseTablePanel {
    private controller controller = new controller();

    private static String[][] loadTeamRows()
    {
        controller controller = new controller();
        List<team> teams = controller.viewTeams();
        String[][] record = new String[teams.size()][5];

        for (int i = 0; i< teams.size(); i++)
        {
            team t = teams.get(i);
            record[i][0] = t.getSchoolCode();
            record[i][1] = t.getTeamName();
            record[i][2] = String.valueOf(t.getYear());
            record[i][3] = String.valueOf(t.getCoachID());
            record[i][4] = String.valueOf(t.getTeamChampionships());

        }
        return record;

    }

    @Override 
    protected boolean insertRecord(String[] values)
    {
        try
        {
            return controller.team_insert(values[0], values[1], Integer.parseInt(values[2]),Integer.parseInt(values[3]),Integer.parseInt(values[4]));
            
        }
        catch (NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this, "Please enter the proper values.");
            return false;
        }
    }

    @Override 
    protected boolean updateRecord(String[] oldvalues, String[] newvalues)
    {
        try
        {
            return controller.team_update(oldvalues[0], newvalues[1], Integer.parseInt(newvalues[2]), Integer.parseInt(newvalues[3]), Integer.parseInt(newvalues[4]));
        }
        catch (NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this, "Please enter the proper values.");
            return false;
        }
    }
    @Override 
    protected boolean deleteRecord(String[] values)
    {
        return controller.team_delete(values[0]);
    }

    public void updateCoachID(String schoolCode, int newCoachID)
    {
        for (String[] row: rows)
        {
            if (row[0].equalsIgnoreCase(schoolCode))
            {
                row[3] = String.valueOf(newCoachID);
                break;
            }
        }
        refreshRows();
    }

    public TeamPanel() {
        super("Teams",
                new String[] {"School Code", "Team Name", "Year", "Coach ID", "Team Championships"},
                loadTeamRows());
    }
      protected void addCustomMenuItems(JPopupMenu menu){
        menu.addSeparator();

        //view newest schools that entered the league after 1938(non founders)
        JMenuItem nonFounder = new JMenuItem("Non Founders"); 
        nonFounder.addActionListener(e->{
                int yearCol = getColumnIndex("Year"); 
                setFilterRule(row->{
                    try{
                        int year = Integer.parseInt(row[yearCol].trim());
                        return year>1938;
                    }
                    catch(NumberFormatException ex){
                        return false; 
                    }
                });
        }); 
        menu.add(nonFounder);

        //view top 3 schools with the most championships 
        JMenuItem topChampion = new JMenuItem("Top 3 schools"); 
        topChampion.addActionListener(e->{
            int championCol = getColumnIndex("Team Championships"); 

            Integer champions[] = new Integer[rows.size()]; 

            for (int i = 0; i<rows.size(); i++)
            {
                try {
                champions[i] = Integer.parseInt(rows.get(i)[championCol].trim());
            } catch (NumberFormatException ex) {
                champions[i] = 0;
            }
            }

            Arrays.sort(champions, Collections.reverseOrder());

            String top1 = champions.length > 0 ? String.valueOf(champions[0]) : "";
            String top2 = champions.length > 1 ? String.valueOf(champions[1]) : "";
            String top3 = champions.length > 2 ? String.valueOf(champions[2]) : "";

            // 3. Compare row[yearCol] as a String against those three values
            setFilterRule(row -> {
                if (row[championCol] == null) return false;
                String cellYear = row[championCol].trim();
                return cellYear.equals(top1) || cellYear.equals(top2) || cellYear.equals(top3);
            });

        });
        menu.add(topChampion);
    }
}
