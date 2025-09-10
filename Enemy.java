import java.awt.*;

public class Enemy {
    Rectangle body;
    Rectangle head;
    int ballPlay = 0;
    Rectangle bounds;
    double[] movPos;
    double[] shot;

    public Enemy(double x, double y, double z, Color c) {
        body = new Rectangle(25, 50, 25, x, y, z, c);
        head = new Rectangle(15, 15, 15, x, y-30, z, new Color(210, 180, 140));
    }

    public void play(Rectangle bounds, Rectangle oBounds, double xS, double yS, double zS, double x, double y, double z) {
        if (ballPlay == 1) {
            movPos = predictLanding(xS, yS, zS, x, y, z);
            double[] dir = calculateDirection(new double[]{body.x, body.y, body.z}, movPos);
            dir[0] = dir[0] / Math.sqrt(dir[0] * dir[0] + dir[2] * dir[2]);
            dir[2] = dir[2] / Math.sqrt(dir[0] * dir[0] + dir[2] * dir[2]);
            if (Math.abs(body.x - x) < 6 && Math.abs(body.z - z) < 6) {
                int ran = (int) (Math.random() * 5);
                if (ran == 4) {
                    ballPlay = 0;
                } else {
                    ballPlay = 2;
                    shot = findOpen(x, y, z, oBounds);
                }
            } else if (body.x + dir[0] * 5 < bounds.x + bounds.l/2 && body.x + dir[0] * 5 > bounds.x - bounds.l/2 && body.z + dir[2] * 5 < bounds.z + bounds.w/2 && body.z + dir[2] * 5 > bounds.z - bounds.w/2) {
                body.changePosition(dir[0] * 5, 0, dir[2] * 5);
                head.changePosition(dir[0] * 5, 0, dir[2] * 5);
            }
        }
    }

    public double[] findOpen(double x, double y, double z, Rectangle oBounds) {
        boolean found = false;
        double xSpeed = 0;
        double ySpeed = 0;
        double zSpeed = 0;
        while (!found) {
            zSpeed = -1 * ((Math.random() * 2) + 2);
            xSpeed = (Math.random() * 4) - 2;
            ySpeed = Math.random() * 3 + 3;

            double[] landing = predictLanding(xSpeed, ySpeed, zSpeed, x, y, z);
            double xP = landing[0];
            double zP = landing[2];
            if (xP > oBounds.x - oBounds.l/2 && xP < oBounds.x + oBounds.l/2 && zP > oBounds.z-100 - oBounds.w/2 && zP < oBounds.z-100 + oBounds.w/2) {
                found = true;
            }
        }
        return new double[] {xSpeed, ySpeed, zSpeed};

    }

    public double[] calculateDirection(double[] vec1, double[] vec2) {
        return new double[] {vec2[0] - vec1[0], 0, vec2[2] - vec1[2]};
    } 

    public double[] predictLanding(double xS, double yS, double zS, double x, double y, double z) {
        while (y < 40 || yS > 0) {
            yS -= 0.1;
            x += xS;
            y -= yS;
            z += zS;
        }
        return new double[]{x, 40, z};
    }
    

    public void draw(Graphics2D g) {
        body.draw(g);
        head.draw(g);
    }

    public void camRotate(double aX, double aY) {
        head.TRotateRect(aX, aY);
        body.TRotateRect(aX, aY);
    }

    public void movePos(double x, double z) {
        head.changePosition(x, 0, z);
        body.changePosition(x, 0, z);
    }
}
