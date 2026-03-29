package src;
import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.util.Scanner;

public class LSJR2 extends JFrame {
    static ArrayList<SetScene> Scene = new ArrayList<>(); 
    static int curr_sc = 0;

    private JLayeredPane layeredPane = new JLayeredPane();
    private JLabel bgLabel = new JLabel();
    private JLabel charLabel = new JLabel();
    private JLabel dialogueLabel = new JLabel();
    private JLabel nameLabel = new JLabel();

    private JButton backBtn = new JButton("BACK");
    private JButton saveBtn = new JButton("SAVE");
    private JButton nextBtn = new JButton("NEXT");
    private JButton exitBtn = new JButton("EXIT");

    public LSJR2() {
        setTitle("Project Aser: Visual Novel Engine");
        setSize(1280, 760); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        layeredPane.setBounds(0, 0, 1280, 760);
        add(layeredPane);

        // 1. BACKGROUND
        bgLabel.setBounds(0, 0, 1280, 720);
        bgLabel.setOpaque(true);
        bgLabel.setBackground(Color.BLACK);
        layeredPane.add(bgLabel, JLayeredPane.DEFAULT_LAYER);

        // 2. CHARACTER SPRITE
        charLabel.setBounds(440, 50, 400, 600);
        charLabel.setHorizontalAlignment(SwingConstants.CENTER);
        layeredPane.add(charLabel, JLayeredPane.PALETTE_LAYER);

        // 3. NAME TAG
        nameLabel.setBounds(50, 470, 300, 35);
        nameLabel.setOpaque(false); 
        nameLabel.setForeground(Color.CYAN);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        nameLabel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        layeredPane.add(nameLabel, JLayeredPane.MODAL_LAYER);

        // 4. DIALOGUE BOX
        dialogueLabel.setBounds(50, 510, 1160, 140);
        dialogueLabel.setOpaque(true);
        dialogueLabel.setBackground(new Color(20, 20, 20)); 
        dialogueLabel.setForeground(Color.WHITE);
        dialogueLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        dialogueLabel.setVerticalAlignment(SwingConstants.TOP);
        dialogueLabel.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100), 2));
        layeredPane.add(dialogueLabel, JLayeredPane.MODAL_LAYER);

        // 5. BUTTONS
        int btnY = 665; 
        setupButton(backBtn, 850, btnY, 100, 40);
        backBtn.addActionListener(e -> goBack());

        setupButton(saveBtn, 970, btnY, 100, 40);
        saveBtn.addActionListener(e -> {
            SavedProgress(curr_sc - 1);
            JOptionPane.showMessageDialog(this, "Progress Saved!");
        });

        setupButton(nextBtn, 1090, btnY, 120, 40);
        nextBtn.setBackground(new Color(0, 100, 50)); 
        nextBtn.addActionListener(e -> renderNext());

        setupButton(exitBtn, 1110, 20, 100, 40);
        exitBtn.setBackground(new Color(150, 0, 0)); 
        exitBtn.addActionListener(e -> System.exit(0));

        // --- NEW: KEYBOARD BINDINGS (ENTER KEY) ---
        setupKeyBindings();

        renderNext(); 
        setLocationRelativeTo(null); 
        setVisible(true);
    }

    private void setupButton(JButton b, int x, int y, int w, int h) {
        b.setBounds(x, y, w, h);
        b.setFocusable(false);
        b.setBackground(new Color(40, 40, 40));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        layeredPane.add(b, JLayeredPane.MODAL_LAYER);
    }

    private void setupKeyBindings() {
        layeredPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                   .put(KeyStroke.getKeyStroke("ENTER"), "nextAction");
    
        layeredPane.getActionMap().put("nextAction", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                renderNext();
            }
        });
    }

    private void goBack() {
        if (curr_sc > 1) {
            curr_sc -= 2;
            renderNext();
        }
    }

    public void renderNext() {
        if (curr_sc < Scene.size() && curr_sc >= 0) {
            SetScene s = Scene.get(curr_sc);
            Rectangle oldNameArea = nameLabel.getBounds();
            
            nameLabel.setText(s.speaker.toUpperCase());
            dialogueLabel.setText("<html><div style='padding:15px;'>" + s.dialogue + "</div></html>");

            if (s.background != null && !s.background.isEmpty()) {
                bgLabel.setIcon(new ImageIcon(s.background));
            }
            if (s.character != null && !s.character.isEmpty()) {
                charLabel.setIcon(new ImageIcon(s.character));
            } else { charLabel.setIcon(null); }

            curr_sc++;
            layeredPane.repaint(oldNameArea); 
        }
        layeredPane.revalidate();
        layeredPane.repaint();
    }

    public static void main(String args[]) {
        CreateConfiguration();
        File Script = new File("res/script.txt");
        File cc = new File("res/sc_cn.txt");

        if (!Script.exists()) {
            JOptionPane.showMessageDialog(null, "script.txt not found!");
            return;
        }

        LoadScenes(Scene);
        if (!Scene.isEmpty()) {
            try (Scanner s3 = new Scanner(cc)) {
                if (s3.hasNextLine()) {
                    String[] p = s3.nextLine().split(": ");
                    curr_sc = Integer.parseInt(p[1]);
                }
            } catch (Exception e) {}
            SwingUtilities.invokeLater(() -> new LSJR2());
        }
    }

    public static void CreateConfiguration() {
        File conf = new File("res/configuration.txt");
        if (!conf.exists()) {
            String name = JOptionPane.showInputDialog(null, "Character Name:", "Config", JOptionPane.QUESTION_MESSAGE);
            if (name == null || name.trim().isEmpty()) name = "Aser serk";
            String[] s = name.split(" ");
            try (FileWriter f = new FileWriter(conf)) {
                f.write("firstname: " + s[0] + "\nlastname: " + (s.length > 1 ? s[1] : "serk") + "\n");
            } catch (IOException e) {}
        }
    }

    public static void LoadScenes(ArrayList<SetScene> sc) {    
        String character = "", bg = "", fx = "", line = "", sp = "", fn = "Aser";
        try (Scanner c = new Scanner(new File("res/configuration.txt"))) {
            while (c.hasNextLine()) {
                String[] d = c.nextLine().split(": ");
                if(d[0].equals("firstname")) fn = d[1];
            }
        } catch (Exception e) {}
        
        try (Scanner s = new Scanner(new File("res/script.txt"))) {
            while (s.hasNextLine()) {
                String l = s.nextLine();
                String[] d = l.trim().split(": ");
                if (d[0].contains("---")) {
                    sc.add(new SetScene(character, line, fx, bg, sp));
                    character = ""; fx = ""; bg = ""; line = ""; sp = "";
                } else if (d.length > 1) {
                    switch (d[0].toLowerCase()) {
                        case "character": character = d[1]; break;
                        case "background": bg = d[1]; break;
                        case "music": fx = d[1]; break;
                        case "speaker": sp = d[1].replace("{name}", fn); break;
                        case "dialogue": line = d[1].replace("{name}", fn); break;
                    }
                }
            }
        } catch (Exception e) {}
    }

    public static void SavedProgress(int __) {
        try (FileWriter f = new FileWriter("res/sc_cn.txt")) {
            f.write("current_scene: " + __);
        } catch (IOException e) {}
    }
}

class SetScene {
    String character, dialogue, music, background, speaker;
    public SetScene(String c, String d, String m, String b, String s) {
        this.character = c; this.dialogue = d; this.music = m; this.background = b; this.speaker = s;
    }
}