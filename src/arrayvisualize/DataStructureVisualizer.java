package arrayvisualize;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * ArrayVisualize.java
 * Single-file Data Structure Visualizer (animated version)
 *
 * Put this file in package arrayvisualize and run.
 */
public class DataStructureVisualizer {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String[] options = {"Array List", "Linked List", "Stack", "Queue", "Tree", "Graph"};
            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Select a Data Structure to Visualize:",
                    "Data Structure Visualizer",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            switch (choice) {
                case 0 -> new ArrayListVisualizer().setVisible(true);
                case 1 -> new LinkedListVisualizer().setVisible(true);
                case 2 -> new StackVisualizer().setVisible(true);
                case 3 -> new QueueVisualizer().setVisible(true);
                case 4 -> new TreeVisualizer().setVisible(true);
                case 5 -> new GraphVisualizer().setVisible(true);
                default -> System.exit(0);
            }
        });
    }
}

/* ==========================================================
   ARRAY LIST VISUALIZER (with bubble sort + binary search animation)
   ========================================================== */
class ArrayListVisualizer extends JFrame {
    private final ArrayList<Integer> array = new ArrayList<>();
    private final JTextField inputField = new JTextField(8);
    private final JTextArea logArea = new JTextArea();
    private final ArrayPanel panel = new ArrayPanel(array);

    // animation highlights
    private volatile int highlightA = -1;
    private volatile int highlightB = -1;
    private volatile java.util.List<Integer> multiHighlights = new ArrayList<>();

