import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;

public class Anticafe extends JFrame {

    static final int TABLES = 10;

    int pricePerMinute = 5;                          
    LocalDateTime[] startTime = new LocalDateTime[TABLES]; 

    int[] visits = new int[TABLES];       
    long[] totalMinutes = new long[TABLES]; 
    long[] revenue = new long[TABLES];   

    DefaultTableModel model;
    JTable table;
    JLabel totalLabel = new JLabel();
    JTextField priceField = new JTextField(String.valueOf(pricePerMinute), 5);

    public Anticafe() {
        setTitle("Антикафе");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 450);
        setLocationRelativeTo(null);

        JPanel top = new JPanel();
        JButton priceButton = new JButton("Установить");
        top.add(new JLabel("Цена за 1 минуту (руб.):"));
        top.add(priceField);
        top.add(priceButton);
        add(top, BorderLayout.NORTH);

        String[] columns = {"Столик", "Статус", "Минут", "К оплате (руб.)"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        JPanel buttons = new JPanel();
        JButton startButton = new JButton("Посадить гостей");
        JButton stopButton = new JButton("Освободить столик");
        JButton statsButton = new JButton("Архивная статистика");
        buttons.add(startButton);
        buttons.add(stopButton);
        buttons.add(statsButton);
        bottom.add(buttons);
        totalLabel.setHorizontalAlignment(SwingConstants.CENTER);
        bottom.add(totalLabel);
        add(bottom, BorderLayout.SOUTH);

        priceButton.addActionListener(e -> setPrice());
        startButton.addActionListener(e -> startTable());
        stopButton.addActionListener(e -> stopTable());
        statsButton.addActionListener(e -> showArchive());

        new Timer(1000, e -> refresh()).start();
        refresh();
    }

    long minutesAt(int i) {
        long seconds = Duration.between(startTime[i], LocalDateTime.now()).getSeconds();
        return (seconds + 59) / 60;
    }

    void setPrice() {
        try {
            int p = Integer.parseInt(priceField.getText().trim());
            if (p <= 0) throw new NumberFormatException();
            pricePerMinute = p;
            refresh();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Введите целое положительное число");
        }
    }

    void startTable() {
        int i = table.getSelectedRow();
        if (i < 0) {
            JOptionPane.showMessageDialog(this, "Выберите столик в таблице");
        } else if (startTime[i] != null) {
            JOptionPane.showMessageDialog(this, "Столик уже занят");
        } else {
            startTime[i] = LocalDateTime.now();
            refresh();
        }
    }

    void stopTable() {
        int i = table.getSelectedRow();
        if (i < 0) {
            JOptionPane.showMessageDialog(this, "Выберите столик в таблице");
        } else if (startTime[i] == null) {
            JOptionPane.showMessageDialog(this, "Столик и так свободен");
        } else {
            long minutes = minutesAt(i);
            long cost = minutes * pricePerMinute;
            visits[i]++;
            totalMinutes[i] += minutes;
            revenue[i] += cost;
            startTime[i] = null;
            refresh();
            JOptionPane.showMessageDialog(this,
                    "Столик " + (i + 1) + " освобождён.\nВремя: " + minutes + " мин.\nК оплате: " + cost + " руб.");
        }
    }
                    
    void refresh() {
        int selected = table.getSelectedRow();
        model.setRowCount(0);
        long sum = 0;
        for (int i = 0; i < TABLES; i++) {
            if (startTime[i] == null) {
                model.addRow(new Object[]{i + 1, "свободен", "-", "-"});
            } else {
                long minutes = minutesAt(i);
                long cost = minutes * pricePerMinute;
                sum += cost;
                model.addRow(new Object[]{i + 1, "занят", minutes, cost});
            }
        }
        if (selected >= 0) table.setRowSelectionInterval(selected, selected);
        totalLabel.setText("Если все уйдут сейчас, заплатят: " + sum + " руб.");
    }

    void showArchive() {
        long totalMoney = 0, totalMin = 0;
        int totalVisits = 0;
        int mostChosen = 0, mostMoney = 0;
        for (int i = 0; i < TABLES; i++) {
            totalMoney += revenue[i];
            totalMin += totalMinutes[i];
            totalVisits += visits[i];
            if (visits[i] > visits[mostChosen]) mostChosen = i;
            if (revenue[i] > revenue[mostMoney]) mostMoney = i;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Всего заработано: ").append(totalMoney).append(" руб.\n");
        if (totalVisits == 0) {
            sb.append("Пока нет завершённых посещений.");
        } else {
            sb.append("Среднее время занятости столика за посещение: ")
              .append(totalMin / totalVisits).append(" мин.\n");
            sb.append("Чаще всего выбирают столик: ").append(mostChosen + 1)
              .append(" (").append(visits[mostChosen]).append(" раз)\n");
            sb.append("Больше всего принёс столик: ").append(mostMoney + 1)
              .append(" (").append(revenue[mostMoney]).append(" руб.)\n\n");
            sb.append("По столикам (посещений / минут / руб.):\n");
            for (int i = 0; i < TABLES; i++) {
                sb.append("Столик ").append(i + 1).append(": ")
                  .append(visits[i]).append(" / ").append(totalMinutes[i])
                  .append(" / ").append(revenue[i]).append("\n");
            }
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Архивная статистика", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Anticafe().setVisible(true));
    }
}