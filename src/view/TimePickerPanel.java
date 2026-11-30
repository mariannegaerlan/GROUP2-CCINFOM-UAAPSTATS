package view;

import java.awt.*;
import javax.swing.*;

public class TimePickerPanel extends JPanel {
    private final JComboBox<String> hourBox;
    private final JComboBox<String> minuteBox;
    private final JComboBox<String> secondBox;

    public TimePickerPanel(String initialTime) {
        setLayout(new GridLayout(1, 2, 4, 0));
        setPreferredSize(new Dimension(240, 34));
        setBackground(Theme.WHITE);

        // Hours: 00 to 23
        String[] hours = new String[24];
        for (int i = 0; i < 24; i++) {
            hours[i] = String.format("%02d", i);
        }

        // Minutes: 00 to 59
        String[] minutes = new String[60];
        for (int i = 0; i < 60; i++) {
            minutes[i] = String.format("%02d", i);
        }

        //Seconds: 00 to 59 
        String[] seconds = new String[60];
        for (int i = 0; i < 60; i++) {
            seconds[i] = String.format("%02d", i);
        }
        hourBox = new JComboBox<>(hours);
        minuteBox = new JComboBox<>(minutes);
        secondBox = new JComboBox<>(seconds);

        for (JComboBox<String> box : new JComboBox[]{hourBox, minuteBox,secondBox}) {
            box.setFont(Theme.font(12, Font.PLAIN));
            box.setBackground(Theme.WHITE);
            add(box);
        }

        if (initialTime != null && initialTime.matches("\\d{2}:\\d{2}(:\\d{2})?")) {
            String[] parts = initialTime.split(":");
            hourBox.setSelectedItem(parts[0]);
            minuteBox.setSelectedItem(parts[1]);
        }
    }

    public String getTimeString() {
        return hourBox.getSelectedItem() + ":" + minuteBox.getSelectedItem() + ":00";
    }
}