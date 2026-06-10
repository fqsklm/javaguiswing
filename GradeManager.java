import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class GradeManager extends JFrame {


    static class Student {
        String name;
        String className;
        int math;
        int english;
        int chinese;

        public Student(String name, String className, int math, int english, int chinese) {
            this.name = name;
            this.className = className;
            this.math = math;
            this.english = english;
            this.chinese = chinese;
        }

        public int total() {
            return math + english + chinese;
        }

        public double avg() {
            return total() / 3.0;
        }
    }


    private ArrayList<Student> list = new ArrayList<>();


    private JTextField nameField = new JTextField(8);
    private JTextField classField = new JTextField(8);
    private JTextField mathField = new JTextField(5);
    private JTextField englishField = new JTextField(5);
    private JTextField chineseField = new JTextField(5);

    private DefaultTableModel model;
    private JTable table;

    public GradeManager() {

        setTitle("成绩单管理系统");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);


        model = new DefaultTableModel(
                new Object[]{"姓名", "班级", "数学", "英语", "语文", "总分", "平均分"},
                0
        );

        table = new JTable(model);


        JPanel inputPanel = new JPanel();

        inputPanel.add(new JLabel("姓名"));
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("班级"));
        inputPanel.add(classField);

        inputPanel.add(new JLabel("数学"));
        inputPanel.add(mathField);

        inputPanel.add(new JLabel("英语"));
        inputPanel.add(englishField);

        inputPanel.add(new JLabel("语文"));
        inputPanel.add(chineseField);

        // ====== 按钮 ======
        JButton addBtn = new JButton("添加");
        JButton delBtn = new JButton("删除选中");
        JButton clearBtn = new JButton("清空");
        JButton printClassBtn = new JButton("班级打印");

        inputPanel.add(addBtn);
        inputPanel.add(delBtn);
        inputPanel.add(clearBtn);
        inputPanel.add(printClassBtn);

        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);


        addBtn.addActionListener(e -> {

            try {
                Student s = new Student(
                        nameField.getText(),
                        classField.getText(),
                        Integer.parseInt(mathField.getText()),
                        Integer.parseInt(englishField.getText()),
                        Integer.parseInt(chineseField.getText())
                );

                list.add(s);
                refreshTable();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "输入有误！");
            }
        });


        delBtn.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row != -1) {
                list.remove(row);
                refreshTable();
            }
        });


        clearBtn.addActionListener(e -> {
            list.clear();
            refreshTable();
        });


        printClassBtn.addActionListener(e -> {

            String cls = JOptionPane.showInputDialog("输入班级");

            if (cls == null) return;

            StringBuilder sb = new StringBuilder();

            sb.append("==== ").append(cls).append(" 班成绩单 ====\n");

            for (Student s : list) {
                if (s.className.equals(cls)) {
                    sb.append("姓名:")
                            .append(s.name)
                            .append(" 数学:")
                            .append(s.math)
                            .append(" 英语:")
                            .append(s.english)
                            .append(" 语文:")
                            .append(s.chinese)
                            .append(" 总分:")
                            .append(s.total())
                            .append(" 平均:")
                            .append(String.format("%.2f", s.avg()))
                            .append("\n");
                }
            }

            JOptionPane.showMessageDialog(this, sb.toString());
        });

        setVisible(true);
    }


    private void refreshTable() {

        model.setRowCount(0);

        for (Student s : list) {

            model.addRow(new Object[]{
                    s.name,
                    s.className,
                    s.math,
                    s.english,
                    s.chinese,
                    s.total(),
                    String.format("%.2f", s.avg())
            });
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(GradeManager::new);
    }
}