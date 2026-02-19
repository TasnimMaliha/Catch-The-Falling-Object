import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class CatchTheFallingObject extends JPanel implements ActionListener, KeyListener {

    static final int W = 800, H = 600;

    
    BufferedImage bg, basketImg, objImg;

    //basket
    Rectangle basket = new Rectangle(W/2 - 60, H - 90, 120, 30);

    // objects
    static class Drop {
        Rectangle r;
        int sp;
        Drop(int x, int y, int size, int sp) { r = new Rectangle(x, y, size, size); this.sp = sp; }
    }

    ArrayList<Drop> drops = new ArrayList<>();
    Random rand = new Random();
    Timer t = new Timer(16, this);

    boolean left, right;
    int score = 0, missed = 0;
    int spawn = 0;
    boolean over = false;

    public CatchTheFallingObject() {
        setPreferredSize(new Dimension(W, H));
        setFocusable(true);
        addKeyListener(this);

        
        bg = load("assets/background.png");
        basketImg = load("assets/basket.png");
        objImg = load("assets/object.png");

        t.start();
    }

    BufferedImage load(String path) {
        try { return ImageIO.read(new File(path)); }
        catch (Exception e) { return null; } 
    }

    void spawnDrop() {
        int size = 26 + rand.nextInt(18);
        int x = rand.nextInt(W - size);
        int sp = 3 + rand.nextInt(3) + score / 10;
        drops.add(new Drop(x, -size, size, sp));
    }

    @Override public void actionPerformed(ActionEvent e) {
        if (over) { repaint(); return; }

        // Move basket
        if (left) basket.x -= 8;
        if (right) basket.x += 8;
        if (basket.x < 0) basket.x = 0;
        if (basket.x + basket.width > W) basket.x = W - basket.width;

       
        if (spawn-- <= 0) {
            spawnDrop();
            spawn = Math.max(15, 45 - score / 5); 
        }

        
        Iterator<Drop> it = drops.iterator();
        while (it.hasNext()) {
            Drop d = it.next();
            d.r.y += d.sp;

            if (d.r.intersects(basket)) { score++; it.remove(); }
            else if (d.r.y > H) { missed++; it.remove(); }
        }

        if (missed >= 10) over = true;
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Background
        if (bg != null) g2.drawImage(bg, 0, 0, W, H, null);
        else {
            g2.setColor(new Color(140, 200, 255));
            g2.fillRect(0, 0, W, H);
        }

        // Drops
        for (Drop d : drops) {
            if (objImg != null) g2.drawImage(objImg, d.r.x, d.r.y, d.r.width, d.r.height, null);
            else {
                g2.setColor(Color.MAGENTA);
                g2.fillOval(d.r.x, d.r.y, d.r.width, d.r.height);
            }
        }

       
        int bx = basket.x - 20, by = basket.y - 35, bw = basket.width + 40, bh = basket.height + 70;
        if (basketImg != null) g2.drawImage(basketImg, bx, by, bw, bh, null);
        else {
            g2.setColor(new Color(160, 100, 50));
            g2.fillRoundRect(basket.x, basket.y, basket.width, basket.height, 10, 10);
        }

        
        g2.setColor(Color.BLACK);
        g2.fillRoundRect(10, 10, 170, 55, 12, 12);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Score: " + score, 20, 35);
        g2.drawString("Missed: " + missed + "/10", 20, 58);

        if (over) {
            g2.setColor(new Color(0, 0, 0, 170));
            g2.fillRect(0, 0, W, H);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 40));
            g2.drawString("GAME OVER", W/2 - 130, H/2);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
            g2.drawString("Press R to restart", W/2 - 85, H/2 + 35);
        }
    }

    
    @Override public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) left = true;
        if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) right = true;

        if (k == KeyEvent.VK_R) {
            drops.clear();
            score = 0; missed = 0; over = false;
        }
    }
    @Override public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) left = false;
        if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) right = false;
    }
    @Override public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Catch The Falling Object");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            CatchTheFallingObject game = new CatchTheFallingObject();
            frame.setContentPane(game);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            frame.setVisible(true);
            game.requestFocusInWindow();
        });
    }
}
