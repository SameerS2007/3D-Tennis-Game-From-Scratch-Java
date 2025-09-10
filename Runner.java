import java.awt.AWTException;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

import javax.swing.*;
//import java.awt.*;
public class Runner {
    
    public static void main(String[] args) throws InterruptedException, AWTException {
        boolean run = true;        

        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 1000);
        CubeDrawingPanel cd = new CubeDrawingPanel();
        frame.add(cd);
        frame.setVisible(true);
        hideCursor(cd);
        //cd.requestFocusInWindow();

        while (run) {
            cd.repaint();
            Thread.sleep(10);
        }
    }

    public static void hideCursor(Component c) {
        BufferedImage cursorImg = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Cursor blankCursor = Toolkit.getDefaultToolkit().createCustomCursor(
            cursorImg, new Point(0, 0), "blank cursor");
        c.setCursor(blankCursor);
    }
}
