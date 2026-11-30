package view;

import java.awt.*;
import javax.swing.*;

public class RecordDialog extends JDialog {

    private JComponent[] fields;
    private String[] savedValues = null;

    private String[] venueOptions = {
            "Mall of Asia Arena",
            "Smart Araneta Coliseum"
    };

    private String[] roundOptions = {
            "Round 1",
            "Round 2",
            "Semifinals",
            "Finals"
    };

    private String[] player_statusOptions = {
        "Bench",
        "Active", 
        "Injured", 
        "Suspended"
    };

    private String[] coach_statusOptions = {
        "Active", 
        "Suspended",
        "Retired"
    };

    public RecordDialog(Window parent, String title, String[] columns, String[] existingValues) {
        super(parent, title, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Form panel using simple GridLayout
        JPanel formPanel = new JPanel(new GridLayout(columns.length, 2, 12, 10));
        formPanel.setBackground(Theme.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));

        fields = new JComponent[columns.length];
        
        JComboBox<String> coachstatus = null;
        DatePickerPanel contractEndPicker = null;
        for (int i = 0; i < columns.length; i++) {
            String[] options = null;
            JLabel label = new JLabel(columns[i]);
            label.setFont(Theme.font(13, Font.BOLD));
            label.setForeground(Theme.TEXT);

            String initialText = "";
            if (existingValues != null && i < existingValues.length && existingValues[i] != null) {
                initialText = existingValues[i];
            }

            // Dropdown for Venue, Round, Player status and Coach status

            if (columns[i].equalsIgnoreCase("Venue")) {
                options = venueOptions;
            } else if (columns[i].equalsIgnoreCase("Round")) {
                options = roundOptions;
            }
            else if (columns[i].equalsIgnoreCase("Status")) {
                // Differentiate between Player Status and Coach Status using the dialog title
                if (title.toLowerCase().contains("player")) {
                    options = player_statusOptions;
                } else if (title.toLowerCase().contains("coach")) {
                    options = coach_statusOptions;
                }
            }

            if(options !=null){
                JComboBox<String> dropdown = new JComboBox<>(options);
                dropdown.setEditable(false);
                dropdown.setFont(Theme.font(13, Font.PLAIN));
                dropdown.setPreferredSize(new Dimension(240, 34));
                dropdown.setBackground(Theme.WHITE);

                if (existingValues != null) {
                    // Match older record labels to the existing dropdown options
                    if (columns[i].equalsIgnoreCase("Venue")) {
                        if (initialText.equalsIgnoreCase("Mall of Asia")) {
                            initialText = "Mall of Asia Arena";
                        }
                    } else if (columns[i].equalsIgnoreCase("Round")) {
                        if (initialText.equalsIgnoreCase("Round1")) {
                            initialText = "Round 1";
                        } else if (initialText.equalsIgnoreCase("Semi-Finals")) {
                            initialText = "Semifinals";
                        } else if (initialText.equalsIgnoreCase("Battle for third")) {
                            initialText = "Battle for third";
                        } else if (initialText.equalsIgnoreCase("Championship")) {
                            initialText = "Finals";
                        }
                    }

                    dropdown.setSelectedIndex(-1);
                    for (String option : options) {
                        if (option.equalsIgnoreCase(initialText.trim())) {
                            dropdown.setSelectedItem(option);
                            break;
                        }
                    }
                }

                fields[i] = dropdown;
                if (columns[i].equalsIgnoreCase("Status") && title.toLowerCase().contains("coach"))
                {
                    coachstatus = dropdown;
                }
                formPanel.add(label);
                formPanel.add(dropdown);
            }else if (columns[i].equalsIgnoreCase("Contract Start") || columns[i].equalsIgnoreCase("Contract End") || columns[i].equalsIgnoreCase("Match Date")) {
                DatePickerPanel datePicker = new DatePickerPanel(initialText);
                if (columns[i].equalsIgnoreCase("Contract End") && title.toLowerCase().contains("coach"))
                {
                    contractEndPicker = datePicker;
                }
                fields[i] = datePicker;
                formPanel.add(label);
                formPanel.add(datePicker);

            }else if(columns[i].equalsIgnoreCase("Minutes Played")){
                TimePickerPanel timePicker = new TimePickerPanel(initialText); 
                fields[i] = timePicker; 
                formPanel.add(label); 
                formPanel.add(timePicker);
            } else {
                JTextField field = new JTextField(initialText, 20);
                field.setFont(Theme.font(13, Font.PLAIN));
                field.setPreferredSize(new Dimension(240, 34));
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.LINE),
                        BorderFactory.createEmptyBorder(5, 8, 5, 8)
                ));

