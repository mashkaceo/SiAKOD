package ui;

import model.WaterNetwork;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame(WaterNetwork network) {
        setTitle("Водоснабжение посёлка");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        JLabel title = new JLabel(
                "Система водоснабжения посёлка",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(
                15, 10, 15, 10
        ));

        add(title, BorderLayout.NORTH);

        GraphPanel graphPanel = new GraphPanel(network);

        add(graphPanel, BorderLayout.CENTER);

        setSize(900, 650);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}