    public ArrayListVisualizer() {
        setTitle("Array List Visualizer (Animated)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        Collections.addAll(array, 10, 40, 25, 60, 20);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton insertBtn = new JButton("Insert");
        JButton deleteBtn = new JButton("Delete");
        JButton bubbleBtn = new JButton("Bubble Sort (Animate)");
        JButton binaryBtn = new JButton("Binary Search (Animate)");
        JButton shuffleBtn = new JButton("Shuffle");
        JButton clearBtn = new JButton("Clear");
        JButton traverseBtn = new JButton("Traverse");

        top.add(new JLabel("Value:"));
        top.add(inputField);
        top.add(insertBtn);
        top.add(deleteBtn);
        top.add(bubbleBtn);
        top.add(binaryBtn);
        top.add(shuffleBtn);
        top.add(traverseBtn);
        top.add(clearBtn);

        add(top, BorderLayout.NORTH);

        panel.setPreferredSize(new Dimension(980, 420));
        add(panel, BorderLayout.CENTER);

        logArea.setEditable(false);
        JScrollPane sp = new JScrollPane(logArea);
        sp.setPreferredSize(new Dimension(980, 140));
        sp.setBorder(BorderFactory.createTitledBorder("Logs"));
        add(sp, BorderLayout.SOUTH);

        // Actions
        insertBtn.addActionListener(e -> {
            try {
                int v = Integer.parseInt(inputField.getText().trim());
                array.add(v);
                log("Inserted: " + v);
                inputField.setText("");
                panel.repaint();
            } catch (Exception ex) {
                log("Enter a valid integer to insert.");
            }
        });

        deleteBtn.addActionListener(e -> {
            try {
                int v = Integer.parseInt(inputField.getText().trim());
                if (array.remove((Integer) v)) {
                    log("Deleted: " + v);
                } else {
                    log("Value not found: " + v);
                }
                inputField.setText("");
                panel.repaint();
            } catch (Exception ex) {
                log("Enter a valid integer to delete.");
            }
        });

        shuffleBtn.addActionListener(e -> {
            Collections.shuffle(array);
            log("Shuffled array: " + array);
            panel.repaint();
        });

        clearBtn.addActionListener(e -> {
            array.clear();
            log("Cleared array.");
            panel.repaint();
        });

        traverseBtn.addActionListener(e -> {
            if (array.isEmpty()) log("Array empty.");
            else {
                log("Traverse: " + array);
                // brief highlight animation across elements
                new Thread(() -> {
                    for (int i = 0; i < array.size(); i++) {
                        highlightA = i;
                        panel.repaint();
                        sleep(250);
                    }
                    highlightA = -1;
                    panel.repaint();
                }).start();
            }
        });

        bubbleBtn.addActionListener(e -> {
            if (array.size() < 2) { log("Not enough elements for sort."); return; }
            new Thread(() -> bubbleSortAnimated()).start();
        });

        binaryBtn.addActionListener(e -> {
            if (array.isEmpty()) { log("Array empty."); return; }
            String input = inputField.getText().trim();
            if (input.isEmpty()) { log("Enter value to search."); return; }
            try {
                int target = Integer.parseInt(input);
                // require sorted
                if (!isSorted(array)) {
                    log("Array not sorted. Sorting first for binary search.");
                    Collections.sort(array);
                    log("Sorted automatically: " + array);
                    panel.repaint();
                    sleep(300);
                }
                new Thread(() -> binarySearchAnimated(target)).start();
            } catch (Exception ex) {
                log("Enter a valid integer for binary search.");
            } finally { inputField.setText(""); }
        });

        log("Initialized: " + array);
    }

    private void bubbleSortAnimated() {
        log("Starting bubble sort (animated)...");
        int n = array.size();
        try {
            for (int i = 0; i < n - 1; i++) {
                boolean swapped = false;
                for (int j = 0; j < n - i - 1; j++) {
                    highlightA = j;
                    highlightB = j + 1;
                    panel.repaint();
                    sleep(350);
                    if (array.get(j) > array.get(j + 1)) {
                        Collections.swap(array, j, j + 1);
                        swapped = true;
                        log("Swapped positions " + j + " and " + (j + 1) + " -> " + array);
                        panel.repaint();
                        sleep(350);
                    }
                }
                if (!swapped) break;
            }
        } finally {
            highlightA = highlightB = -1;
            panel.repaint();
            log("Bubble sort completed: " + array);
        }
    }

    private void binarySearchAnimated(int target) {
        log("Binary search (animated) for " + target + "...");
        int left = 0, right = array.size() - 1;
        try {
            while (left <= right) {
                int mid = (left + right) / 2;
                multiHighlights = Arrays.asList(left, mid, right);
                panel.repaint();
                sleep(500);
                if (array.get(mid) == target) {
                    log("Found " + target + " at index " + mid);
                    return;
                } else if (array.get(mid) < target) {
                    left = mid + 1;
                } else {
                    right = mid - 1;
                }
            }
            log("Value " + target + " not found.");
        } finally {
            multiHighlights = new ArrayList<>();
            panel.repaint();
        }
    }

    private boolean isSorted(ArrayList<Integer> arr) {
        for (int i = 1; i < arr.size(); i++) if (arr.get(i) < arr.get(i - 1)) return false;
        return true;
    }

    private void log(String s) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(s + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void sleep(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
    }

    // Inner panel draws the array and highlights
    class ArrayPanel extends JPanel {
        private final ArrayList<Integer> arrayRef;
        public ArrayPanel(ArrayList<Integer> arr) { this.arrayRef = arr; }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int x = 30;
            int y = getHeight() / 2;
            int boxW = 70, boxH = 40;
            for (int i = 0; i < arrayRef.size(); i++) {
                boolean ha = (i == highlightA);
                boolean hb = (i == highlightB);
                boolean multi = (multiHighlights != null && multiHighlights.contains(i));
                if (ha || hb) g.setColor(new Color(255, 220, 150));
                else if (multi) g.setColor(new Color(255, 180, 180));
                else g.setColor(new Color(173, 216, 230));
                g.fillRect(x, y - boxH / 2, boxW, boxH);
                g.setColor(Color.BLACK);
                g.drawRect(x, y - boxH / 2, boxW, boxH);
                String text = String.valueOf(arrayRef.get(i));
                g.drawString(text, x + boxW / 2 - g.getFontMetrics().stringWidth(text) / 2, y + 5);
                g.drawString(String.valueOf(i), x + boxW / 2 - 4, y + boxH / 2 + 12);
                x += boxW + 12;
            }
            if (arrayRef.isEmpty()) {
                g.setColor(Color.GRAY);
                g.drawString("[empty]", getWidth() / 2 - 20, y);
            }
        }
    }
}

/* ==========================================================
   LINKED LIST VISUALIZER (animated search + simple insert/delete)
   ========================================================== */
class LinkedListVisualizer extends JFrame {
    private final LinkedList<Integer> list = new LinkedList<>();
    private final JTextField inputField = new JTextField(8);
    private final JTextArea logArea = new JTextArea();
    private final LinkedPanel panel = new LinkedPanel(list);

