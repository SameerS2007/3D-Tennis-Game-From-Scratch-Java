public class Camera {
    double posX;
    double posY;
    double posZ;

    double pitch, yaw;

    public Camera(double x, double y, double z, double pitch, double yaw) {
        this.posX = x;
        this.posY = y;
        this.posZ = z;
        this.pitch = pitch;
        this.yaw = yaw;
    }

    public double[][] getViewMatrix() {
        double cosYaw = Math.cos(Math.toRadians(-yaw));
        double sinYaw = Math.sin(Math.toRadians(-yaw));
        double cosPitch = Math.cos(Math.toRadians(pitch));
        double sinPitch = Math.sin(Math.toRadians(pitch));

        double[][] yawMatrix = {
            {cosYaw, 0, -sinYaw, 0},
            {0, 1, 0, 0},
            {sinYaw, 0, cosYaw, 0},
            {0, 0, 0, 1}
        };

        double[][] pitchMatrix = {
            {1, 0, 0, 0},
            {0, cosPitch, -sinPitch, 0},
            {0, sinPitch, cosPitch, 0},
            {0, 0, 0, 1}
        };

        double[][] translationMatrix = {
            {1, 0, 0, -posX},
            {0, 1, 0, -posY},
            {0, 0, 1, -posZ},
            {0, 0, 0, 1}
        };

        return multiplyMatrix(yawMatrix, multiplyMatrix(pitchMatrix, translationMatrix));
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
}
