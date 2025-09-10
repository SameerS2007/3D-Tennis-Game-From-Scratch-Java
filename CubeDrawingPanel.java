import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.awt.event.*;

public class CubeDrawingPanel extends JPanel implements KeyListener, MouseListener {
    ArrayList<Rectangle> shapes = new ArrayList<Rectangle>();
    Rectangle platform;
    Rectangle bouncer;
    ArrayList<Rectangle> racket = new ArrayList<Rectangle>();
    double speed;
    Robot r;
    boolean warpEnabled = true;
    boolean isWalkingW = false;
    boolean isWalkingA = false;
    boolean isWalkingS = false;
    boolean isWalkingD = false;

    double dx = 0;
    double dy = 0;
    double oldPosX = 500;
    double oldPosY = 500;
    double pitch;

    double yaw = 0;
    double zSpeed = -3;
    double xSpeed = 0;

    int s1 = 0;
    int s2 = 0;

    int power = 0;
    int stPower = 0;
    int pTime = 0;
    int charging = 0;
    int bounceCount;
    Enemy enemy = new Enemy(0, 30,450, Color.RED);

    int x;
    int z;

    Rectangle bounds;
    Rectangle bPlat;

    public CubeDrawingPanel() throws AWTException {
        setBackground(new Color(186,253,255));
        platform = new Rectangle(800, 5, 2900, 0, 50,150, new Color(51,153,102));
        bouncer = new Rectangle(7, 7, 7, 0, -30,-200, new Color(146,210,80));
        shapes.add(platform);
        shapes.add(bouncer);
        shapes.add(new Rectangle(1200, 1200, 20, 0, 50, 450, Color.GRAY));
        shapes.add(new Rectangle(100, 100, 1330, 453, 10, -200, Color.GRAY));
        shapes.add(new Rectangle(100, 100, 1330, -453, 10, -200, Color.GRAY));
        shapes.add(new Rectangle(100, 100, 1330, -553, -90, -200, Color.GRAY));
        shapes.add(new Rectangle(100, 100, 1330, 553, -90, -200, Color.GRAY));
        shapes.add(new Rectangle(100, 100, 1330, -653, -190, -200, Color.GRAY));
        shapes.add(new Rectangle(100, 100, 1330, 653, -190, -200, Color.GRAY));
        shapes.add(new Rectangle(6, 300, 6, -653, -300, 500, Color.GRAY));
        shapes.add(new Rectangle(6, 300, 6, 653, -300, 500, Color.GRAY));
        shapes.add(new Rectangle(300, 20, 1330, -500, -400, -200, Color.GRAY));
        shapes.add(new Rectangle(300, 20, 1330, 500, -400, -200, Color.GRAY));
        shapes.add(new Rectangle(500, 5, 390, 0, 50, -150, new Color(51,102,153)));
        bounds = new Rectangle(500, 5, 330, 0, 50, -150, new Color(51,102,153));
        shapes.add(bounds);
        bPlat = new Rectangle(500, 5, 390, 0, 50, -550, new Color(51,102,153));
        bPlat.z += 100;
        shapes.add(bPlat);
        shapes.add(new Rectangle(500, 5, 10, 0, 50, -350, new Color(254,255,243)));
        shapes.add(new Rectangle(500, 5, 10, 0, 50, -350, new Color(254,255,243)));
        shapes.add(new Rectangle(10, 5, 790, 255, 50, -350, new Color(254,255,243)));
        shapes.add(new Rectangle(10, 5, 790, -255, 50, -350, new Color(254,255,243)));
        shapes.add(new Rectangle(500, 5, 10, 0, 50, -740, new Color(254,255,243)));
        shapes.add(new Rectangle(520, 5, 10, 0, 50, 50, new Color(254,255,243)));
        for (int i = 0; i < 3; i++) {
            shapes.add(new Rectangle(480, 2, 1, 0, 50 - ((i+1) * 10), -350, Color.WHITE));
        }
        for (int i = 0; i < 16; i++) {
            shapes.add(new Rectangle(2, 70, 1, -520 + ((i+10)*30), 50, -350, Color.WHITE));
        }
        shapes.add(new Rectangle(10, 35, 5, -240, 32, -355, Color.LIGHT_GRAY));
        shapes.add(new Rectangle(10, 35, 5, 240, 32, -355, Color.LIGHT_GRAY));
        shapes.add(new Rectangle(500, 5, 10, 0, 15, -360, Color.LIGHT_GRAY));

        for (int i = 0; i < 10; i++) {
            racket.add(new Rectangle(37, 2, 1, 23 , -31 + ((i+1)*5),-30, Color.WHITE));
        }
        for (int i = 0; i < 5; i++) {
            racket.add(new Rectangle(2, 47, 1, 5 + (i+1)*5, 0, -30, Color.WHITE));
        }

        racket.add(new Rectangle(7, 55, 5, 20, 55, -30, Color.BLACK));
        racket.add(new Rectangle(37, 5, 5, 23, -25, -30, Color.YELLOW)); // TOP
        racket.add(new Rectangle(37, 5, 5, 23, 27, -30, Color.YELLOW)); // BOTTOM
        racket.add(new Rectangle(5, 50, 5, 7, 0, -30, Color.YELLOW)); // RIGHT
        racket.add(new Rectangle(5, 50, 5, 39, 0, -30, Color.YELLOW)); // LEFT
        
        
        
        
        

        for (Rectangle r : racket) {
            r.changePosition(-20, -3, 0);
            r.rotateRect(0, -10, -10, 0, 0, 0);
            r.changePosition(-20, -3, 0);
        }

        for (Rectangle r : shapes) {
            r.changePosition(0, 0, 600);
        }

        r = new Robot();

        addKeyListener(this);
        addMouseListener(this);
        setFocusable(true);
        requestFocusInWindow();

        try {
            //r.mouseMove((int)oldPosX, (int)oldPosY);
        } catch (Exception e) {System.err.println(e);}
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        Collections.sort(shapes, (a, b) -> Double.compare(b.z, a.z));

        bouncer.speed -= 0.1;

        bouncer.rotateRect(10, 10, 0);
        bouncer.gravity();
        bouncer.changePosition(xSpeed * 1.5, 0, zSpeed * 1.5);

        if (bouncer.y >= platform.y-10) {
            bouncer.speed = -bouncer.speed+0.1;
            bounceCount++;

            if (enemy.ballPlay == 1) {
                if (bounceCount == 1) {
                    if (!(bouncer.x < bounds.x + bounds.l/2 && bouncer.x > bounds.x - bounds.l/2 && bouncer.z < bounds.z + bounds.w/2 && bouncer.z > bounds.z - bounds.w/2)) {
                        reset();
                        s2++;
                    }
                } else if (bounceCount == 2) {
                    reset();
                    s1++;
                }
            } else if (enemy.ballPlay == 0) {
                if (bounceCount == 1) {
                    if (!(bouncer.x < bPlat.x + bPlat.l/2 && bouncer.x > bPlat.x - bPlat.l/2 && bouncer.z < bPlat.z-100 + bPlat.w/2 && bouncer.z > bPlat.z-100 - bPlat.w/2)) {
                        reset();
                        s1++;
                    }
                } else if (bounceCount == 2) {
                    reset();
                    s2++;
                }
            }
        }


        if (warpEnabled) {
            PointerInfo pf = MouseInfo.getPointerInfo();
            Point mouse = pf.getLocation();
            dx = mouse.x - oldPosX;
            dy = mouse.y - oldPosY;
            try {
            r.mouseMove((int)oldPosX, (int)oldPosY);
            } catch (Exception e) {System.err.println(e);}

        }
        
        double sensitivity = 0.05;
        double angleY = dx * sensitivity;
        //double angleY = 5;
        double angleX = dy * sensitivity;
        //double angleX = 0;

        yaw += angleY;

        if (pitch > 60 && angleX < 0) pitch = 60;
        if (pitch < -60 && angleX > 0) pitch = -60;

        if (pitch <= 60 && pitch >= -60) {
            pitch += angleX;
            for (Rectangle r : shapes) {
                r.TRotateRect(angleX, 0);
            }

            enemy.camRotate(angleX, 0);
        } 

        for (Rectangle r : shapes) {
                r.TRotateRect(0, angleY);
            }

            enemy.camRotate(0, angleY);

        for (Rectangle r : racket) {
            r.TRotateRect(0, 0);
        }
        
        if (charging == 1) {
            power++;
            for (Rectangle r : racket) {
                if (power <= 20) {
                    r.rotateRect(1,-1,0,-20, 49, -30);
                }   
                
            }
        } else if (charging == 2) {
            power--;
            for (Rectangle r : racket) {
                if (power >= 0) r.rotateRect(-2,2,0,-20, 49, -30);
            }
            if (power == 0) charging = 3;
        } else if (charging == 3) {
            power--;
            for (Rectangle r : racket) {
                if (power >= -(pTime)) r.rotateRect(1,-1,0,-20, 49, -30);
            }
            if (power == -(pTime)) {
                charging = 0;
                power = 0;
            } 
        }

        double moveZ = Math.cos(Math.toRadians(yaw)) * 2.5;
        double moveX = Math.sin(Math.toRadians(yaw)) * 2.5;

        double strafeZ = Math.cos(Math.toRadians(yaw) + Math.PI / 2) * 2.5;
        double strafeX = Math.sin(Math.toRadians(yaw) + Math.PI / 2) * 2.5;

        if (isWalkingW) {
            for (Rectangle r : shapes) {
                r.changePosition(moveX, 0, moveZ);
            }
            x += moveX;
            z += moveZ;
            enemy.movePos(moveX, moveZ);
        } if (isWalkingS) {
            for (Rectangle r : shapes) {
                r.changePosition(-moveX, 0, -moveZ);
            }
            x += -moveX;
            z += -moveZ;
            enemy.movePos(-moveX, -moveZ);
        } if (isWalkingA) {
            for (Rectangle r : shapes) {
                r.changePosition(-strafeX, 0, -strafeZ);
            }
            x += -strafeX;
            z += -strafeZ;
            enemy.movePos(-strafeX, -strafeZ);
        } if (isWalkingD) {
            for (Rectangle r : shapes) {
                r.changePosition(strafeX, 0, strafeZ);
            }
            x += strafeX;
            z += strafeZ;
            enemy.movePos(strafeX, strafeZ);
        }
        
        sortShapes(shapes);
        for (Rectangle r : shapes) {
            r.draw(g2);
        }
 

        enemy.draw(g2);

        for (Rectangle r : racket) {
            r.draw(g2);
        }

        enemy.play(bounds, bPlat, xSpeed, bouncer.speed, zSpeed, bouncer.x, bouncer.y, bouncer.z);
        if (enemy.ballPlay == 2) {
            xSpeed = enemy.shot[0];
            bouncer.speed = enemy.shot[1];
            zSpeed = enemy.shot[2];
            enemy.ballPlay = 0;
            bounceCount = 0;
        }

        g.setColor(Color.BLACK); 
        g.setFont(new Font("Arial", Font.BOLD, 20)); 
        g.drawString(s1 + " - " + s2, 50, 50); 

        if (s2 >= 5 && s1 < 5) {
            g.setFont(new Font("Arial", Font.BOLD, 150)); 
            g.drawString("YOU LOSE", 20, 500);
        }
        if (s1 >= 5 && s2 < 5) {
            g.setFont(new Font("Arial", Font.BOLD, 150)); 
            g.drawString("YOU WIN", 20, 500); 
        }
    }