    private volatile int highlightIndex = -1;

    public LinkedListVisualizer() {
        setTitle("Linked List Visualizer (Animated)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        list.addAll(Arrays.asList(5, 15, 25, 35));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton insertBtn = new JButton("Insert End (Animate)");
        JButton deleteBtn = new JButton("Delete");
        JButton searchBtn = new JButton("Search (Animate)");
        JButton traverseBtn = new JButton("Traverse");
        JButton clearBtn = new JButton("Clear");

        top.add(new JLabel("Value:"));
        top.add(inputField);
        top.add(insertBtn);
        top.add(deleteBtn);
        top.add(searchBtn);
        top.add(traverseBtn);
        top.add(clearBtn);

        add(top, BorderLayout.NORTH);
        panel.setPreferredSize(new Dimension(920,420));
        add(panel, BorderLayout.CENTER);

        logArea.setEditable(false);
        JScrollPane sp = new JScrollPane(logArea);
        sp.setBorder(BorderFactory.createTitledBorder("Logs"));
        sp.setPreferredSize(new Dimension(920,120));
        add(sp, BorderLayout.SOUTH);

        insertBtn.addActionListener(e -> {
            try {
                int v = Integer.parseInt(inputField.getText().trim());
                // animate insertion (highlight end)
                new Thread(() -> {
                    list.add(v);
                    log("Inserted: " + v);
                    highlightIndex = list.size()-1;
                    panel.repaint();
                    sleep(500);
                    highlightIndex = -1;
                    panel.repaint();
                }).start();
                inputField.setText("");
            } catch (Exception ex) { log("Enter valid integer."); }
        });

        deleteBtn.addActionListener(e -> {
            try {
                int v = Integer.parseInt(inputField.getText().trim());
                if (list.remove((Integer) v)) log("Deleted: " + v);
                else log("Not found: " + v);
                panel.repaint();
                inputField.setText("");
            } catch (Exception ex) { log("Enter valid integer."); }
        });

        searchBtn.addActionListener(e -> {
            try {
                int v = Integer.parseInt(inputField.getText().trim());
                new Thread(() -> searchAnimated(v)).start();
                inputField.setText("");
            } catch (Exception ex) { log("Enter valid integer."); }
        });

        traverseBtn.addActionListener(e -> {
            if (list.isEmpty()) log("List empty.");
            else {
                log("Traversing list...");
                new Thread(() -> {
                    for (int i = 0; i < list.size(); i++) {
                        highlightIndex = i;
                        panel.repaint();
                        log("Node " + i + " -> " + list.get(i));
                        sleep(350);
                    }
                    highlightIndex = -1;
                    panel.repaint();
                }).start();
            }
        });

        clearBtn.addActionListener(e -> {
            list.clear();
            log("Cleared list.");
            panel.repaint();
        });

        log("Initialized: " + list);
    }

    private void searchAnimated(int target) {
        log("Searching for " + target + " (animated)...");
        for (int i = 0; i < list.size(); i++) {
            highlightIndex = i;
            panel.repaint();
            sleep(450);
            if (list.get(i) == target) {
                log("Found " + target + " at position " + i);
                highlightIndex = -1;
                panel.repaint();
                return;
            }
        }
        log("Value " + target + " not found.");
        highlightIndex = -1;
        panel.repaint();
    }

    private void log(String s) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(s + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void sleep(int ms) { try { Thread.sleep(ms); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); } }

    class LinkedPanel extends JPanel {
        private final LinkedList<Integer> ref;
        public LinkedPanel(LinkedList<Integer> r) { this.ref = r; }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int x = 30, y = getHeight()/2, w = 80, h = 40;
            for (int i = 0; i < ref.size(); i++) {
                boolean hil = (i == highlightIndex);
                g.setColor(hil ? new Color(255,200,120) : new Color(144,238,144));
                g.fillRect(x, y - h/2, w, h);
                g.setColor(Color.BLACK);
                g.drawRect(x, y - h/2, w, h);
                String text = String.valueOf(ref.get(i));
                g.drawString(text, x + w/2 - g.getFontMetrics().stringWidth(text)/2, y+5);
                if (i < ref.size()-1) {
                    int x1 = x + w, y1 = y;
                    int x2 = x + w + 40, y2 = y;
                    g.drawLine(x1, y1, x2, y2);
                    g.drawString("→", x + w + 15, y + 5);
                }
                x += w + 50;
            }
            if (ref.isEmpty()) {
                g.setColor(Color.GRAY);
                g.drawString("[empty]", getWidth()/2 - 20, y);
            }
        }
    }
}

/* ==========================================================
   STACK VISUALIZER (push/pop animations)
   ========================================================== */
class StackVisualizer extends JFrame {
    private final Stack<Integer> stack = new Stack<>();
    private final JTextField inputField = new JTextField(8);
    private final JTextArea logArea = new JTextArea();
    private final StackPanel panel = new StackPanel(stack);

