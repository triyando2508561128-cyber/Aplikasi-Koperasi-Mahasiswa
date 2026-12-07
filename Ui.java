package kopmaku;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToDoubleFunction;

/** Palet warna, komponen kecil, dan pembantu tampilan. */
final class Ui {
    private Ui() {}

    static final Color BG = new Color(0xf6f1fb), PANEL = Color.WHITE, PANEL2 = new Color(0xefe6fa),
            LINE = new Color(0xd6c4ee), INK = new Color(0x2a1450), MUT = new Color(0x6b5a8a),
            PINK = new Color(0xc81d68), ACC = new Color(0x6d2fc4), OK = new Color(0x1e7a52),
            WARN = new Color(0xa5680d), TH = new Color(0xf3e9dd), THINK = new Color(0x4a3320),
            BAR = new Color(0x9a7b4f);
    static final Font F = new Font("SansSerif", Font.PLAIN, 13), FB = F.deriveFont(Font.BOLD),
            H3 = F.deriveFont(Font.BOLD, 16f);

    static final int PRI = 0, GHO = 1, NAV = 2;

    /** Dipanggil bila klik tombol menimbulkan error database (diatur oleh App). */
    static Consumer<DbException> errorHandler = e -> { };

    @SuppressWarnings("serial")
    static class Btn extends JButton {
        final int kind;
        Btn(String text, int kind, Runnable r) {
            super(text);
            this.kind = kind;
            setFont(FB); setFocusPainted(false); setBorderPainted(false);
            setContentAreaFilled(false); setOpaque(false);
            setForeground(kind == PRI ? Color.WHITE : INK);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));
            addActionListener(e -> {
                try { r.run(); } catch (DbException ex) { errorHandler.accept(ex); }
            });
        }
        Btn pad(int v, int h) { setBorder(new EmptyBorder(v, h, v, h)); return this; }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean hov = getModel().isRollover() && isEnabled();
            if (kind == PRI) {
                g2.setColor(!isEnabled() ? new Color(0xe3bfd1) : hov ? PINK.brighter() : PINK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else {
                if (kind == GHO || hov) {
                    g2.setColor(hov ? PANEL2 : PANEL);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                if (kind == GHO) {
                    g2.setColor(LINE);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    @SuppressWarnings("serial")
    static class Page extends JPanel {
        Page() { setLayout(new BoxLayout(this, BoxLayout.Y_AXIS)); setOpaque(false); }
        Page put(JComponent c) {
            c.setAlignmentX(0f);
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
            add(c); add(Box.createVerticalStrut(14));
            return this;
        }
    }

    @SuppressWarnings("serial")
    static class Chart extends JPanel {
        final double[] v; final String[] l;
        Chart(double[] v, String[] l) {
            this.v = v; this.l = l; setOpaque(false);
            setPreferredSize(new Dimension(300, 200));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double mx = 1; for (double x : v) mx = Math.max(mx, x);
            int w = getWidth(), h = getHeight(), n = v.length, slot = w / n, bw = Math.min(48, slot - 20);
            g2.setFont(F.deriveFont(12f));
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < n; i++) {
                int bh = (int) Math.max(4, v[i] / mx * (h - 54));
                int x = i * slot + (slot - bw) / 2, y = h - 24 - bh;
                g2.setColor(BAR); g2.fillRoundRect(x, y, bw, bh, 6, 6);
                g2.setColor(INK); g2.drawString(l[i], x + (bw - fm.stringWidth(l[i])) / 2, h - 6);
                String val = Math.round(v[i] / 1000) + "k";
                g2.setColor(MUT); g2.drawString(val, x + (bw - fm.stringWidth(val)) / 2, y - 4);
            }
            g2.dispose();
        }
    }

    // ---------- Format & hitung ----------
    static String rp(double n) {
        return "Rp " + NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(Math.round(n));
    }
    static <T> double sum(Collection<T> c, ToDoubleFunction<T> f) {
        double s = 0; for (T x : c) s += f.applyAsDouble(x); return s;
    }
    static int num(String s) { return Integer.parseInt(s.trim().replaceAll("[.,\\s]", "")); }

    // ---------- Komponen ----------
    static JLabel lbl(String t, Font f, Color c) { JLabel l = new JLabel(t); l.setFont(f); l.setForeground(c); return l; }
    static JLabel h2(String t) { return lbl(t, F.deriveFont(Font.BOLD, 24f), PINK); }
    static JLabel h3(String t) { return lbl(t, H3, INK); }
    static JLabel mut(String t) { return lbl(t, F, MUT); }

    static JPanel row(Component... cs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); p.setOpaque(false);
        for (Component c : cs) { p.add(c); p.add(Box.createHorizontalStrut(12)); }
        return p;
    }
    static JPanel badge(String t) {
        JLabel l = lbl(t, F.deriveFont(Font.BOLD, 12f), Color.WHITE);
        l.setOpaque(true); l.setBackground(PINK); l.setBorder(new EmptyBorder(4, 12, 4, 12));
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); p.setOpaque(false); p.add(l);
        return p;
    }
    static JPanel card(JComponent... cs) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setBackground(PANEL);
        p.setBorder(new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(14, 18, 14, 18)));
        for (int i = 0; i < cs.length; i++) {
            cs[i].setAlignmentX(0f); p.add(cs[i]);
            if (i < cs.length - 1) p.add(Box.createVerticalStrut(8));
        }
        return p;
    }
    static JPanel stat(String big, String label) { return card(lbl(big, F.deriveFont(Font.BOLD, 22f), INK), mut(label)); }
    static JPanel grid(int cols, JComponent... cs) {
        JPanel g = new JPanel(new GridLayout(0, cols, 14, 14)); g.setOpaque(false);
        for (JComponent c : cs) g.add(c);
        return g;
    }
    static JTextField tf(String v, int cols) {
        JTextField t = new JTextField(v, cols); t.setFont(F); t.setForeground(INK); t.setBackground(PANEL2);
        t.setBorder(new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(6, 10, 6, 10)));
        return t;
    }
    static JComboBox<String> cb(String... o) {
        JComboBox<String> c = new JComboBox<>(o); c.setFont(F); c.setBackground(PANEL2); c.setForeground(INK); return c;
    }
    static JPanel labeled(String l, JComponent c) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        JLabel a = lbl(l, FB, INK); a.setAlignmentX(0f); c.setAlignmentX(0f);
        p.add(a); p.add(Box.createVerticalStrut(4)); p.add(c);
        return p;
    }
    static JPanel line(String l, JLabel v) {
        JPanel p = new JPanel(new BorderLayout()); p.setOpaque(false);
        p.add(lbl(l, F, INK), BorderLayout.WEST); p.add(v, BorderLayout.EAST);
        return p;
    }
    static DocumentListener dl(Runnable r) {
        return new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { r.run(); }
            public void removeUpdate(DocumentEvent e) { r.run(); }
            public void changedUpdate(DocumentEvent e) { r.run(); }
        };
    }

    @SuppressWarnings("serial")
    static JScrollPane table(String[] cols, List<Object[]> rows) {
        List<Object[]> data = new ArrayList<>();
        for (Object[] r : rows) {
            Object[] s = new Object[r.length];
            for (int i = 0; i < r.length; i++) s[i] = String.valueOf(r[i]);
            data.add(s);
        }
        if (data.isEmpty()) {
            Object[] e = new Object[cols.length]; Arrays.fill(e, ""); e[0] = "Belum ada data."; data.add(e);
        }
        DefaultTableModel m = new DefaultTableModel(data.toArray(new Object[0][]), cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(m);
        t.setFont(F); t.setRowHeight(30); t.setShowVerticalLines(false); t.setGridColor(LINE);
        t.setBackground(PANEL); t.setForeground(INK);
        t.setSelectionBackground(PANEL2); t.setSelectionForeground(INK);
        JTableHeader hd = t.getTableHeader(); hd.setReorderingAllowed(false); hd.setPreferredSize(new Dimension(100, 30));
        hd.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, false, false, r, c);
                l.setBackground(TH); l.setForeground(THINK); l.setFont(FB);
                l.setBorder(new EmptyBorder(0, 10, 0, 10)); l.setHorizontalAlignment(SwingConstants.LEFT);
                return l;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, false, r, c);
                String x = String.valueOf(v);
                Color col = INK;
                if (x.equals("Terverifikasi") || x.equals("Disetujui") || x.equals("Aman")) col = OK;
                else if (x.startsWith("Menunggu") || x.equals("Belum diverifikasi") || x.equals("Menipis")) col = WARN;
                else if (x.equals("Ditolak")) col = PINK;
                l.setForeground(col); l.setFont(col == INK ? F : FB);
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!s) l.setBackground(PANEL);
                return l;
            }
        });
        JScrollPane sp = new JScrollPane(t);
        sp.setColumnHeaderView(hd);
        sp.setBorder(new LineBorder(LINE, 1, true)); sp.getViewport().setBackground(PANEL);
        int h = data.size() * 30 + 36;
        sp.setPreferredSize(new Dimension(100, h));
        return sp;
    }
    static int selRow(JScrollPane sp) { return ((JTable) sp.getViewport().getView()).getSelectedRow(); }
}
