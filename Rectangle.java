import java.util.ArrayList;
import java.util.Arrays;
import java.awt.*;
public class Rectangle {

    Node[] cube;

    int[][] faces = {
        {0, 1, 5, 6}, // front
        {2, 3, 7, 4}, // back
        {0, 2, 4, 6}, // top
        {1, 3, 7, 5}, // bottom
        {0, 1, 3, 2}, // right
        {6, 5, 7, 4}  // left
    };

    double[][] d2Cube;

    Color c;

    double x;
    double y;
    double z;
    double l;
    double w;
    double h;

    double speed = 0;

    public double getCameraDistance() {
        return Math.sqrt(x*x + y*y + (-400-z)*(-400-z));
    }

    public Rectangle(double l, double h, double w, double x, double y, double z, Color c) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.l = l;
        this.w = w;
        this.h = h;

        cube = new Node[]{
            new Node(new double[] {l/2,h/2,w/2,1}, new double[] {x,y,z,1}),
            new Node(new double[] {l/2,-h/2,w/2,1}, new double[] {x,y,z,1}),
            new Node(new double[] {l/2,h/2,-w/2,1}, new double[] {x,y,z,1}),
            new Node(new double[] {l/2,-h/2,-w/2,1}, new double[] {x,y,z,1}),
            new Node(new double[] {-l/2,h/2,-w/2,1}, new double[] {x,y,z,1}),
            new Node(new double[] {-l/2,-h/2,w/2,1}, new double[] {x,y,z,1}),
            new Node(new double[] {-l/2,h/2,w/2,1}, new double[] {x,y,z,1}),
            new Node(new double[] {-l/2,-h/2,-w/2,1}, new double[] {x,y,z,1}),
        };

        
        d2Cube = new double[cube.length][2]; 