    public StackVisualizer() {
        setTitle("Stack Visualizer (Animated)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6,6));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton pushBtn = new JButton("Push");
        JButton popBtn = new JButton("Pop");
        JButton peekBtn = new JButton("Peek");
        JButton clearBtn = new JButton("Clear");
        top.add(new JLabel("Value:"));
        top.add(inputField);
        top.add(pushBtn);
        top.add(popBtn);
        top.add(peekBtn);
        top.add(clearBtn);

        add(top, BorderLayout.NORTH);
        panel.setPreferredSize(new Dimension(480,420));
        add(panel, BorderLayout.CENTER);

        logArea.setEditable(false);
        JScrollPane sp = new JScrollPane(logArea);
        sp.setBorder(BorderFactory.createTitledBorder("Logs"));
        sp.setPreferredSize(new Dimension(480,140));
        add(sp, BorderLayout.SOUTH);

        pushBtn.addActionListener(e -> {
            try {
                int v = Integer.parseInt(inputField.getText().trim());
                new Thread(() -> {
                    log("Pushing: " + v);
                    stack.push(v);
                    panel.repaint();
                    sleep(300);
                }).start();
                inputField.setText("");
            } catch (Exception ex) { log("Enter an integer."); }
        });

        popBtn.addActionListener(e -> {
            new Thread(() -> {
                if (stack.isEmpty()) log("Stack empty.");
                else {
                    int val = stack.pop();
                    log("Popped: " + val);
                    panel.repaint();
                }
            }).start();
        });

        peekBtn.addActionListener(e -> {
            if (stack.isEmpty()) log("Stack empty.");
            else log("Top: " + stack.peek());
        });

        clearBtn.addActionListener(e -> {
            stack.clear();
            panel.repaint();
            log("Cleared stack.");
        });

        log("Stack ready.");
    }

    private void log(String s) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(s + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    private void sleep(int ms){ try{ Thread.sleep(ms);}catch(InterruptedException ignored){ Thread.currentThread().interrupt(); } }
}

/* ==========================================================
   QUEUE VISUALIZER (enqueue/dequeue animations)
   ========================================================== */
class QueueVisualizer extends JFrame {
    private final Queue<Integer> queue = new LinkedList<>();
    private final JTextField inputField = new JTextField(8);
    private final JTextArea logArea = new JTextArea();
    private final QueuePanel panel = new QueuePanel(queue);

    public QueueVisualizer() {
        setTitle("Queue Visualizer (Animated)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6,6));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton enq = new JButton("Enqueue");
        JButton deq = new JButton("Dequeue");
        JButton peek = new JButton("Peek");
        JButton clear = new JButton("Clear");
        top.add(new JLabel("Value:"));
        top.add(inputField);
        top.add(enq);
        top.add(deq);
        top.add(peek);
        top.add(clear);
        add(top, BorderLayout.NORTH);

        panel.setPreferredSize(new Dimension(820,420));
        add(panel, BorderLayout.CENTER);

        logArea.setEditable(false);
        JScrollPane sp = new JScrollPane(logArea);
        sp.setBorder(BorderFactory.createTitledBorder("Logs"));
        sp.setPreferredSize(new Dimension(820,140));
        add(sp, BorderLayout.SOUTH);

        enq.addActionListener(e -> {
            try {
                int v = Integer.parseInt(inputField.getText().trim());
                new Thread(() -> {
                    queue.offer(v);
                    log("Enqueued: " + v);
                    panel.repaint();
                    sleep(250);
                }).start();
                inputField.setText("");
            } catch (Exception ex) { log("Enter integer."); }
        });

        deq.addActionListener(e -> new Thread(() -> {
            if (queue.isEmpty()) log("Queue empty.");
            else {
                int val = queue.poll();
                log("Dequeued: " + val);
                panel.repaint();
            }
        }).start());

        peek.addActionListener(e -> {
            if (queue.isEmpty()) log("Queue empty.");
            else log("Front: " + queue.peek());
        });

        clear.addActionListener(e -> {
            queue.clear();
            panel.repaint();
            log("Cleared queue.");
        });

        log("Queue ready.");
    }
    private void log(String s) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(s + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    private void sleep(int ms){ try{ Thread.sleep(ms);}catch(InterruptedException ignored){ Thread.currentThread().interrupt(); } }
}

/* ==========================================================
   TREE VISUALIZER (insert/search/traverse with animation)
   Simple binary tree with integer nodes
   ========================================================== */
class TreeVisualizer extends JFrame {
    private TreeNode root = null;
    private final TreeDisplay panel = new TreeDisplay();
    private final JTextField input = new JTextField(8);
    private final JTextArea logArea = new JTextArea();

    public TreeVisualizer() {
        setTitle("Tree Visualizer (Binary Search Tree) - Animated");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6,6));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton insert = new JButton("Insert (Animate)");
        JButton delete = new JButton("Delete");
        JButton search = new JButton("Search (Animate)");
        JButton inorder = new JButton("Inorder (Animate)");
        JButton clear = new JButton("Clear");
        top.add(new JLabel("Value:"));
        top.add(input);
        top.add(insert);
        top.add(delete);
        top.add(search);
        top.add(inorder);
        top.add(clear);
        add(top, BorderLayout.NORTH);

        panel.setPreferredSize(new Dimension(980,420));
        add(panel, BorderLayout.CENTER);

        logArea.setEditable(false);
        JScrollPane sp = new JScrollPane(logArea);
        sp.setBorder(BorderFactory.createTitledBorder("Logs"));
        sp.setPreferredSize(new Dimension(980,140));
        add(sp, BorderLayout.SOUTH);

        insert.addActionListener(e -> {
            try {
                int v = Integer.parseInt(input.getText().trim());
                new Thread(() -> {
                    root = insertBST(root, v);
                    log("Inserted: " + v);
                    panel.repaint();
                }).start();
                input.setText("");
            } catch (Exception ex) { log("Enter integer."); }
        });

        delete.addActionListener(e -> {
            try {
                int v = Integer.parseInt(input.getText().trim());
                root = deleteBST(root, v);
                log("Attempted delete: " + v);
                panel.repaint();
                input.setText("");
            } catch (Exception ex) { log("Enter integer."); }
        });

        search.addActionListener(e -> {
            try {
                int v = Integer.parseInt(input.getText().trim());
                new Thread(() -> searchAnimate(v)).start();
                input.setText("");
            } catch (Exception ex) { log("Enter integer."); }
        });

        inorder.addActionListener(e -> {
            new Thread(() -> inorderAnimate()).start();
        });

        clear.addActionListener(e -> {
            root = null;
            log("Cleared tree.");
            panel.repaint();
        });

        // seed some nodes
        SwingUtilities.invokeLater(() -> {
            int[] seeds = {50, 30, 70, 20, 40, 60, 80};
            for (int s : seeds) root = insertBST(root, s);
            panel.repaint();
            log("Initialized BST with seeds.");
        });
    }

    private TreeNode insertBST(TreeNode node, int val) {
        if (node == null) return new TreeNode(val);
        if (val < node.val) node.left = insertBST(node.left, val);
        else if (val > node.val) node.right = insertBST(node.right, val);
        return node;
    }

    private TreeNode deleteBST(TreeNode node, int val) {
        if (node == null) return null;
        if (val < node.val) node.left = deleteBST(node.left, val);
        else if (val > node.val) node.right = deleteBST(node.right, val);
        else {
            // delete this node
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            // two children: replace with inorder successor
            TreeNode succ = node.right;
            while (succ.left != null) succ = succ.left;
            node.val = succ.val;
            node.right = deleteBST(node.right, succ.val);
        }
        return node;
    }

    private void searchAnimate(int target) {
        log("Searching " + target + "...");
        TreeNode cur = root;
        while (cur != null) {
            panel.setHighlight(cur.val);
            panel.repaint();
            sleep(600);
            if (cur.val == target) {
                log("Found " + target);
                panel.clearHighlight();
                panel.repaint();
                return;
            } else if (target < cur.val) cur = cur.left;
            else cur = cur.right;
        }
        log("Not found: " + target);
        panel.clearHighlight();
        panel.repaint();
    }

    private void inorderAnimate() {
        log("Inorder traversal (animated)...");
        List<Integer> list = new ArrayList<>();
        collectInorder(root, list);
        for (int v : list) {
            panel.setHighlight(v);
            panel.repaint();
            sleep(450);
            log(String.valueOf(v));
        }
        panel.clearHighlight();
        panel.repaint();
        log("Inorder done.");
    }

    private void collectInorder(TreeNode n, List<Integer> out) {
        if (n == null) return;
        collectInorder(n.left, out);
        out.add(n.val);
        collectInorder(n.right, out);
    }

    private void log(String s) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(s + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void sleep(int ms) { try { Thread.sleep(ms); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); } }

    class TreeDisplay extends JPanel {
        private Integer highlightVal = null;
        public void setHighlight(int v) { highlightVal = v; }
        public void clearHighlight() { highlightVal = null; }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (root == null) {
                g.setColor(Color.GRAY);
                g.drawString("[empty tree]", getWidth()/2 - 30, 30);
            } else {
                drawNode(g, root, getWidth()/2, 40, getWidth()/6);
            }
        }

        private void drawNode(Graphics g, TreeNode node, int x, int y, int offset) {
            if (node == null) return;
            // line to left
            if (node.left != null) {
                g.setColor(Color.BLACK);
                g.drawLine(x, y + 20, x - offset, y + 70 - 20);
            }
            if (node.right != null) {
                g.setColor(Color.BLACK);
                g.drawLine(x, y + 20, x + offset, y + 70 - 20);
            }
            // node circle
            if (highlightVal != null && highlightVal == node.val) g.setColor(new Color(255, 200, 120));
            else g.setColor(new Color(173, 216, 230));
            g.fillOval(x - 20, y - 20, 40, 40);
            g.setColor(Color.BLACK);
            g.drawOval(x - 20, y - 20, 40, 40);
            String s = String.valueOf(node.val);
            g.drawString(s, x - g.getFontMetrics().stringWidth(s)/2, y + 6);
            // children
            drawNode(g, node.left, x - offset, y + 70, offset / 2);
            drawNode(g, node.right, x + offset, y + 70, offset / 2);
        }
    }
}

/* ==========================================================
   GRAPH VISUALIZER (add vertex/edge + BFS/DFS animation)
   ========================================================== */
class GraphVisualizer extends JFrame {
    private final Map<String, Set<String>> adj = new LinkedHashMap<>();
    private final Map<String, Point> positions = new HashMap<>();
    private final JTextField inputField = new JTextField(14);
    private final JTextArea logArea = new JTextArea();
    private final GraphPanel panel = new GraphPanel();

