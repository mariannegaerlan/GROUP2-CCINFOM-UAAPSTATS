package view;

import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
// draft or placeholder lang
import java.util.ArrayList;
import javax.swing.*;

import controller.controller;
import model.match;
import model.player;
import model.player.PlayerStatus;

import java.util.Collections;
import java.util.List;

public class PlayerPanel extends Theme.BaseTablePanel {

    private controller controller = new controller();
    private static String[][] loadPlayerRows()
    {
        controller controller = new controller();
        List<player> players = controller.viewPlayers();
        String[][] record = new String[players.size()][13];

        for (int i = 0; i< players.size(); i++)
        {
            player c = players.get(i);
            record[i][0] = String.valueOf(c.getPlayerID());
            record[i][1] = String.valueOf(c.getJerseyNum());
            record[i][2] = c.getSchoolCode();
            record[i][3] = c.getLastName();
            record[i][4] = c.getFirstName();
           record[i][5] = String.valueOf(c.getAge());
            record[i][6] = String.valueOf(c.getTotalPoints());
            record[i][7] = String.valueOf(c.getTotalRebounds());
            record[i][8] = String.valueOf(c.getTotalAssists());
            record[i][9] = String.valueOf(c.getTotalBlocks());
            record[i][10] = String.valueOf(c.getTotalSteals());
            record[i][11] = String.valueOf(c.getMinutesPlayed());
            record[i][12] = String.valueOf(c.getPlayerStatus());

        }
        return record;

    }

    @Override 
    protected boolean insertRecord(String[] values)
    {
        try
        {
            return controller.player_insert(Integer.parseInt(values[0]),Integer.parseInt(values[1]), values[2], values[3], values[4],Integer.parseInt(values[5]), Integer.parseInt(values[6]), Integer.parseInt(values[7]), Integer.parseInt(values[8]), Integer.parseInt(values[9]),Integer.parseInt(values[10]), Time.valueOf(values[11]), player.PlayerStatus.valueOf(values[12]));
            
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
            return controller.player_update(Integer.parseInt(oldvalues[0]),Integer.parseInt(newvalues[1]), newvalues[2], newvalues[3], newvalues[4],Integer.parseInt(newvalues[5]), Integer.parseInt(newvalues[6]), Integer.parseInt(newvalues[7]), Integer.parseInt(newvalues[8]), Integer.parseInt(newvalues[9]),Integer.parseInt(newvalues[10]), Time.valueOf(newvalues[11]), player.PlayerStatus.valueOf(newvalues[12]));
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
        return controller.player_delete(Integer.parseInt(values[0]));
    }

    public PlayerPanel() {
        super("Players",
                new String[] {"Player ID", "Jersey No.", "School Code", "Last Name", "First Name", "Age",
                        "Points", "Rebounds", "Assists", "Blocks", "Steals", "Minutes Played", "Status"},
                loadPlayerRows());
    }

    protected void addCustomMenuItems(JPopupMenu menu){
        menu.addSeparator();

        JMenuItem injuredPlayer = new JMenuItem("Injured Players");
        injuredPlayer.addActionListener(e->{
            int statusCol = getColumnIndex("Status");
            setFilterRule(row->"Injured".equalsIgnoreCase(row[statusCol]));
        });
        menu.add(injuredPlayer);

        JMenuItem topPlayers = new JMenuItem("MVP Leaderboard");
        topPlayers.addActionListener(e->{
            int[] statCols = {
                getColumnIndex("Points"),
                getColumnIndex("Rebounds"),
                getColumnIndex("Assists"),
                getColumnIndex("Blocks")
            };

            setFilterRule(row->true, (row1, row2)->{
                for(int col : statCols){
                    int stat1 = getStat(row1[col]);
                    int stat2 = getStat(row2[col]);

                    if(stat1 != stat2){
                        return Integer.compare(stat2, stat1);
                    }
                }
                return 0;
            });
        });
        menu.add(topPlayers);
    }

    private int getStat(String value){
        try{
            return Integer.parseInt(value.trim());
        }
        catch(NumberFormatException ex){
            return 0;
        }
    }
}
