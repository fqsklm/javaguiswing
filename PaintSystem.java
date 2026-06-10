import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class PaintSystem extends JFrame {

    enum ToolType {
        LINE,
        RECT,
        OVAL,
        FREE
    }

    private ToolType currentTool = ToolType.LINE;
    private Color currentColor = Color.BLACK;
    private float currentStroke = 2f;

    private JLabel statusLabel;

    public PaintSystem() {

        setTitle("绘图系统");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        DrawPanel drawPanel = new DrawPanel();

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton lineBtn = new JButton("直线");
        JButton rectBtn = new JButton("矩形");
        JButton ovalBtn = new JButton("圆形");
        JButton freeBtn = new JButton("铅笔");

        JButton colorBtn = new JButton("颜色");
        JButton clearBtn = new JButton("清空");
        JButton undoBtn = new JButton("撤销");

        JComboBox<String> strokeBox =
                new JComboBox<>(new String[]{
                        "1px",
                        "3px",
                        "5px",
                        "8px"
                });

        toolbar.add(lineBtn);
        toolbar.add(rectBtn);
        toolbar.add(ovalBtn);
        toolbar.add(freeBtn);
        toolbar.add(new JSeparator());
        toolbar.add(colorBtn);
        toolbar.add(strokeBox);
        toolbar.add(undoBtn);
        toolbar.add(clearBtn);

        add(toolbar, BorderLayout.NORTH);
        add(drawPanel, BorderLayout.CENTER);

        statusLabel = new JLabel("当前工具：直线");
        add(statusLabel, BorderLayout.SOUTH);

        lineBtn.addActionListener(e -> {
            currentTool = ToolType.LINE;
            statusLabel.setText("当前工具：直线");
        });

        rectBtn.addActionListener(e -> {
            currentTool = ToolType.RECT;
            statusLabel.setText("当前工具：矩形");
        });

        ovalBtn.addActionListener(e -> {
            currentTool = ToolType.OVAL;
            statusLabel.setText("当前工具：圆形");
        });

        freeBtn.addActionListener(e -> {
            currentTool = ToolType.FREE;
            statusLabel.setText("当前工具：铅笔");
        });

        colorBtn.addActionListener(e -> {

            Color color = JColorChooser.showDialog(
                    this,
                    "选择颜色",
                    currentColor
            );

            if (color != null) {
                currentColor = color;
            }
        });

        strokeBox.addActionListener(e -> {

            int index = strokeBox.getSelectedIndex();

            switch (index) {
                case 0:
                    currentStroke = 1f;
                    break;
                case 1:
                    currentStroke = 3f;
                    break;
                case 2:
                    currentStroke = 5f;
                    break;
                case 3:
                    currentStroke = 8f;
                    break;
            }
        });

        clearBtn.addActionListener(e -> {
            drawPanel.shapes.clear();
            drawPanel.repaint();
        });

        undoBtn.addActionListener(e -> {

            if (!drawPanel.shapes.isEmpty()) {

                drawPanel.shapes.remove(
                        drawPanel.shapes.size() - 1
                );

                drawPanel.repaint();
            }
        });

        setVisible(true);
    }

    class ShapeData {

        ToolType type;

        int x1;
        int y1;
        int x2;
        int y2;

        Color color;

        float stroke;

        ShapeData(
                ToolType type,
                int x1,
                int y1,
                int x2,
                int y2,
                Color color,
                float stroke
        ) {
            this.type = type;
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.color = color;
            this.stroke = stroke;
        }
    }

    class DrawPanel extends JPanel {

        ArrayList<ShapeData> shapes =
                new ArrayList<>();

        int startX;
        int startY;

        public DrawPanel() {

            setBackground(Color.WHITE);

            MouseAdapter mouse = new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {

                    startX = e.getX();
                    startY = e.getY();

                    if (currentTool == ToolType.FREE) {

                        ShapeData shape =
                                new ShapeData(
                                        ToolType.FREE,
                                        startX,
                                        startY,
                                        startX,
                                        startY,
                                        currentColor,
                                        currentStroke
                                );

                        shapes.add(shape);
                    }
                }

                @Override
                public void mouseDragged(MouseEvent e) {

                    int endX = e.getX();
                    int endY = e.getY();

                    if (currentTool == ToolType.FREE) {

                        ShapeData shape =
                                new ShapeData(
                                        ToolType.FREE,
                                        startX,
                                        startY,
                                        endX,
                                        endY,
                                        currentColor,
                                        currentStroke
                                );

                        shapes.add(shape);

                        startX = endX;
                        startY = endY;

                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {

                    int endX = e.getX();
                    int endY = e.getY();

                    if (currentTool != ToolType.FREE) {

                        ShapeData shape =
                                new ShapeData(
                                        currentTool,
                                        startX,
                                        startY,
                                        endX,
                                        endY,
                                        currentColor,
                                        currentStroke
                                );

                        shapes.add(shape);

                        repaint();
                    }
                }
            };

            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 =
                    (Graphics2D) g;

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            for (ShapeData s : shapes) {

                g2.setColor(s.color);

                g2.setStroke(
                        new BasicStroke(
                                s.stroke,
                                BasicStroke.CAP_ROUND,
                                BasicStroke.JOIN_ROUND
                        )
                );

                switch (s.type) {

                    case LINE:

                        g2.drawLine(
                                s.x1,
                                s.y1,
                                s.x2,
                                s.y2
                        );
                        break;

                    case RECT:

                        g2.drawRect(
                                Math.min(s.x1, s.x2),
                                Math.min(s.y1, s.y2),
                                Math.abs(s.x2 - s.x1),
                                Math.abs(s.y2 - s.y1)
                        );
                        break;

                    case OVAL:

                        g2.drawOval(
                                Math.min(s.x1, s.x2),
                                Math.min(s.y1, s.y2),
                                Math.abs(s.x2 - s.x1),
                                Math.abs(s.y2 - s.y1)
                        );
                        break;

                    case FREE:

                        g2.drawLine(
                                s.x1,
                                s.y1,
                                s.x2,
                                s.y2
                        );
                        break;
                }
            }
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                PaintSystem::new
        );
    }
}