    public GraphVisualizer() {
        setTitle("Graph Visualizer (Animated BFS/DFS)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6,6));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addV = new JButton("Add Vertex (label)");
        JButton addE = new JButton("Add Edge (a,b)");
        JButton bfs = new JButton("BFS (from)");
        JButton dfs = new JButton("DFS (from)");
        JButton clear = new JButton("Clear");
        top.add(new JLabel("Input:"));
        top.add(inputField);
        top.add(addV);
        top.add(addE);
        top.add(bfs);
        top.add(dfs);
        top.add(clear);
        add(top, BorderLayout.NORTH);

        panel.setPreferredSize(new Dimension(980,420));
        add(panel, BorderLayout.CENTER);

        logArea.setEditable(false);
        JScrollPane sp = new JScrollPane(logArea);
        sp.setBorder(BorderFactory.createTitledBorder("Logs"));
        sp.setPreferredSize(new Dimension(980,140));
        add(sp, BorderLayout.SOUTH);

        addV.addActionListener(e -> {
            String label = inputField.getText().trim();
            if (label.isEmpty()) { log("Enter vertex label."); return; }
            addVertex(label);
            inputField.setText("");
        });

        addE.addActionListener(e -> {
            String txt = inputField.getText().trim();
            if (!txt.contains(",")) { log("Edge format: a,b"); return; }
            String[] parts = txt.split(",");
            if (parts.length != 2) { log("Edge format: a,b"); return; }
            addEdge(parts[0].trim(), parts[1].trim());
            inputField.setText("");
        });

        bfs.addActionListener(e -> {
            String start = inputField.getText().trim();
            if (start.isEmpty()) { log("Enter start vertex."); return; }
            new Thread(() -> bfsAnimate(start)).start();
            inputField.setText("");
        });

        dfs.addActionListener(e -> {
            String start = inputField.getText().trim();
            if (start.isEmpty()) { log("Enter start vertex."); return; }
            new Thread(() -> dfsAnimate(start)).start();
            inputField.setText("");
        });

        clear.addActionListener(e -> {
            adj.clear();
            positions.clear();
            panel.repaint();
            log("Cleared graph.");
        });

        // seed small graph
        SwingUtilities.invokeLater(() -> {
            addVertex("A"); addVertex("B"); addVertex("C"); addEdge("A","B"); addEdge("A","C");
            panel.repaint();
            log("Initialized sample graph.");
        });
    }

    private void addVertex(String v) {
        if (!adj.containsKey(v)) {
            adj.put(v, new LinkedHashSet<>());
            recomputePositions();
            log("Added vertex " + v);
            panel.repaint();
        } else log("Vertex exists: " + v);
    }

    private void addEdge(String a, String b) {
        addVertex(a); addVertex(b);
        adj.get(a).add(b);
        adj.get(b).add(a);
        recomputePositions();
        log("Added edge " + a + " - " + b);
        panel.repaint();
    }

    private void recomputePositions() {
        positions.clear();
        int n = Math.max(1, adj.size());
        int cx = panel.getWidth()/2 == 0 ? 480 : panel.getWidth()/2;
        int cy = panel.getHeight()/2 == 0 ? 210 : panel.getHeight()/2;
        int r = Math.min(cx, cy) - 80;
        int i = 0;
        for (String k : adj.keySet()) {
            double angle = 2*Math.PI * i / n;
            int px = cx + (int)(Math.cos(angle) * r);
            int py = cy + (int)(Math.sin(angle) * r);
            positions.put(k, new Point(px, py));
            i++;
        }
    }

    private void bfsAnimate(String start) {
        if (!adj.containsKey(start)) { log("Start vertex not present."); return; }
        log("BFS from " + start);
        Set<String> vis = new HashSet<>();
        Queue<String> q = new LinkedList<>();
        q.add(start); vis.add(start);
        while (!q.isEmpty()) {
            String u = q.poll();
            panel.setHighlight(u);
            panel.repaint();
            log("Visited " + u);
            sleep(600);
            for (String v : adj.getOrDefault(u, Collections.emptySet())) {
                if (!vis.contains(v)) { vis.add(v); q.add(v); }
            }
        }
        panel.clearHighlight();
        panel.repaint();
        log("BFS complete.");
    }

    private void dfsAnimate(String start) {
        if (!adj.containsKey(start)) { log("Start vertex not present."); return; }
        log("DFS from " + start);
        Set<String> vis = new HashSet<>();
        dfsRec(start, vis);
        panel.clearHighlight();
        panel.repaint();
        log("DFS complete.");
    }

    private void dfsRec(String u, Set<String> vis) {
        vis.add(u);
        panel.setHighlight(u);
        panel.repaint();
        log("Visited " + u);
        sleep(600);
        for (String v : adj.getOrDefault(u, Collections.emptySet())) {
            if (!vis.contains(v)) dfsRec(v, vis);
        }
    }

    private void log(String s) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(s + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void sleep(int ms) { try { Thread.sleep(ms); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); } }

    class GraphPanel extends JPanel {
        private String highlight = null;
        public void setHighlight(String s) { highlight = s; }
        public void clearHighlight() { highlight = null; }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (positions.isEmpty()) recomputePositions();
            // draw edges
            g.setColor(Color.DARK_GRAY);
            for (Map.Entry<String, Set<String>> e : adj.entrySet()) {
                Point pu = positions.get(e.getKey());
                if (pu == null) continue;
                for (String v : e.getValue()) {
                    Point pv = positions.get(v);
                    if (pv == null) continue;
                    if (e.getKey().compareTo(v) <= 0) g.drawLine(pu.x, pu.y, pv.x, pv.y);
                }
            }
            // draw nodes
            for (String v : adj.keySet()) {
                Point p = positions.get(v);
                if (p == null) continue;
                boolean hil = (highlight != null && highlight.equals(v));
                g.setColor(hil ? new Color(255,200,120) : Color.ORANGE);
                g.fillOval(p.x - 20, p.y - 20, 40, 40);
                g.setColor(Color.BLACK);
                g.drawOval(p.x - 20, p.y - 20, 40, 40);
                g.drawString(v, p.x - 6, p.y + 6);
            }
            if (adj.isEmpty()) {
                g.setColor(Color.GRAY);
                g.drawString("[empty graph]", getWidth()/2 - 40, getHeight()/2);
            }
        }
    }
}

/* ==========================================================
   Panels used by multiple visualizers (StackPanel, QueuePanel)
   ========================================================== */
class StackPanel extends JPanel {
    private final Stack<Integer> stack;
    public StackPanel(Stack<Integer> s) { this.stack = s; }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int x = getWidth()/2 - 30;
        int baseY = getHeight() - 40;
        int h = 36, w = 100;
        for (int i = 0; i < stack.size(); i++) {
            int idx = stack.size() - 1 - i;
            int y = baseY - i*(h+6);
            g.setColor(new Color(255,182,193));
            g.fillRect(x, y - h, w, h);
            g.setColor(Color.BLACK);
            g.drawRect(x, y - h, w, h);
            String s = String.valueOf(stack.get(idx));
            g.drawString(s, x + w/2 - g.getFontMetrics().stringWidth(s)/2, y - h/2 + 5);
        }
        if (stack.isEmpty()) {
            g.setColor(Color.GRAY);
            g.drawString("[stack empty]", getWidth()/2 - 30, getHeight()/2);
        }
    }
}

class QueuePanel extends JPanel {
    private final Queue<Integer> queue;
    public QueuePanel(Queue<Integer> q) { this.queue = q; }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int x = 40, y = getHeight()/2, w = 70, h = 50;
        int i = 0;
        for (int val : queue) {
            int px = x + i*(w + 20);
            g.setColor(new Color(255,255,153));
            g.fillRect(px, y - h/2, w, h);
            g.setColor(Color.BLACK);
            g.drawRect(px, y - h/2, w, h);
            String s = String.valueOf(val);
            g.drawString(s, px + w/2 - g.getFontMetrics().stringWidth(s)/2, y + 5);
            if (i < queue.size()-1) g.drawLine(px + w, y, px + w + 10, y);
            i++;
        }
        if (queue.isEmpty()) {
            g.setColor(Color.GRAY);
            g.drawString("[queue empty]", getWidth()/2 - 30, y);
        }
    }
}

/* ==========================================================
   Simple TreeNode class used earlier
   ========================================================== */
class TreeNode {
    int val;
    TreeNode left, right;
    TreeNode(int v) { this.val = v; }
}