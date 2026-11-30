package view;

import java.awt.*;
import javax.swing.*;

public class DatePickerPanel extends JPanel {
    private final JComboBox<String> yearBox;
    private final JComboBox<String> monthBox;
    private final JComboBox<String> dayBox;

    public DatePickerPanel(String initialDate) {
        setLayout(new GridLayout(1, 3, 4, 0));
        setPreferredSize(new Dimension(240, 34));
        setBackground(Theme.WHITE);

        String[] years = new String[37];
        for (int i = 0; i < years.length; i++) {
            years[i] = String.valueOf(2000 + i);
        }
        years[36] = "9999";

        String[] months = new String[12];
        for (int i = 0; i < 12; i++) {
            months[i] = String.format("%02d", i + 1);
        }

        String[] days = new String[31];
        for (int i = 0; i < 31; i++) {
            days[i] = String.format("%02d", i + 1);
        }

        yearBox = new JComboBox<>(years);
        monthBox = new JComboBox<>(months);
        dayBox = new JComboBox<>(days);

        for (JComboBox<String> box : new JComboBox[]{yearBox, monthBox, dayBox}) {
            box.setFont(Theme.font(12, Font.PLAIN));
            box.setBackground(Theme.WHITE);
            add(box);
        }

        if (initialDate != null && initialDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            String[] parts = initialDate.split("-");
            yearBox.setSelectedItem(parts[0]);
            monthBox.setSelectedItem(parts[1]);
            dayBox.setSelectedItem(parts[2]);
        } else {
            yearBox.setSelectedItem("2026");
        }
    }

    public String getDateString() {
        return yearBox.getSelectedItem() + "-" + monthBox.getSelectedItem() + "-" + dayBox.getSelectedItem();
    }

    public void setDateString(String date)
    {
        String[] parts = date.split("-");
        yearBox.setSelectedItem(parts[0]);
        monthBox.setSelectedItem(parts[1]);
        dayBox.setSelectedItem(parts[2]);

    }

    @Override 
    public void setEnabled (boolean enabled)
    {
        super.setEnabled(enabled);
        yearBox.setEnabled(enabled);
        monthBox.setEnabled(enabled);
        dayBox.setEnabled(enabled);

    }
}