        this.c = c;
    }

    public void changePosition(double xc, double yc, double zc) {
        for (Node n : cube) {
            n.changePosition(xc,yc,zc);
        }
        x += xc;
        y += yc;
        z += zc;
    }

    public void scalePosition(double xs, double ys, double zs) {
        for (Node n : cube) {
            n.scaleMatrix(xs,ys,zs);
        }
        x *= xs;
        y *= ys;
        z *= zs;
    }

    public void rotateRect(double xr, double yr, double zr) {
        for (Node n : cube) {
            n.rotateMatrix(xr,yr,zr);
        }
    }

    public void rotateRect(double xr, double yr, double zr, double x, double y, double z) {
        for (Node n : cube) {
            n.rotateMatrix(xr,yr,zr,x,y,z);
        }
    }

    

    public void TRotateRect(double xr, double yr) {
        for (Node n : cube) {
            n.rotateTranslateMatrix(xr,yr);
        }
    }

    public void gravity() {
        changePosition(0, -speed, 0);
    }

    //check this out.. its fishy as hell
    public double getClosestZ() {
    double maxZ = Double.POSITIVE_INFINITY;
        for (Node n : cube) {
            if (n.transMatrix[2]+n.rotatedMatrix[2] > maxZ) {
              maxZ = n.transMatrix[2]+n.posMatrix[2];
            }
        }
        return maxZ;
    }

    public void draw(Graphics2D g) {
        boolean evBehind = true;
        for (Node n : cube) {
            if (n.transMatrix[2] + n.rotatedMatrix[2] > -400) {
                evBehind = false;
            }
        }
        if (!evBehind) {
            int distance = 400;
            for (Node n : cube) {
                n.findTotal();
            }

            /*for (int i = 0; i < cube.length; i++) {
                d2Cube[i] = cube[i].getPos2D(distance);
            }*/

            Arrays.sort(faces, (a, b) -> {
                double zA = 0, zB = 0;
                for (int i = 0; i < 4; i++) {
                    zA += cube[a[i]].rotatedMatrix[2];
                    zB += cube[b[i]].rotatedMatrix[2];
                }
                return Double.compare(zB, zA); // draw farther ones first
            });

            for (int[] f : faces) {
                ArrayList<double[]> nodes = new ArrayList<>();
                for (int i : f) {
                    nodes.add(cube[i].totalMatrix);
                }

                ArrayList<double[]> clipped = clipFace(nodes, -5);

                ArrayList<Point> projected = new ArrayList<>();
                for (double[] p : clipped) {
                    double factor;
                    if (p[2] == 0) {
                        factor = distance / Math.max(0.01, p[2]);
                    }else {
                        factor = distance / p[2];
                    }
                    int x = (int)(p[0] * factor) + 500;
                    int y = 500 - (int)(p[1] * factor);
                    projected.add(new Point(x, y));
                }

                boolean faceVisible = true;
                for (int i = 0; i < f.length; i++) {
                    if (f[i] < 0 || f[i] >= d2Cube.length || d2Cube[f[i]] == null) {
                        faceVisible = false;
                        break;
                    }
                }
                if (!faceVisible) continue;

                int[] xPoints = projected.stream().mapToInt(p -> p.x).toArray();
                int[] yPoints = projected.stream().mapToInt(p -> p.y).toArray();

                /*boolean faceOut = false;
                for (int i = 0; i < f.length; i++) {
                    if (d2Cube[f[i]] == null) {
                        faceOut = true;
                    }
                    xPoints[i] = (int) d2Cube[f[i]][0];
                    yPoints[i] = (int) d2Cube[f[i]][1];
                }
                if (faceOut) continue;*/

                //diffuse lighting
                double[] p1 = cube[f[0]].posMatrix;
                double[] p2 = cube[f[1]].posMatrix;
                double[] p3 = cube[f[2]].posMatrix;

                double[] a = new double[] {
                    p2[0]-p1[0],
                    p2[1]-p1[1],
                    p2[2]-p1[2]
                };

                double[] b = new double[] {
                    p3[0]-p1[0],
                    p3[1]-p1[1],
                    p3[2]-p1[2]
                };

                double[] normV = cross(a, b);
                normV = normalize(normV);

                double[] lightDir = {0.6, 0.3, -1};

                double dotProduct = dot(normV, lightDir);
                double dot = Math.max(0, dotProduct);

                //specular
                double[] viewDir = {0.6, 0.3, -1};

                double[] reflect = new double[]{
                    2 * dotProduct * normV[0] - lightDir[0],
                    2 * dotProduct * normV[1] - lightDir[1],
                    2 * dotProduct * normV[2] - lightDir[2]
                };

                reflect = normalize(reflect);

                double s = 8;
                double specular = Math.pow(Math.max(0, dot(viewDir, reflect)), s);

                double specularStrength = 0.3;
                int specR = (int) (specularStrength * specular * 255);

                //ambient
                double ambient = 0.6;
                double lightIntensity = Math.min(1.0, ambient + 0.6 * dot);


                g.setColor(new Color(Math.min(255, (int)(c.getRed() * lightIntensity + specR)), Math.min(255, (int)(c.getGreen() * lightIntensity + specR)), Math.min(255, (int)(c.getBlue() * lightIntensity + specR))));
                g.fillPolygon(xPoints, yPoints, projected.size());

                /*g.setColor(Color.GREEN);
                for (int i = 0; i < 4; i++) {
                    int j = (i + 1) % 4;
                    g.drawLine(xPoints[i], yPoints[i], xPoints[j], yPoints[j]);
                }*/
            }
        }
    }

    public ArrayList<double[]> clipFace(ArrayList<double[]> input, double nearLimit) {
        ArrayList<double[]> output = new ArrayList<>();

        for (int i = 0; i < input.size(); i++) {
            double[] current = input.get(i);
            double[] prev = input.get((i - 1 + input.size()) % input.size());

            boolean currIn = current[2] < nearLimit;
            boolean prevIn = prev[2] < nearLimit;

            if (prevIn && currIn) {
                // Both in, keep current
                output.add(current);
            } else if (!prevIn && currIn) {
                // Entering from outside
                output.add(intersect(prev, current, nearLimit));
                output.add(current);
            } else if (prevIn && !currIn) {
                // Leaving toward outside
                output.add(intersect(prev, current, nearLimit));
            }
            // Else both are outside – do nothing
        }

        return output;
    }

    public double[] intersect(double[] p1, double[] p2, double nearLimit) {
        double t = (nearLimit - p1[2]) / (p2[2] - p1[2]);
        double[] result = new double[3];
        for (int i = 0; i < 3; i++) {
            result[i] = p1[i] + t * (p2[i] - p1[i]);
        }
        result[2] = nearLimit; // Enforce precision
        return result;
    }  

    public double[] normalize(double[] normVec) {
        double[] newVec = new double[normVec.length];
        double len = 0;
        for (double d : normVec) {
            len += d * d;
        }
        len = Math.sqrt(len);

        for (int i = 0; i < normVec.length; i++) {
            newVec[i] = normVec[i] / len;
        }

        return newVec;
    }

    public double dot(double[] dotVec1, double[] dotVec2) {
        double dotPr = 0;

        for (int i = 0; i < dotVec1.length; i++) {
            dotPr += dotVec1[i] * dotVec2[i];
        }

        return dotPr;
    }

    //must use vectors of length 3
    public double[] cross(double[] cVec1, double[] cVec2) {
        double[] newVec = new double[3];

        newVec[0] = cVec1[1] * cVec2[2] - cVec1[2] * cVec2[1];
        newVec[1] = cVec1[2] * cVec2[0] - cVec1[0] * cVec2[2];
        newVec[2] = cVec1[0] * cVec2[1] - cVec1[1] * cVec2[0];

        return newVec;
    }

    public static boolean nearBounds(Rectangle r1, Rectangle r2, int nFactor) {
        double halfL = r1.l / 2.0;
        double halfW = r1.w / 2.0;
        double halfH = r1.h / 2.0;

        double minX1 = r1.x - halfL - nFactor;
        double maxX1 = r1.x + halfL + nFactor;

        double minY1 = r1.y - halfH - nFactor;
        double maxY1 = r1.y + halfH + nFactor;

        double minZ1 = r1.z - halfW - nFactor;
        double maxZ1 = r1.z + halfW + nFactor;

        halfL = r2.l / 2.0;
        halfW = r2.w / 2.0;
        halfH = r2.h / 2.0;

        double minX2 = r2.x - halfL - nFactor;
        double maxX2 = r2.x + halfL + nFactor;

        double minY2 = r2.y - halfH - nFactor;
        double maxY2 = r2.y + halfH + nFactor;

        double minZ2 = r2.z - halfW - nFactor;
        double maxZ2 = r2.z + halfW + nFactor;

        boolean isClose =
            maxX1 >= minX2 && minX1 <= maxX2 &&
            maxY1 >= minY2 && minY1 <= maxY2 &&
            maxZ1 >= minZ2 && minZ1 <= maxZ2;

        return isClose;
    }

    public void setYP(double y, double p) {
        for (Node n : cube) {
            n.yaw = y;
            n.pitch = p;
        }
    }
}
