package view;

import java.util.ArrayList; 
import javax.swing.*;

import controller.controller;
import model.coach;
import model.team;
import model.coach.coach_status;
import java.time.LocalDate;

import java.util.Collections;
import java.util.List; 
import view.TeamPanel;

// draft or placeholder lang 
public class CoachPanel extends Theme.BaseTablePanel {
        private controller controller = new controller();
        private TeamPanel teampanel;

    private static String[][] loadCoachRows()
    {
        controller controller = new controller();
        List<coach> coaches = controller.viewCoaches();
        String[][] record = new String[coaches.size()][9];

        for (int i = 0; i< coaches.size(); i++)
        {
            coach c = coaches.get(i);
            record[i][0] = String.valueOf(c.getCoachID());
            record[i][1] = c.getSchoolCode();
            record[i][2] = c.getLastName();
            record[i][3] = c.getFirstName();
            record[i][4] = String.valueOf(c.getContractStart());
            record[i][5] = String.valueOf(c.getContractEnd());
            record[i][6] = String.valueOf(c.getMonthlySalary());
            record[i][7] = String.valueOf(c.getCareerChampionships());
            record[i][8] = String.valueOf(c.getCoachStatus());

        }
        return record;

    }

    @Override 
    protected boolean insertRecord(String[] values)
    {
        try
        {
            return controller.coach_insert(Integer.parseInt(values[0]), values[1], values[2], values[3], LocalDate.parse(values[4]), LocalDate.parse(values[5]), Double.parseDouble(values[6]), Integer.parseInt(values[7]), coach.coach_status.valueOf(values[8]));
            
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
            boolean success = controller.coach_update(Integer.parseInt(oldvalues[0]), newvalues[1], newvalues[2], newvalues[3], LocalDate.parse(newvalues[4]), LocalDate.parse(newvalues[5]), Double.parseDouble(newvalues[6]), Integer.parseInt(newvalues[7]), coach.coach_status.valueOf(newvalues[8]));

            if (success)
            {
                if (coach.coach_status.valueOf(newvalues[8]) == coach.coach_status.Retired )
                {
                    newvalues[5] = LocalDate.now().toString();
                }
                else if (coach.coach_status.valueOf(newvalues[8]) == coach.coach_status.Active )
                {
                    newvalues[5] = LocalDate.of(9999,12,31).toString();

                    teampanel.updateCoachID(newvalues[1], Integer.parseInt(oldvalues[0]));
                }
            }

            return success;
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
        return controller.coach_delete(Integer.parseInt(values[0]));
    }

    public CoachPanel(TeamPanel teampanel) {
        super("Coaches",
                new String[] {"Coach ID", "School Code", "Last Name", "First Name", "Contract Start", "Contract End",
                        "Monthly Salary", "Career Championships", "Status"},
                loadCoachRows());
                this.teampanel = teampanel;
    }
     // if status is suspended 
        protected void addCustomMenuItems(JPopupMenu menu){
                menu.addSeparator();

                JMenuItem suspendedCoach = new JMenuItem("Suspended Coaches"); 
                suspendedCoach.addActionListener(e->{
                        int statusCol = getColumnIndex("Status"); 
                        setFilterRule(row->"Suspended".equalsIgnoreCase(row[statusCol]));
                });
                menu.add(suspendedCoach);

                JMenuItem highestSalary = new JMenuItem("Highest Salary"); 
                highestSalary.addActionListener(e->{
                        int salaryCol = getColumnIndex("Monthly Salary");
                        setFilterRule(row->{
                                try{
                                        int salary = Integer.parseInt(row[salaryCol].trim());
                                        return salary>70000;
                                }
                                catch(NumberFormatException ex){
                                        return false;
                                }
                        });
                });
                menu.add(highestSalary);
        }
}
