package main;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class UIManager extends JPanel {

    private SoundManager soundManager;
    private GameWindow gameWindow;

    // Images
    private Image menuImage;
    private Image levelImage;
    public Image defaultBackground;

    // State
    public Image currentBackground;
    private Image activeForeground;

    // Pibble sprites
    private Image[] pibble = {
        ImageManager.load("/res/Adobe Express - file (2) (1).png"),
        ImageManager.load("/res/Adobe Express - file (2) (1).png")
    };
    
    // DONT DELETE
    public Image cursorObject;

    // Objects
    public ArrayList<DraggableObj> draggableObjects = new ArrayList<>();
    public DraggableObj currentDragTarget = null;

    // Dirt
    public ArrayList<DustPatch> dustPatches = new ArrayList<>();
    private int initialDustCount = 0;


    // Mouse State
    public int mouseX = 0;
    public int mouseY = 0;
    public boolean isMousePressed = false;

    // Timer/Animation
    private Timer gameLoop;
    private long levelStartTime;
    private String timeString = "0s";

    private int jumpOffset = 0;
    private int jumpDirection = 0;
    private boolean isFlipped = false;

    // Reliable flag for whether we are in a playable level
    public boolean isInLevel = false;

    public UIManager(SoundManager s) {
        this.soundManager = s;

        // Load images (cached & fast)
        menuImage = ImageManager.load("/res/zibble menu2.jpg");
        levelImage = ImageManager.load("/res/pibblemenu2.jpg");
        defaultBackground = ImageManager.load("/res/Untitled2.png");
        // cursorObject = ImageManager.loadScaled("/res/cursorObject.png", 50, 50);

        gameWindow = new GameWindow(this);

        MouseInputHandler inputHandler = new MouseInputHandler(this);
        addMouseListener(inputHandler);
        addMouseMotionListener(inputHandler);

        gameLoop = new Timer(16, e -> updateGame());

        OpenMainMenu();
    }

    private void updateGame() {
        if (!isInLevel) {
            // no per-level logic
        } else {
            long elapsed = (System.currentTimeMillis() - levelStartTime) / 1000;
            timeString = "Time: " + elapsed + "s";

            if (dustPatches.isEmpty()) {
                if (jumpDirection == 0) jumpDirection = 1;

                int jumpSpeed = 5;
                int maxJumpHeight = 150;

                jumpOffset += (jumpSpeed * jumpDirection);

                if (jumpOffset >= maxJumpHeight) {
                    jumpOffset = maxJumpHeight;
                    jumpDirection = -1;
                    isFlipped = true;
                } else if (jumpOffset <= 0) {
                    jumpOffset = 0;
                    jumpDirection = 1;
                    isFlipped = false;
                }
            }
        }
        refreshScreen();
    }

    void OpenMainMenu() {
        gameLoop.stop();
        removeAll();
        isInLevel = false;
        currentBackground = menuImage;
        activeForeground = null;

        draggableObjects.clear();
        dustPatches.clear();

        setLayout(null);

        JButton play = new MenuButton("PLAY", 250, 200, 300, 60);
        play.addActionListener(e -> LevelMenu());
        add(play);

        JButton exit = new MenuButton("EXIT", 250, 300, 300, 60);
        exit.addActionListener(e -> System.exit(0));
        add(exit);

        JButton mute = new MenuButton(soundManager.muted() ? "UNMUTE" : "MUTE", 250, 500, 300, 60);
        mute.addActionListener(e -> {
            soundManager.toggleMute();
            mute.setText(soundManager.muted() ? "UNMUTE" : "MUTE");
        });
        add(mute);

        refreshScreen();
    }

    public void LevelMenu() {
        gameLoop.stop();
        removeAll();
        isInLevel = false;
        currentBackground = levelImage;
        activeForeground = null;

        draggableObjects.clear();
        dustPatches.clear();

        setLayout(null);

        JButton lvl1 = new MenuButton("1", 100, 100, 100, 100);
        lvl1.addActionListener(e -> Level(0));
        add(lvl1);

        JButton back = new MenuButton("BACK", 250, 500, 300, 60);
        back.addActionListener(e -> OpenMainMenu());
        add(back);

        refreshScreen();
    }

    public void Level(int lvl) {
        removeAll();
        isInLevel = true;
        currentBackground = defaultBackground;
        activeForeground = pibble[lvl % pibble.length];

        // Reset animation
        jumpOffset = 0;
        jumpDirection = 0;
        isFlipped = false;

        levelStartTime = System.currentTimeMillis();
        gameLoop.start();

        // Create tools with placeholder x (we'll position them after layout)
        draggableObjects.clear();
        draggableObjects.add(new DraggableObj("/res/scissors.png", 0, 100, 100));
        draggableObjects.add(new DraggableObj("/res/soap.png", 0, 250, 100));
        draggableObjects.add(new DraggableObj("/res/sponge.png", 0, 400, 100));
        draggableObjects.add(new DraggableObj("/res/bucket.png", 0, 550, 100));

        // position tools on right AFTER the panel has valid size
        SwingUtilities.invokeLater(() -> {
            int rightX = Math.max(20, getWidth() - 150); // 150 slot from right
            for (DraggableObj obj : draggableObjects) {
                obj.x = rightX;
                obj.originalX = rightX;
            }
            // Spawn dust after sizing is available
            spawnDust(100);
            refreshScreen();
        });

        setLayout(null);

        JButton back = new MenuButton("EXIT LEVEL", 50, 50, 200, 50);
        back.addActionListener(e -> {
            gameLoop.stop();
            LevelMenu();
        });
        add(back);

        refreshScreen();
    }

    private void spawnDust(int count) {
        dustPatches.clear();
        initialDustCount = count;

        String dustPath = "/res/—Pngtree—dust patch png_8503540.png";

        // Ensure panel has size; fallback to center if not
        int pibbleWidth = 600;
        int pibbleHeight = 600;
        int pibbleX = (getWidth() > 0) ? (getWidth() - pibbleWidth) / 2 - 50 : 100;
        int pibbleY = (getHeight() > 0) ? (getHeight() - pibbleHeight) / 2 : 100;

        for (int i = 0; i < count; i++) {
            int size = (int) (Math.random() * 60) + 30;
            int x = pibbleX + (int) (Math.random() * Math.max(1, (pibbleWidth - size)));
            int y = pibbleY + (int) (Math.random() * Math.max(1, (pibbleHeight - size)));
            dustPatches.add(new DustPatch(dustPath, x, y, size, size));
        }
    }

    private void refreshScreen() {
        revalidate();
        repaint();
    }

    /* @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Draw background scaled
        if (currentBackground != null) {
            g2.drawImage(currentBackground, 0, 0, getWidth(), getHeight(), null);
        }

        if (isInLevel) {
            // Pibble draw + animation
            if (activeForeground != null) {
                int w = 600, h = 600;
                int px = (getWidth() - w) / 2 - 50;
                int py = (getHeight() - h) / 2 - jumpOffset;
                if (isFlipped) g2.drawImage(activeForeground, px, py + h, w, -h, null);
                else g2.drawImage(activeForeground, px, py, w, h, null);
            }

            // Draw tools and dust
            draggableObjects.forEach(obj -> obj.draw(g2));
            dustPatches.forEach(dust -> dust.draw(g2));

            // HUD
            g2.setFont(new Font("SansSerif", Font.BOLD, 30));
            g2.setColor(Color.BLACK);
            g2.drawString(timeString, getWidth() - 200, 50);

            int percent = initialDustCount > 0 ? (int) ((double) dustPatches.size() / initialDustCount * 100) : 0;
            g2.drawString("Dirt: " + percent + "%", 30, 50);

            // custom cursor (simple)
            if (cursorObject != null) {
                int s = 50;
                g2.drawImage(cursorObject, mouseX - s / 2, mouseY - s / 2, s, s, null);
            }
        }
    } */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g; 
        
        // 1. Draw Background
        if (currentBackground != null) {
            g2d.drawImage(currentBackground, 0, 0, getWidth(), getHeight(), null);
        }
        
        // LEVEL RENDER
        if (currentBackground == defaultBackground) {
            
            // 2. Draw Pibble (With Animation Support)
            if (activeForeground != null) {
                int pibbleWidth = 600;
                int pibbleHeight = 600;
                // Base Y position
                int baseX = (getWidth() - pibbleWidth) / 2 - 50; 
                int baseY = (getHeight() - pibbleHeight) / 2;
                
                // Apply Animation Offset (moves up -> y decreases)
                int animY = baseY - jumpOffset; 
                
                if (isFlipped) {
                    // Draw Vertically Flipped (Upside Down)
                    // We draw from the bottom-up by using negative height
                    g2d.drawImage(activeForeground, baseX, animY + pibbleHeight, pibbleWidth, -pibbleHeight, null);
                } else {
                    // Normal Draw
                    g2d.drawImage(activeForeground, baseX, animY, pibbleWidth, pibbleHeight, null);
                }
            }
            
            // 3. Draw Objects & Dust
            for (DraggableObj obj : draggableObjects) { 
                obj.draw(g2d); 
            }
            for (DustPatch dust : dustPatches) {
                dust.draw(g2d);
            }
            
            // 4. Draw HUD (Heads Up Display)
            g2d.setColor(Color.BLACK); // Text Color
            g2d.setFont(new Font("SansSerif", Font.BOLD, 30));
            
            // Draw Timer (Top Right)
            g2d.drawString(timeString, getWidth() - 200, 50);
            
            // Draw Dirt Percentage (Top Left)
            int percent = 0;
            if (initialDustCount > 0) {
                percent = (int)((double)dustPatches.size() / initialDustCount * 100);
            }
            g2d.drawString("Dirt: " + percent + "%", 30, 50);
            
            // 5. Cursor
            if (cursorObject != null) {
                int cursorSize = 50; 
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f)); 
                g2d.drawImage(cursorObject, mouseX - cursorSize/2, mouseY - cursorSize/2, cursorSize, cursorSize, null);
            }
        }
    }
}


