package cedov3;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 *
 * @author студент
 */
public class Cedov3 {

    // Вложенный класс Expense (без изменений, поля на английском - это внутренние данные)
    static class Expense {
        String category;
        double amount;
        String date;

        public Expense(String category, double amount, String date) {
            this.category = category;
            this.amount = amount;
            this.date = date;
        }
    }

    // Вложенный класс ExpenseTracker с русским интерфейсом
    static class ExpenseTracker extends JFrame {
        private JTextField tfAmount, tfDate;
        private JComboBox<String> cbCategory;
        private JTable expenseTable;
        private DefaultTableModel tableModel;
        private ArrayList<Expense> expenseList = new ArrayList<>();
        private JLabel lblTotal;

        public ExpenseTracker() {
            setTitle("Учёт расходов"); // заголовок окна
            setSize(700, 500);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());

            // Верхняя надпись
            JLabel heading = new JLabel("Личный учёт расходов", JLabel.CENTER);
            heading.setFont(new Font("SansSerif", Font.BOLD, 22));
            heading.setForeground(new Color(0, 102, 153));
            heading.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            add(heading, BorderLayout.NORTH);

            // Панель ввода (левая)
            JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
            inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
            inputPanel.setBackground(new Color(230, 245, 255));

            // Категории на русском
            cbCategory = new JComboBox<>(new String[]{"Еда", "Транспорт", "Счета", "Покупки", "Другое"});
            tfAmount = new JTextField();
            tfDate = new JTextField(LocalDate.now().toString()); // дата по умолчанию

            JButton btnAdd = new JButton("Добавить расход");
            JButton btnDelete = new JButton("Удалить выбранное");

            inputPanel.add(new JLabel("Категория:"));
            inputPanel.add(cbCategory);
            inputPanel.add(new JLabel("Сумма:"));
            inputPanel.add(tfAmount);
            inputPanel.add(new JLabel("Дата (ГГГГ-ММ-ДД):"));
            inputPanel.add(tfDate);
            inputPanel.add(btnAdd);
            inputPanel.add(btnDelete);

            add(inputPanel, BorderLayout.WEST);

            // Таблица (центр)
            tableModel = new DefaultTableModel(new String[]{"Категория", "Сумма", "Дата"}, 0);
            expenseTable = new JTable(tableModel);
            JScrollPane scrollPane = new JScrollPane(expenseTable);
            add(scrollPane, BorderLayout.CENTER);

            // Нижняя панель с итогом
            JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            lblTotal = new JLabel("Итого: 0.0 ₽");
            lblTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
            bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 20));
            bottomPanel.add(lblTotal);
            add(bottomPanel, BorderLayout.SOUTH);

            // Обработчики событий
            btnAdd.addActionListener(e -> addExpense());
            btnDelete.addActionListener(e -> deleteSelected());
        }

        private void addExpense() {
            String category = cbCategory.getSelectedItem().toString();
            String date = tfDate.getText().trim();
            double amount;

            try {
                amount = Double.parseDouble(tfAmount.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Неверная сумма!", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Expense exp = new Expense(category, amount, date);
            expenseList.add(exp);
            // Добавляем строку в таблицу с символом ₽
            tableModel.addRow(new Object[]{category, amount + " ₽", date});
            tfAmount.setText("");
            updateTotal();
        }

        private void deleteSelected() {
            int selected = expenseTable.getSelectedRow();
            if (selected == -1) {
                JOptionPane.showMessageDialog(this, "Пожалуйста, выберите строку для удаления.");
                return;
            }
            expenseList.remove(selected);
            tableModel.removeRow(selected);
            updateTotal();
        }

        private void updateTotal() {
            double total = 0;
            for (Expense e : expenseList) {
                total += e.amount;
            }
            lblTotal.setText("Итого: " + total + " ₽");
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // Запуск трекера расходов в потоке обработки событий
        SwingUtilities.invokeLater(() -> new ExpenseTracker().setVisible(true));
    }
}