                if (title.toLowerCase().startsWith("edit"))
                {
                    if (columns[i].equalsIgnoreCase("School Code") && title.toLowerCase().contains("team"))
                    {
                        field.setEditable(false);
                        field.setBackground(Color.LIGHT_GRAY);
                    }
                    if (columns[i].equalsIgnoreCase("Coach ID") && title.toLowerCase().contains("coach"))
                    {
                        field.setEditable(false);
                        field.setBackground(Color.LIGHT_GRAY);
                    }
                    if (columns[i].equalsIgnoreCase("Match ID") && title.toLowerCase().contains("match"))
                    {
                        field.setEditable(false);
                        field.setBackground(Color.LIGHT_GRAY);
                    }
                    if (columns[i].equalsIgnoreCase("Player ID") && title.toLowerCase().contains("player"))
                    {
                        field.setEditable(false);
                        field.setBackground(Color.LIGHT_GRAY);
                    }
                    if (columns[i].equalsIgnoreCase("Coach ID") && title.toLowerCase().contains("team"))
                    {
                        field.setEditable(false);
                        field.setBackground(Color.LIGHT_GRAY);  
                    }
                } else if (title.toLowerCase().startsWith("add"))
                {
                    if (columns[i].equalsIgnoreCase("Coach ID") && title.toLowerCase().contains("team"))
                    {
                        field.setEditable(false);
                        field.setBackground(Color.LIGHT_GRAY);  
                    }         
                }

                fields[i] = field;
                formPanel.add(label);
                formPanel.add(field);
            }
        }

        if (coachstatus !=null && contractEndPicker !=null)
        {
            final JComboBox<String> statusDropDown = coachstatus;
            final DatePickerPanel endDatePicker = contractEndPicker;

            Runnable updateContractEnd = () ->
            {
                boolean isActive = "Active".equals(statusDropDown.getSelectedItem());
                endDatePicker.setEnabled(!isActive);
                if (isActive)
                {
                    endDatePicker.setDateString("9999-12-31");
                }
            };

            statusDropDown.addActionListener(e -> updateContractEnd.run());
            updateContractEnd.run();
        }

        

        // Bottom buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        buttonPanel.setBackground(Theme.WHITE);

        JButton cancelButton = Theme.button("Cancel", false);
        JButton saveButton = Theme.button("Save", true);

        cancelButton.addActionListener(e -> dispose());

        saveButton.addActionListener(e -> {
            // Check if the first field (ID / Code) is empty
            if (fields[0] instanceof JTextField && ((JTextField) fields[0]).getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please fill in the " + columns[0] + " field.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            for (int i = 0; i < columns.length; i++) {
                if (fields[i] instanceof JComboBox && ((JComboBox<?>) fields[i]).getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(this, "Please select a " + columns[i] + ".",
                            "Missing Information", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            savedValues = new String[columns.length];
            for (int i = 0; i < columns.length; i++) {
                if (fields[i] instanceof JComboBox) {
                    savedValues[i] = String.valueOf(((JComboBox<?>) fields[i]).getSelectedItem());
                } else if (fields[i] instanceof DatePickerPanel) {
                    savedValues[i] = ((DatePickerPanel) fields[i]).getDateString();
                } else if(fields[i] instanceof TimePickerPanel){
                    savedValues[i] = ((TimePickerPanel) fields[i]).getTimeString();
                }
                else {
                    savedValues[i] = ((JTextField) fields[i]).getText().trim();
                }
            }
            dispose();
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(480, getHeight()));
        setLocationRelativeTo(parent);
    }

    public static String[] show(Component parent, String title, String[] columns, String[] existingValues) {
        Window window = SwingUtilities.getWindowAncestor(parent);
        RecordDialog dialog = new RecordDialog(window, title, columns, existingValues);
        dialog.setVisible(true);
        return dialog.savedValues;
    }
}
