package ui;

import algorithm.EdmondsKarp;
import algorithm.MinRazrez;
import algorithm.RezultatPotoka;
import model.Pipe;
import model.WaterNetwork;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private final WaterNetwork network;
    private final GraphPanel graphPanel;

    private JComboBox<String> pipeSelector;
    private JSpinner capacitySpinner;
    private JCheckBox closedCheckBox;

    private JLabel resultLabel;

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

        add(createBottomPanel(), BorderLayout.SOUTH);

        setSize(1100, 750);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout());

        JPanel controls = new JPanel(new FlowLayout());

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

        controls.add(new JLabel("Труба:"));
        controls.add(pipeSelector);
        controls.add(new JLabel("Пропускная способность:"));
        controls.add(capacitySpinner);
        controls.add(closedCheckBox);
        controls.add(applyButton);

        resultLabel = new JLabel(
                "Максимальный поток: ещё не рассчитан",
                SwingConstants.CENTER
        );

        JButton calculateButton = new JButton("Рассчитать поток");

        calculateButton.addActionListener(e -> calculateFlow());

        JPanel results = new JPanel(new FlowLayout());
        results.add(calculateButton);
        results.add(resultLabel);

        bottom.add(controls, BorderLayout.NORTH);
        bottom.add(results, BorderLayout.SOUTH);

        updateFields();

        return bottom;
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

        graphPanel.clearCut();

        resultLabel.setText("Максимальный поток: ещё не рассчитан");

        graphPanel.repaint();

        JOptionPane.showMessageDialog(
                this,
                "Изменения успешно применены!"
        );
    }

    private void calculateFlow() {
        EdmondsKarp algorithm = new EdmondsKarp();

        RezultatPotoka result = algorithm.findMaxFlow(network);

        MinRazrez minRazrez = new MinRazrez();

        List<Pipe> cutPipes = minRazrez.findMinCut(
                network,
                result.getOstatSet()
        );

        graphPanel.setCutPipes(cutPipes);

        resultLabel.setText(
                "Максимальный поток: " + result.getMaxFlow()
        );

        graphPanel.repaint();
    }
}