    /*public void gravity(Rectangle r) {
        r.changePosition(0, -speed, 0);
    }*/

    //devise a better way to do this
    public void sortShapes(ArrayList<Rectangle> r) {
        shapes.sort((a, b) -> Double.compare(b.getClosestZ(), a.getClosestZ()));
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_A) {
            isWalkingA = true;
        } else if (key == KeyEvent.VK_D) {
            isWalkingD = true;
        } else if (key == KeyEvent.VK_W) {
            isWalkingW = true;
        } else if (key == KeyEvent.VK_S) {
            isWalkingS = true;
        }
        else if (key == KeyEvent.VK_ESCAPE) {
            warpEnabled = false;
        } else if (key == KeyEvent.VK_L) {
            warpEnabled = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_A) {
            isWalkingA = false;
        } else if (key == KeyEvent.VK_D) {
            isWalkingD = false;
        } else if (key == KeyEvent.VK_W) {
            isWalkingW = false;
        } else if (key == KeyEvent.VK_S) {
            isWalkingS = false;
        }
    }

    
    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override public void mousePressed(MouseEvent e) {
        charging = 1;
    }
    @Override public void mouseReleased(MouseEvent e) {
        if (power > 20) power = 20;
        
        stPower = power;
        pTime = power;
      
        charging = 2;

        boolean inRange = false;
        for (Rectangle r : racket) {
            if (Rectangle.nearBounds(bouncer, r, 30)) {
                inRange = true;
            }
        }
        if (inRange) {
            double factor = 0.2;
            zSpeed = -(stPower * factor) * Math.cos(Math.toRadians(yaw)) * 1.5;
            xSpeed = -(stPower * factor) * Math.sin(Math.toRadians(yaw)) * 1.5;
            bouncer.speed = - pitch / 10;
            //bouncer.speed = 1;
            enemy.ballPlay = 1;
            bounceCount = 0;
        }
    }
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}

    public void reset() {
        shapes.remove(bouncer);
        bouncer = new Rectangle(7, 7, 7, 0, -30,-200, new Color(146,210,80));
        bouncer.changePosition(0, 0, 600);
        bouncer.changePosition(x, 0, z);
        bouncer.setYP(yaw, pitch);
        shapes.add(bouncer);
        zSpeed = -3;
        xSpeed = 0;
        bounceCount = 0;
        enemy.ballPlay = 0;
    }
}