import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * AI-Based Resume Screening System (Desktop Swing Version)
 * Created using the user's GUI reference design.
 */
public class ResumeScreeningApp extends JFrame {

    private JobDescription job;
    private final List<Candidate> candidates = new ArrayList<>();
    private final ScreeningEngine engine = new ScreeningEngine();

    public ResumeScreeningApp() {
        setTitle("AI-Based Resume Screening System");
        setSize(550, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel
        JLabel title = new JLabel("AI Resume Screening Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setOpaque(true);
        title.setBackground(new Color(40, 60, 100));
        title.setForeground(Color.WHITE);
        title.setPreferredSize(new Dimension(550, 60));
        add(title, BorderLayout.NORTH);

        // Buttons Panel (3x2 Grid)
        JPanel btnPanel = new JPanel(new GridLayout(3, 2, 15, 15));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        btnPanel.setBackground(Color.WHITE);

        JButton jobBtn    = makeButton("1. Set Job Profile",   new Color(0, 120, 215));  // Teal Blue
        JButton uploadBtn = makeButton("2. Upload Resumes",     new Color(230, 120, 0));  // Warm Orange
        JButton screenBtn = makeButton("3. Screen Resumes",     new Color(0, 150, 0));    // Green
        JButton viewBtn   = makeButton("4. View Results",       new Color(106, 27, 154)); // Purple
        JButton demoBtn   = makeButton("5. Load Demo Data",     new Color(0, 137, 123));  // Dark Teal
        JButton exitBtn   = makeButton("6. Exit",               new Color(100, 100, 100)); // Gray

        btnPanel.add(jobBtn);
        btnPanel.add(uploadBtn);
        btnPanel.add(screenBtn);
        btnPanel.add(viewBtn);
        btnPanel.add(demoBtn);
        btnPanel.add(exitBtn);
        add(btnPanel, BorderLayout.CENTER);

        // Action Listeners
        jobBtn.addActionListener(e -> setJobProfile());
        uploadBtn.addActionListener(e -> uploadResumes());
        screenBtn.addActionListener(e -> screenResumes());
        viewBtn.addActionListener(e -> viewResults());
        demoBtn.addActionListener(e -> loadDemoData());
        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    private JButton makeButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private void setJobProfile() {
        String title = JOptionPane.showInputDialog(this, "Enter Job Title:", 
            job != null ? job.getTitle() : "Software Developer");
        if (title == null || title.isBlank()) return;

        JTextArea textArea = new JTextArea(8, 30);
        textArea.setText(job != null ? job.getText() : "Looking for a developer skilled in Java, Spring Boot, SQL, Git, and C++.");
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(textArea);
        
        int option = JOptionPane.showConfirmDialog(this, scrollPane, "Enter Job Description / Required Skills:", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String text = textArea.getText();
            job = new JobDescription(title, text);
            JOptionPane.showMessageDialog(this, "Job Profile Updated Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void uploadResumes() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setMultiSelectionEnabled(true);
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Resumes (*.txt, *.docx)", "txt", "docx"));
        
        int option = fileChooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File[] files = fileChooser.getSelectedFiles();
            int successCount = 0;
            for (File file : files) {
                try {
                    String name = file.getName();
                    String content;
                    if (name.toLowerCase().endsWith(".docx")) {
                        content = extractTextFromDocx(file);
                    } else {
                        content = readTextFile(file);
                    }
                    candidates.add(new Candidate(name, content));
                    successCount++;
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error reading " + file.getName() + ": " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            JOptionPane.showMessageDialog(this, successCount + " Resume(s) Uploaded Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void screenResumes() {
        if (job == null) {
            JOptionPane.showMessageDialog(this, "Please set the Job Profile first!", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (candidates.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No candidates uploaded yet!", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (Candidate candidate : candidates) {
            engine.evaluateCandidate(job, candidate);
        }

        // Sort descending by match score
        candidates.sort((c1, c2) -> Double.compare(c2.getMatchScore(), c1.getMatchScore()));

        JOptionPane.showMessageDialog(this, "Screening Completed! Ready to view results.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void viewResults() {
        if (candidates.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No candidates screened yet!", "Bookings", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] columnNames = {"Rank", "Candidate Name", "Match Score", "Recommendation", "Matched Skills"};
        Object[][] data = new Object[candidates.size()][5];

        for (int i = 0; i < candidates.size(); i++) {
            Candidate c = candidates.get(i);
            data[i][0] = i + 1;
            data[i][1] = c.getName();
            data[i][2] = String.format(Locale.US, "%.2f%%", c.getMatchScore());
            data[i][3] = getRecommendation(c.getMatchScore());
            data[i][4] = String.join(", ", c.getMatchedKeywords());
        }

        JTable table = new JTable(data, columnNames);
        table.setEnabled(false);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(650, 250));

        JOptionPane.showMessageDialog(this, scrollPane, "Screening Results (Job Profile: " + job.getTitle() + ")", JOptionPane.PLAIN_MESSAGE);
    }

    private void loadDemoData() {
        job = new JobDescription("Software Developer", "Seeking a developer skilled in Java, Spring Boot, SQL, Git, and C++.");
        candidates.clear();
        candidates.add(new Candidate("Alice_Resume.txt", "Alice Johnson. Skills: Java, SQL, Git, C++ Development. 5 years of experience building APIs."));
        candidates.add(new Candidate("Bob_Resume.txt", "Bob Smith. Technical Skills: JavaScript, HTML, CSS, React, and Git. Basic understanding of SQL."));
        candidates.add(new Candidate("Charlie_Resume.txt", "Charlie Brown. Experience: Python, R, Pandas, Machine Learning, Tableau. Data science intern."));
        JOptionPane.showMessageDialog(this, "Demo Job Profile and 3 Candidate Resumes loaded successfully!", "Demo Loaded", JOptionPane.INFORMATION_MESSAGE);
    }

    private String getRecommendation(double score) {
        if (score >= 50.0) return "SHORTLISTED";
        if (score >= 20.0) return "REVIEW MANUALLY";
        return "REJECTED";
    }

    private String readTextFile(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    private String extractTextFromDocx(File file) {
        StringBuilder text = new StringBuilder();
        try (ZipInputStream zip = new ZipInputStream(new FileInputStream(file))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if ("word/document.xml".equals(entry.getName())) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zip.read(buffer)) > 0) {
                        bos.write(buffer, 0, len);
                    }
                    String xmlContent = bos.toString("UTF-8");
                    
                    int index = 0;
                    while (true) {
                        int startTag = xmlContent.indexOf("<w:t", index);
                        if (startTag == -1) break;
                        int closeTag = xmlContent.indexOf(">", startTag);
                        if (closeTag == -1) break;
                        int endTag = xmlContent.indexOf("</w:t>", closeTag);
                        if (endTag == -1) break;
                        
                        String textVal = xmlContent.substring(closeTag + 1, endTag);
                        textVal = textVal.replace("&amp;", "&")
                                         .replace("&lt;", "<")
                                         .replace("&gt;", ">")
                                         .replace("&quot;", "\"")
                                         .replace("&apos;", "'");
                                         
                        text.append(textVal).append(" ");
                        index = endTag + 6;
                    }
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading docx: " + e.getMessage());
        }
        return text.toString().trim();
    }

    public static void main(String[] args) {
        new ResumeScreeningApp();
    }

    // --- Supporting Model Classes ---

    static class Candidate {
        private final String name;
        private final String resumeText;
        private double matchScore;
        private Set<String> matchedKeywords;

        public Candidate(String name, String resumeText) {
            this.name = name;
            this.resumeText = resumeText;
            this.matchedKeywords = new HashSet<>();
        }

        public String getName() { return name; }
        public String getResumeText() { return resumeText; }
        public double getMatchScore() { return matchScore; }
        public void setMatchScore(double matchScore) { this.matchScore = matchScore; }
        public Set<String> getMatchedKeywords() { return matchedKeywords; }
        public void setMatchedKeywords(Set<String> matchedKeywords) { this.matchedKeywords = matchedKeywords; }
    }

    static class JobDescription {
        private final String title;
        private final String text;

        public JobDescription(String title, String text) {
            this.title = title;
            this.text = text;
        }

        public String getTitle() { return title; }
        public String getText() { return text; }
    }

    static class ScreeningEngine {
        private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "the", "and", "a", "an", "to", "of", "in", "i", "is", "that", "it", "on", "you", 
            "this", "for", "but", "with", "are", "have", "be", "at", "or", "as", "was", "so", 
            "if", "out", "not", "we", "looking", "like", "must", "good", "plus", "years", "some",
            "our", "candidate", "who", "can", "will", "would", "should", "could", "experience",
            "skills", "strong", "platforms", "about", "using", "work", "role", "team"
        ));

        public void evaluateCandidate(JobDescription job, Candidate candidate) {
            Set<String> jobKeywords = extractKeywords(job.getText());
            Set<String> resumeKeywords = extractKeywords(candidate.getResumeText());

            Set<String> matched = new HashSet<>();
            for (String word : jobKeywords) {
                if (resumeKeywords.contains(word)) {
                    matched.add(word);
                }
            }

            double score = 0.0;
            if (!jobKeywords.isEmpty()) {
                score = ((double) matched.size() / jobKeywords.size()) * 100.0;
            }

            candidate.setMatchScore(score);
            candidate.setMatchedKeywords(matched);
        }

        public Set<String> extractKeywords(String text) {
            Set<String> keywords = new HashSet<>();
            if (text == null || text.trim().isEmpty()) {
                return keywords;
            }

            String normalizedText = text.toLowerCase()
                .replaceAll("(?i)\\.net\\b", "dotnet")
                .replaceAll("(?i)c#\\b", "csharp")
                .replaceAll("(?i)c\\+\\+", "cpp");

            String cleanText = normalizedText.replaceAll("[^a-z0-9\\s]", " ");
            String[] words = cleanText.split("\\s+");

            for (String word : words) {
                if (!word.isEmpty() && !STOP_WORDS.contains(word)) {
                    keywords.add(word);
                }
            }
            return keywords;
        }
    }
}
