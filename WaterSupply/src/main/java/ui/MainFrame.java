package ui;

import model.Pipe;
import model.WaterNetwork;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final WaterNetwork network;
    private final GraphPanel graphPanel;

    private JComboBox<String> pipeSelector;
    private JSpinner capacitySpinner;
    private JCheckBox closedCheckBox;

    public MainFrame(WaterNetwork network) {
        this.network = network;

        setTitle("Водоснабжение посёлка");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel(
                "Система водоснабжения посёлка",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        add(title, BorderLayout.NORTH);

        graphPanel = new GraphPanel(network);
        add(graphPanel, BorderLayout.CENTER);
        add(createControlPanel(), BorderLayout.SOUTH);

        setSize(1100, 750);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout());

        pipeSelector = new JComboBox<>();

        for (Pipe pipe : network.getPipes()) {
            pipeSelector.addItem(
                    pipe.getFrom().getName() + " -> "
                            + pipe.getTo().getName()
            );
        }

        capacitySpinner = new JSpinner(
                new SpinnerNumberModel(1, 0, 1000, 1)
        );

        closedCheckBox = new JCheckBox("Перекрыть трубу");

        JButton applyButton = new JButton("Применить изменения");

        pipeSelector.addActionListener(e -> updateFields());
        applyButton.addActionListener(e -> applyChanges());

        panel.add(new JLabel("Труба:"));
        panel.add(pipeSelector);
        panel.add(new JLabel("Пропускная способность:"));
        panel.add(capacitySpinner);
        panel.add(closedCheckBox);
        panel.add(applyButton);

        updateFields();

        return panel;
    }

    private void updateFields() {
        int index = pipeSelector.getSelectedIndex();

        if (index < 0) {
            return;
        }

        Pipe pipe = network.getPipes().get(index);

        capacitySpinner.setValue(pipe.getCapacity());
        closedCheckBox.setSelected(pipe.isClosed());
    }

    private void applyChanges() {
        int index = pipeSelector.getSelectedIndex();

        if (index < 0) {
            return;
        }

        Pipe pipe = network.getPipes().get(index);

        pipe.setCapacity((int) capacitySpinner.getValue());
        pipe.setClosed(closedCheckBox.isSelected());

        network.resetFlows();
        graphPanel.repaint();

        JOptionPane.showMessageDialog(
                this,
                "Изменения успешно применены!"
        );
    }
}