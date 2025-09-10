public class Node {

    //POS MATRIX: X, Y, Z, 1
    double[] posMatrix;

    double xAngle = 0;
    double yAngle = 0;
    double zAngle = 0;

    double[] transMatrix;
    double[] rotatedMatrix;
    double[] totalMatrix;

    double[] cameraAffectedTrans;
    double[] cameraAffectedRotation;

    double[][] viewMatrix = new double[4][4];

    double yaw;
    double pitch;
    
    public Node (double[] posMatrix, double[] transMatrix) {
        this.posMatrix = posMatrix;
        this.transMatrix = transMatrix;
        this.rotatedMatrix = new double[]{posMatrix[0], posMatrix[1],posMatrix[2],1};
        this.totalMatrix = new double[4];

        this.cameraAffectedTrans = new double[]{transMatrix[0],transMatrix[1],transMatrix[2],1};
        this.cameraAffectedRotation = new double[]{posMatrix[0], posMatrix[1],posMatrix[2],1};
    }

    public void changePosition(double xc, double yc, double zc) {
        double[][] translateMatrix = {{1,0,0,xc},{0,1,0,yc},{0,0,1,zc},{0,0,0,1}};

        multiplyTransMatrix(translateMatrix);
    }

    public void scaleMatrix(double xa, double ya, double za) {
        double[][] scaleMatrix = {{xa,0,0,0},{0,ya,0,0},{0,0,za,0},{0,0,0,1}};
        multiplyTransMatrix(scaleMatrix);
    } 

    //make it rotate on the change
    public void rotateMatrix(double xr, double yr, double zr) {
        xAngle += xr;
        double[][] rotMatrix = {{1,0,0,0},{0,Math.cos(Math.toRadians(xAngle)),Math.sin(Math.toRadians(xAngle)),0},{0,Math.sin(Math.toRadians(xAngle)) * -1,Math.cos(Math.toRadians(xAngle)),0},{0,0,0,1}};

        rotatedMatrix = multiplyMatrix(rotMatrix, posMatrix);

        yAngle += yr;
        double[][] rotMatrix2 = {{Math.cos(Math.toRadians(yAngle)),0,Math.sin(Math.toRadians(yAngle)) * -1,0},{0,1,0,0},{Math.sin(Math.toRadians(yAngle)),0,Math.cos(Math.toRadians(yAngle)),0},{0,0,0,1}};

        rotatedMatrix = multiplyMatrix(rotMatrix2, rotatedMatrix);

        zAngle += zr;
        double[][] rotMatrix3 = {{Math.cos(Math.toRadians(zAngle)),Math.sin(Math.toRadians(zAngle)) * -1,0,0},{Math.sin(Math.toRadians(zAngle)),Math.cos(Math.toRadians(zAngle)),0,0},{0,0,1,0},{0,0,0,1}};
        
        rotatedMatrix = multiplyMatrix(rotMatrix3, rotatedMatrix);
    }

    public void rotateTranslateMatrix(double xr, double yr) {
        yaw += yr;
        pitch += xr;

        double[][] rotMatrix2 = {{Math.cos(Math.toRadians(yaw)),0,Math.sin(Math.toRadians(yaw)) * -1,0},{0,1,0,0},{Math.sin(Math.toRadians(yaw)),0,Math.cos(Math.toRadians(yaw)),0},{0,0,0,1}};

        double[][] rotMatrix = {{1,0,0,0},{0,Math.cos(Math.toRadians(pitch)),Math.sin(Math.toRadians(pitch)),0},{0,Math.sin(Math.toRadians(pitch)) * -1,Math.cos(Math.toRadians(pitch)),0},{0,0,0,1}};

        double[][] fRotMatrix = multiplyMatrix(rotMatrix, rotMatrix2);

        cameraAffectedTrans = multiplyMatrix(fRotMatrix, transMatrix);
        cameraAffectedRotation = multiplyMatrix(fRotMatrix, rotatedMatrix);
    }

    public void rotateMatrix(double xr, double yr, double zr, double x, double y, double z) {
        changePosition(x, -y, z);
        double[][] rotMatrix = {{1,0,0,0},{0,Math.cos(Math.toRadians(xr)),Math.sin(Math.toRadians(xr)),0},{0,Math.sin(Math.toRadians(xr)) * -1,Math.cos(Math.toRadians(xr)),0},{0,0,0,1}};

        transMatrix = multiplyMatrix(rotMatrix, transMatrix);
        rotatedMatrix = multiplyMatrix(rotMatrix, rotatedMatrix);

        double[][] rotMatrix2 = {{Math.cos(Math.toRadians(yr)),0,Math.sin(Math.toRadians(yr)) * -1,0},{0,1,0,0},{Math.sin(Math.toRadians(yr)),0,Math.cos(Math.toRadians(yr)),0},{0,0,0,1}};

        transMatrix = multiplyMatrix(rotMatrix2, transMatrix);
        rotatedMatrix = multiplyMatrix(rotMatrix2, rotatedMatrix);

        double[][] rotMatrix3 = {{Math.cos(Math.toRadians(zr)),Math.sin(Math.toRadians(zr)) * -1,0,0},{Math.sin(Math.toRadians(zr)),Math.cos(Math.toRadians(zr)),0,0},{0,0,1,0},{0,0,0,1}};
        
        transMatrix = multiplyMatrix(rotMatrix3, transMatrix);
        rotatedMatrix = multiplyMatrix(rotMatrix3, rotatedMatrix);
        changePosition(-x, y, -z);
    }

    public void multiplyMatrix(double[][] identity) {
        int sCounter = 0;
        int counter = 0;
        double[] fVector = new double[4];
        for (double[] i : identity) {
            double total = 0;
            for (double j : i) {
                total += posMatrix[counter] * j; 
                counter++;
            }
            fVector[sCounter] = total;
            counter = 0;
            sCounter++;
        }
        posMatrix = fVector;
    }

    public void multiplyTransMatrix(double[][] identity) {
        int sCounter = 0;
        int counter = 0;
        double[] fVector = new double[4];
        for (double[] i : identity) {
            double total = 0;
            for (double j : i) {
                total += transMatrix[counter] * j; 
                counter++;
            }
            fVector[sCounter] = total;
            counter = 0;
            sCounter++;
        }
        transMatrix = fVector;
    }

    public double[] multiplyMatrix(double[][] identity, double[] vec) {
        int sCounter = 0;
        int counter = 0;
        double[] fVector = new double[4];
        for (double[] i : identity) {
            double total = 0;
            for (double j : i) {
                total += vec[counter] * j; 
                counter++;
            }
            fVector[sCounter] = total;
            counter = 0;
            sCounter++;
        }
        return fVector;
    }

    public double[][] multiplyMatrix(double[][] i1, double[][] i2) {
        double[][] fVector = new double[4][4];
        
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                fVector[r][c] = 0;
                for (int i = 0; i < 4; i++){
                    fVector[r][c] += i1[r][i] * i2[i][c];
                }
            }
        }

        return fVector;
    }

    public double[][] invertRotationMatrix(double[][] m) {
        double[][] inv = new double[4][4];
        for (int i = 0; i < 3; i++) {  // Only 3x3 rotation part
            for (int j = 0; j < 3; j++) {
                inv[i][j] = m[j][i];  // Transpose
            }
        }
        inv[3][3] = 1;
        return inv;
    }

    public void findTotal() {
        totalMatrix[0] = cameraAffectedTrans[0] + cameraAffectedRotation[0];
        totalMatrix[1] = cameraAffectedTrans[1] + cameraAffectedRotation[1];
        totalMatrix[2] = cameraAffectedTrans[2] + cameraAffectedRotation[2];
        totalMatrix[3] = 1;
    }

    public double[] getPos2D(double distance) {
        findTotal();
        if (totalMatrix[2] == 0) {
            double factor = distance / (0.1);
            int x = (int)((totalMatrix[0]) * factor) + 500;
            int y = (int)((totalMatrix[1]) * factor) + 500;
            return new double[]{x,y};
        }
        else if (totalMatrix[2] > 0) {
            double factor = distance / (totalMatrix[2]);
            int x = (int)((totalMatrix[0]) * factor) + 500;
            int y = (int)((totalMatrix[1]) * factor) + 500;
            return new double[]{x,y};
        }
        else {
            double factor = distance / (totalMatrix[2]) + 20;
            int x = (int)(totalMatrix[0] * factor) + 500;
            int y = (int)(totalMatrix[1] * factor) + 500;
            return new double[]{x,y};
        }        
    }

    double logisticProjection(double z, double d) {
        double k = 0.08;    // steepness
        return (1000) / (1 + Math.pow(Math.E, k*(z+d)));
    }


}