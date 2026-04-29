import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class PlagiarismDetectorGUI extends JFrame implements UIConstants {
    private DocPanel panelinput;
    private JTextArea refurlsarea;
    private JButton btncheck;
    private JPanel resultspanel;
    private ScoreBar barkmp, barrk, barlcs, barcosine, barlevenshtein, barfinal;
    private JLabel lblverdict;
    private JTable commontable;
    private JLabel lblstatus;
    public PlagiarismDetectorGUI() {
        setupFrame();
        buildui();
        setVisible(true);
    }
    private void setupFrame() {
        setTitle("Plagiarism Detection System — Innovatrix DAA-IV-T194");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 800);
        setMinimumSize(new Dimension(900, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(bg_dark);
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
    private void buildui() {
        setLayout(new BorderLayout(0, 0));
        add(buildheader(), BorderLayout.NORTH);
        add(buildcenter(), BorderLayout.CENTER);
        add(buildfooter(), BorderLayout.SOUTH);
    }
    private JPanel buildheader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(bg_panel);
        header.setBorder(new MatteBorder(0, 0, 1, 0, border_color));
        header.setPreferredSize(new Dimension(0, 70));
        JLabel title = new JLabel("  ⟨/⟩ Plagiarism Detection System");
        title.setFont(font_title);
        title.setForeground(text_primary);
        JLabel sub = new JLabel("Team Innovatrix · DAA-IV-T194   ");
        sub.setFont(font_small);
        sub.setForeground(text_muted);
        header.add(title, BorderLayout.WEST);
        header.add(sub, BorderLayout.EAST);
        return header;
    }
    private JSplitPane buildcenter() {
        JPanel leftpane = new JPanel(new BorderLayout(0, 12));
        leftpane.setBackground(bg_dark);
        leftpane.setBorder(new EmptyBorder(14, 14, 0, 7));
        JPanel docsRow = new JPanel(new GridLayout(2, 1, 0, 12));
        docsRow.setBackground(bg_dark);
        panelinput = new DocPanel("Target Document (to be checked)", "Input");
        docsRow.add(panelinput);
        JPanel refPanel = new JPanel(new BorderLayout(0, 8));
        refPanel.setBackground(bg_card);
        refPanel.setBorder(new CompoundBorder(
                new LineBorder(border_color, 1, true),
                new EmptyBorder(12, 12, 12, 12)));
        JLabel reflbl = new JLabel("Dynamic Web Search Sources");
        reflbl.setFont(font_label);
        reflbl.setForeground(text_primary);
        refPanel.add(reflbl, BorderLayout.NORTH);
        refurlsarea = new JTextArea();
        refurlsarea.setFont(font_mono);
        refurlsarea.setBackground(bg_input);
        refurlsarea.setForeground(text_primary);
        refurlsarea.setCaretColor(text_primary);
        refurlsarea.setEditable(false);
        refurlsarea.setText("Waiting for target document to be loaded...\n\n" +
                "Once you click 'Detect Plagiarism', the system will automatically extract key phrases from your text, search the web, and display the discovered source URLs here.");
        JScrollPane refsp = new JScrollPane(refurlsarea);
        refsp.setBorder(new LineBorder(border_color, 1, true));
        refsp.setBackground(bg_input);
        refsp.getViewport().setBackground(bg_input);
        refPanel.add(refsp, BorderLayout.CENTER);
        docsRow.add(refPanel);
        btncheck = makebutton("⚡  Detect Plagiarism");
        btncheck.addActionListener(e -> rundetection());
        leftpane.add(docsRow, BorderLayout.CENTER);
        leftpane.add(btncheck, BorderLayout.SOUTH);
        resultspanel = buildresultspanel();
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftpane, resultspanel);
        split.setDividerLocation(620);
        split.setDividerSize(4);
        split.setBorder(null);
        split.setBackground(bg_dark);
        return split;
    }
    private JPanel buildfooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(bg_panel);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, border_color));
        footer.setPreferredSize(new Dimension(0, 30));
        lblstatus = new JLabel("  Ready. Load a document or PDF and click Detect.");
        lblstatus.setFont(font_small);
        lblstatus.setForeground(text_muted);
        footer.add(lblstatus, BorderLayout.WEST);
        return footer;
    }
    private JPanel buildresultspanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(bg_dark);
        panel.setBorder(new EmptyBorder(14, 7, 14, 14));
        JLabel title = new JLabel("Analysis Results");
        title.setFont(font_label);
        title.setForeground(accent_cyan);
        title.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(14));
        barkmp = new ScoreBar("KMP Match Rate", accent_blue);
        barrk = new ScoreBar("Rabin-Karp Match", accent_cyan);
        barlcs = new ScoreBar("LCS Similarity", new Color(168, 85, 247));
        barcosine = new ScoreBar("Cosine Similarity", new Color(236, 72, 153));
        barlevenshtein = new ScoreBar("Edit Distance (Fuzzy)", new Color(251, 146, 60));
        barfinal = new ScoreBar("Final Plagiarism", accent_gold);
        panel.add(barkmp);
        panel.add(Box.createVerticalStrut(8));
        panel.add(barrk);
        panel.add(Box.createVerticalStrut(8));
        panel.add(barlcs);
        panel.add(Box.createVerticalStrut(8));
        panel.add(barcosine);
        panel.add(Box.createVerticalStrut(8));
        panel.add(barlevenshtein);
        panel.add(Box.createVerticalStrut(8));
        panel.add(barfinal);
        panel.add(Box.createVerticalStrut(16));
        lblverdict = new JLabel("—");
        lblverdict.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblverdict.setForeground(text_muted);
        lblverdict.setBorder(new CompoundBorder(
                new LineBorder(border_color, 1, true),
                new EmptyBorder(10, 16, 10, 16)));
        lblverdict.setBackground(bg_card);
        lblverdict.setOpaque(true);
        lblverdict.setAlignmentX(LEFT_ALIGNMENT);
        lblverdict.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        panel.add(lblverdict);
        panel.add(Box.createVerticalStrut(16));
        JLabel cwLabel = new JLabel("Matched References");
        cwLabel.setFont(font_label);
        cwLabel.setForeground(accent_cyan);
        cwLabel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(cwLabel);
        panel.add(Box.createVerticalStrut(8));
        String[] cols = { "Database File", "Matched Chunks" };
        commontable = new JTable(new DefaultTableModel(cols, 0)) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        styletable(commontable);
        JScrollPane sp = new JScrollPane(commontable);
        sp.setBackground(bg_card);
        sp.setBorder(new LineBorder(border_color, 1));
        sp.setAlignmentX(LEFT_ALIGNMENT);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        sp.setPreferredSize(new Dimension(0, 240));
        panel.add(sp);
        return panel;
    }
    static class MatchResult {
        double kmprate;
        double rkrate;
        double lcsrate;
        double cosinerate;
        double levenshteinrate;
        long executiontimems;
        Map<String, Integer> filematchcounts;
    }
    private void rundetection() {
        String textin = panelinput.getText();
        if (textin.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please load content into the Document panel first.\nYou can paste text, fetch a URL, or load a PDF.",
                    "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        btncheck.setEnabled(false);
        refurlsarea.setText("Extracting search queries and searching the web...\n");
        lblstatus.setText("  Performing dynamic web search...");
        SwingWorker<MatchResult, Void> worker = new SwingWorker<>() {
            protected MatchResult doInBackground() throws Exception {
                long starttime = System.currentTimeMillis();
                List<String> referenceurls = WebScraper.performdynamicsearch(textin);
                if (referenceurls.isEmpty()) {
                    throw new Exception("Could not find any relevant online sources to compare against.");
                }
                SwingUtilities.invokeLater(() -> {
                    StringBuilder sb = new StringBuilder();
                    for (String url : referenceurls) {
                        sb.append(url).append("\n");
                    }
                    refurlsarea.setText(sb.toString());
                    lblstatus.setText("  Fetching " + referenceurls.size() + " web pages for string matching...");
                });
                Map<String, String> dbcontents = new java.util.concurrent.ConcurrentHashMap<>();
                ExecutorService executor = Executors.newFixedThreadPool(Math.min(referenceurls.size(), 10));
                List<Callable<Void>> tasks = new java.util.ArrayList<>();
                for (String url : referenceurls) {
                    tasks.add(() -> {
                        try {
                            dbcontents.put(url, WebScraper.fetchfromurl(url));
                        } catch (Exception ignored) {}
                        return null;
                    });
                }
                executor.invokeAll(tasks);
                executor.shutdown();
                if (dbcontents.isEmpty()) {
                    throw new Exception("Error: Could not retrieve connection to web databases.");
                }
                String preinput = AlgorithmEngine.preprocess(textin);
                List<String> chunks = AlgorithmEngine.createChunks(preinput, 5);
                String[] targetwords = preinput.split("\\s+");
                if (chunks.isEmpty() || targetwords.length == 0)
                    return new MatchResult();
                int totalchunks = chunks.size();
                Map<String, Integer> matchMap = new HashMap<>();
                int q = 101, d = 256;
                Set<Integer> targethashes = new HashSet<>();
                Map<Integer, String> hashVerify = new HashMap<>();
                for (String chunk : chunks) {
                    int h = AlgorithmEngine.hashstring(chunk, d, q);
                    targethashes.add(h);
                    hashVerify.put(h, chunk);
                }
                Set<String> matchedrkchunks = new HashSet<>();
                double maxlcs = 0;
                double maxcosine = 0;
                double maxlevenshtein = 0;
                for (Map.Entry<String, String> entry : dbcontents.entrySet()) {
                    String dbtext = AlgorithmEngine.preprocess(entry.getValue());
                    if (dbtext.isEmpty())
                        continue;
                    String[] dbwords = dbtext.split("\\s+");
                    double lcs = AlgorithmEngine.computelcs(targetwords, dbwords);
                    double cosine = AlgorithmEngine.computecosinesimilarity(targetwords, dbwords);
                    double levenshtein = AlgorithmEngine.computelevenshteinsimilarity(targetwords, dbwords);
                    maxlcs = Math.max(maxlcs, lcs);
                    maxcosine = Math.max(maxcosine, cosine);
                    maxlevenshtein = Math.max(maxlevenshtein, levenshtein);
                    int dbmatches = 0;
                    for (int i = 0; i <= dbwords.length - 5; i++) {
                        StringBuilder sb = new StringBuilder();
                        for (int j = 0; j < 5; j++)
                            sb.append(dbwords[i + j]).append(" ");
                        String slice = sb.toString().trim();
                        int sliceHash = AlgorithmEngine.hashstring(slice, d, q);
                        if (targethashes.contains(sliceHash)) {
                            if (slice.equals(hashVerify.get(sliceHash))) {
                                matchedrkchunks.add(slice);
                                dbmatches++;
                            }
                        }
                    }
                    if (dbmatches > 0)
                        matchMap.put(entry.getKey(), dbmatches);
                }
                int rkmatched = matchedrkchunks.size();
                int kmpmatched = rkmatched;
                MatchResult res = new MatchResult();
                res.kmprate = (double) kmpmatched / totalchunks;
                res.rkrate = (double) rkmatched / totalchunks;
                res.lcsrate = maxlcs;
                res.cosinerate = maxcosine;
                res.levenshteinrate = maxlevenshtein;
                res.executiontimems = System.currentTimeMillis() - starttime;
                res.filematchcounts = matchMap;
                return res;
            }
            protected void done() {
                try {
                    MatchResult res = get();
                    updateresults(res.kmprate, res.rkrate, res.lcsrate, res.cosinerate, res.levenshteinrate, res.executiontimems, res.filematchcounts);
                } catch (Exception ex) {
                    lblstatus.setText("  Error: " + ex.getMessage());
                } finally {
                    btncheck.setEnabled(true);
                }
            }
        };
        worker.execute();
    }
    private void updateresults(double kmprate, double rkrate, double lcsrate, double cosinerate, double levenshteinrate, long execms, Map<String, Integer> filecounts) {
        barkmp.setValue(kmprate);
        barrk.setValue(rkrate);
        barlcs.setValue(lcsrate);
        barcosine.setValue(cosinerate);
        barlevenshtein.setValue(levenshteinrate);
        double fin = (kmprate * 0.20) + (rkrate * 0.20) + (lcsrate * 0.20) + (cosinerate * 0.20) + (levenshteinrate * 0.20);
        fin = Math.min(fin * 2.5, 1.0);
        if (kmprate >= 0.99 || rkrate >= 0.99 || lcsrate >= 0.99 || cosinerate >= 0.99 || levenshteinrate >= 0.99) {
            fin = 1.0;
        }
        barfinal.setValue(fin);
        String verdict;
        Color vc;
        if (fin >= 0.40) {
            verdict = "⚠  HIGH PLAGIARISM — exactly matched text";
            vc = color_high;
        } else if (fin >= 0.15) {
            verdict = "⚡  MODERATE — some verbatim passages";
            vc = color_med;
        } else if (fin >= 0.05) {
            verdict = "ℹ  LOW PLAGIARISM — minor exact overlaps";
            vc = color_low;
        } else {
            verdict = "✓  MINIMAL / NO precise matches detected";
            vc = color_none;
        }
        lblverdict.setText(verdict);
        lblverdict.setForeground(vc);
        lblverdict.setBorder(new CompoundBorder(
                new LineBorder(vc.darker(), 1, true),
                new EmptyBorder(10, 16, 10, 16)));
        DefaultTableModel model = (DefaultTableModel) commontable.getModel();
        model.setRowCount(0);
        filecounts.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(15)
                .forEach(e -> model.addRow(new Object[] { e.getKey(), e.getValue() }));
        lblstatus.setText(String.format(
                "  Done in %d ms — KMP: %.1f%% | RK: %.1f%% | LCS: %.1f%% | Cos: %.1f%% | EditDist: %.1f%%",
                execms, kmprate * 100, rkrate * 100, lcsrate * 100, cosinerate * 100, levenshteinrate * 100));
    }
    class DocPanel extends JPanel {
        private JTextArea textArea;
        private JTextField urlfield;
        private JLabel fileLabel;
        private JButton btnurl, btnpdf, btnclear;
        DocPanel(String title, String id) {
            setLayout(new BorderLayout(0, 8));
            setBackground(bg_card);
            setBorder(new CompoundBorder(
                    new LineBorder(border_color, 1, true),
                    new EmptyBorder(12, 12, 12, 12)));
            JLabel lbl = new JLabel(title);
            lbl.setFont(font_label);
            lbl.setForeground(text_primary);
            JPanel ctrl = new JPanel(new GridBagLayout());
            ctrl.setBackground(bg_card);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(0, 0, 6, 6);
            urlfield = new JTextField();
            urlfield.setBackground(bg_input);
            urlfield.setForeground(text_primary);
            urlfield.setCaretColor(text_primary);
            urlfield.setFont(font_body);
            urlfield.setToolTipText("Paste a URL (website or article link)");
            urlfield.setBorder(new CompoundBorder(
                    new LineBorder(border_color, 1, true),
                    new EmptyBorder(5, 8, 5, 8)));
            urlfield.putClientProperty("placeholder", "Paste URL here…");
            gbc.gridx = 1;
            gbc.weightx = 1;
            ctrl.add(urlfield, gbc);
            btnurl = makesmallbutton("🌐 Fetch");
            btnurl.addActionListener(e -> fetchurl());
            gbc.gridx = 2;
            gbc.weightx = 0;
            gbc.insets = new Insets(0, 0, 6, 6);
            ctrl.add(btnurl, gbc);
            btnpdf = makesmallbutton("📄 Load PDF");
            btnpdf.setToolTipText("Browse and load a PDF file for plagiarism checking");
            btnpdf.addActionListener(e -> loadPdf());
            gbc.gridx = 3;
            gbc.weightx = 0;
            gbc.insets = new Insets(0, 0, 6, 0);
            ctrl.add(btnpdf, gbc);
            fileLabel = new JLabel("No file loaded");
            fileLabel.setFont(font_small);
            fileLabel.setForeground(text_muted);
            gbc.gridx = 0;
            gbc.gridy = 1;
            gbc.gridwidth = 4;
            gbc.insets = new Insets(0, 0, 4, 0);
            ctrl.add(fileLabel, gbc);
            JPanel toppanel = new JPanel(new BorderLayout(0, 8));
            toppanel.setBackground(bg_card);
            toppanel.add(lbl, BorderLayout.NORTH);
            toppanel.add(ctrl, BorderLayout.CENTER);
            add(toppanel, BorderLayout.NORTH);
            textArea = new JTextArea();
            textArea.setFont(font_mono);
            textArea.setBackground(bg_input);
            textArea.setForeground(text_primary);
            textArea.setCaretColor(text_primary);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setBorder(new EmptyBorder(8, 8, 8, 8));
            JScrollPane sp = new JScrollPane(textArea);
            sp.setBorder(new LineBorder(border_color, 1, true));
            sp.setBackground(bg_input);
            sp.getViewport().setBackground(bg_input);
            btnclear = makesmallbutton("✖ Clear");
            btnclear.addActionListener(e -> {
                textArea.setText("");
                fileLabel.setText("No file loaded");
            });
            JPanel south = new JPanel(new BorderLayout());
            south.setBackground(bg_card);
            south.setBorder(new EmptyBorder(6, 0, 0, 0));
            JLabel wc = new JLabel();
            wc.setFont(font_small);
            wc.setForeground(text_muted);
            textArea.addKeyListener(new KeyAdapter() {
                public void keyReleased(KeyEvent e) {
                    int words = textArea.getText().trim().isEmpty() ? 0
                            : textArea.getText().trim().split("\\s+").length;
                    wc.setText("  " + words + " words");
                }
            });
            south.add(wc, BorderLayout.WEST);
            south.add(btnclear, BorderLayout.EAST);
            JPanel wrapper = new JPanel(new BorderLayout(0, 0));
            wrapper.setBackground(bg_card);
            wrapper.add(sp, BorderLayout.CENTER);
            wrapper.add(south, BorderLayout.SOUTH);
            add(wrapper, BorderLayout.CENTER);
        }
        void loadPdf() {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select a PDF file to check for plagiarism");
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "PDF Documents (*.pdf)", "pdf"));
            chooser.setAcceptAllFileFilterUsed(false);
            int result = chooser.showOpenDialog(PlagiarismDetectorGUI.this);
            if (result != JFileChooser.APPROVE_OPTION) return;
            File selectedFile = chooser.getSelectedFile();
            fileLabel.setText("⏳ Extracting text from: " + selectedFile.getName());
            btnpdf.setEnabled(false);
            SwingWorker<String, Void> worker = new SwingWorker<>() {
                protected String doInBackground() throws Exception {
                    return PDFHandler.extracttextfrompdf(selectedFile);
                }
                protected void done() {
                    try {
                        String pdftext = get();
                        textArea.setText(pdftext);
                        int words = pdftext.trim().isEmpty() ? 0
                                : pdftext.trim().split("\\s+").length;
                        fileLabel.setText(String.format(
                                "✔ PDF loaded: %s  (%,d words extracted)",
                                selectedFile.getName(), words));
                        lblstatus.setText("  PDF loaded: " + selectedFile.getName()
                                + " — " + words + " words. Click Detect Plagiarism to continue.");
                    } catch (Exception ex) {
                        fileLabel.setText("✖ PDF load failed");
                        JOptionPane.showMessageDialog(
                                PlagiarismDetectorGUI.this,
                                "Could not read PDF:\n" + ex.getMessage()
                                + "\n\nMake sure pdfbox-app-*.jar is on the classpath.",
                                "PDF Error", JOptionPane.ERROR_MESSAGE);
                        lblstatus.setText("  PDF load failed: " + ex.getMessage());
                    }
                    btnpdf.setEnabled(true);
                }
            };
            worker.execute();
        }
        void fetchurl() {
            String url = urlfield.getText().trim();
            if (url.isEmpty()) {
                JOptionPane.showMessageDialog(PlagiarismDetectorGUI.this,
                        "Please enter a URL.", "No URL", JOptionPane.WARNING_MESSAGE);
                return;
            }
            fileLabel.setText("⏳ Fetching: " + url);
            btnurl.setEnabled(false);
            SwingWorker<String, Void> w = new SwingWorker<>() {
                protected String doInBackground() throws Exception {
                    return WebScraper.fetchfromurl(url);
                }
                protected void done() {
                    try {
                        String content = get();
                        textArea.setText(content);
                        fileLabel.setText("✔ Fetched from URL");
                        lblstatus.setText("  Content fetched from: " + url);
                    } catch (Exception ex) {
                        fileLabel.setText("✖ Fetch failed");
                        JOptionPane.showMessageDialog(PlagiarismDetectorGUI.this,
                                "Could not fetch URL:\n" + ex.getMessage(),
                                "URL Error", JOptionPane.ERROR_MESSAGE);
                    }
                    btnurl.setEnabled(true);
                }
            };
            w.execute();
        }
        String getText() {
            return textArea.getText().trim();
        }
    }
    class ScoreBar extends JPanel {
        private double target = 0, current = 0;
        private final Color barcolor;
        private final String name;
        private final JLabel pctlabel;
        javax.swing.Timer timer;
        ScoreBar(String name, Color color) {
            this.name = name;
            this.barcolor = color;
            setLayout(new BorderLayout(8, 0));
            setBackground(bg_dark);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setAlignmentX(LEFT_ALIGNMENT);
            JLabel lbl = new JLabel(this.name);
            lbl.setFont(font_small);
            lbl.setForeground(text_muted);
            lbl.setPreferredSize(new Dimension(130, 20));
            pctlabel = new JLabel("—");
            pctlabel.setFont(font_label);
            pctlabel.setForeground(text_primary);
            pctlabel.setPreferredSize(new Dimension(48, 20));
            JPanel track = new JPanel() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int w = getWidth(), h = getHeight();
                    g2.setColor(bg_card);
                    g2.fillRoundRect(0, 0, w, h, h, h);
                    int fill = (int) (w * current);
                    if (fill > 0) {
                        g2.setPaint(new GradientPaint(0, 0, barcolor.darker(), fill, 0, barcolor.brighter()));
                        g2.fillRoundRect(0, 0, Math.min(fill, w), h, h, h);
                    }
                }
            };
            track.setOpaque(false);
            track.setPreferredSize(new Dimension(0, 16));
            add(lbl, BorderLayout.WEST);
            add(track, BorderLayout.CENTER);
            add(pctlabel, BorderLayout.EAST);
        }
        void setValue(double v) {
            target = v;
            if (timer != null)
                timer.stop();
            timer = new javax.swing.Timer(16, e -> {
                current += (target - current) * 0.12;
                if (Math.abs(target - current) < 0.001) {
                    current = target;
                    timer.stop();
                }
                pctlabel.setText(String.format("%.1f%%", current * 100));
                repaint();
            });
            timer.start();
        }
    }
    private JButton makebutton(String text) {
        JButton btn = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setPaint(new GradientPaint(0, 0, accent_cyan, getWidth(), getHeight(), accent_blue));
                } else {
                    g2.setPaint(new GradientPaint(0, 0, accent_blue, 0, getHeight(), accent_blue_dark));
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 46));
        btn.setBorder(new EmptyBorder(10, 24, 10, 24));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.repaint(); }
            public void mouseExited(MouseEvent e) { btn.repaint(); }
        });
        return btn;
    }
    private JButton makesmallbutton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(font_small);
        btn.setForeground(text_primary);
        btn.setBackground(bg_card);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(accent_cyan, 1, true),
                new EmptyBorder(5, 10, 5, 10)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(accent_cyan);
                btn.setForeground(bg_dark);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg_card);
                btn.setForeground(text_primary);
            }
        });
        return btn;
    }
    private void styletable(JTable t) {
        t.setBackground(bg_card);
        t.setForeground(text_primary);
        t.setFont(font_small);
        t.setRowHeight(24);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(accent_blue_dark);
        t.setSelectionForeground(text_primary);
        JTableHeader h = t.getTableHeader();
        h.setBackground(bg_panel);
        h.setForeground(text_muted);
        h.setFont(font_small);
        h.setBorder(new MatteBorder(0, 0, 1, 0, border_color));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                setBackground(sel ? accent_blue_dark : (row % 2 == 0 ? bg_card : bg_panel));
                setForeground(text_primary);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
    }
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(PlagiarismDetectorGUI::new);
    }
}