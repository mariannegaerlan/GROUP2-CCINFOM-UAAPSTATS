package view;

import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.*;

import controller.controller;
import model.coach;
import model.match;
import model.match.Venue;
import model.match.Round;

import java.util.Collections;
import java.util.List;

// draft or placeholder lang
public class MatchPanel extends Theme.BaseTablePanel {
    private controller controller = new controller();
    private static String[][] loadMatchRows()
    {
        controller controller = new controller();
        List<match> matches = controller.getAllMatches();
        String[][] record = new String[matches.size()][10];

        for (int i = 0; i< matches.size(); i++)
        {
            match c = matches.get(i);
            record[i][0] = String.valueOf(c.getMatchID());
            record[i][1] = String.valueOf(c.getMatchDate());
            record[i][2] = c.getHomeTeamCode();
            record[i][3] = c.getAwayTeamCode();
            record[i][4] = String.valueOf(c.getHomeScore());
            record[i][5] = String.valueOf(c.getAwayScore());
            record[i][6] = String.valueOf(c.getTopScorer());
            record[i][7] = match.convertVenue(c.getVenue());
            record[i][8] = match.convertRound(c.getRound());
            record[i][9] = String.valueOf(c.getSeason());

        }
        return record;

    }

    @Override 
    protected boolean insertRecord(String[] values)
    {
        if (values[2].equalsIgnoreCase( values[3]))
        {
            JOptionPane.showMessageDialog(null, "Two teams can't compete against each other");
            return false;
        }
        try
        {
            return controller.match_insert(Integer.parseInt(values[0]), LocalDate.parse(values[1]), values[2], values[3], Integer.parseInt(values[4]),Integer.parseInt(values[5]), Integer.parseInt(values[6]), match.parseVenue(values[7]), match.parseRound(values[8]), Integer.parseInt(values[9]));
            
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
        if (newvalues[2].equalsIgnoreCase( newvalues[3]))
        {
            JOptionPane.showMessageDialog(null, "Two teams can't compete against each other");
            return false;
        }
        try
        {
            return controller.match_update(Integer.parseInt(oldvalues[0]), LocalDate.parse(newvalues[1]), newvalues[2], newvalues[3], Integer.parseInt(newvalues[4]),Integer.parseInt(newvalues[5]), Integer.parseInt(newvalues[6]), match.parseVenue(newvalues[7]),match.parseRound(newvalues[8]), Integer.parseInt(newvalues[9]));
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
        return controller.match_delete(Integer.parseInt(values[0]));
    }

    public MatchPanel() {
        super("Matches",
                new String[] {"Match ID", "Match Date", "Home Team", "Away Team", "Home Score",
                        "Away Score", "Top Scorer ID", "Venue", "Round", "Season"},
                loadMatchRows());
    }

    protected void addCustomMenuItems(JPopupMenu menu){
        menu.addSeparator();

        JMenuItem matchVenue = new JMenuItem("MOA Matches");
        matchVenue.addActionListener(e->{
            int venueCol = getColumnIndex("Venue");

            setFilterRule(row->row[venueCol] != null &&
                row[venueCol].toLowerCase().contains("mall of asia"));
        });
        menu.add(matchVenue);

        JMenuItem commonPlayers = new JMenuItem("Common Top Scorers");
        commonPlayers.addActionListener(e->{
            int scorerCol = getColumnIndex("Top Scorer ID");

            setFilterRule(row->{
                String scorer = row[scorerCol].trim();

                if(scorer.isEmpty() || scorer.equals("0")){
                    return false;
                }

                int count = 0;

                for(String[] matchRow : rows){
                    if(scorer.equals(matchRow[scorerCol].trim())){
                        count++;
                    }
                }

                return count > 3;
            });
        });
        menu.add(commonPlayers);
    }
}
