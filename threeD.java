
public class threeD {

  private static final int SCREENX = 30;
  private static final int SCREENY = 30;

  private static String[][] grid = null;

  public static void main(String[] args) {

    //hide cursor
    System.out.println("\033[?25l");

    //init grid
    grid = new String[SCREENY][SCREENX];

    resetGrid();

    Vec3[] vertices = {
      new Vec3(1.0,0.5,0.5),
      new Vec3(-1.0,0.5,0.5),
      new Vec3(1.0,-0.5,0.5),
      new Vec3(-1.0,-0.5,0.5),
      new Vec3(1.0,0.5,-0.5),
      new Vec3(-1.0,0.5,-0.5),
      new Vec3(1.0,-0.5,-0.5),
      new Vec3(-1.0,-0.5,-0.5)
    };

    double dz = 1.0;
    double dTheta = 0.0;
    while(true) {

      dz+=0.0005;
      dTheta+=0.01;

      clearScreen();

      resetGrid();


      for (Vec3 v : vertices) {
        addPoint(screen(project(updateZ(rotatXZ(v, dTheta),dz))));
      }

      drawScreen();

      wait(1);
    }

  }

  public static void addPoint(Vec2 v) {
    grid[(int)Math.round(v.getY())][(int)Math.round(v.getX())] = "##";
  }


  public static Vec2 screen(Vec2 v) {
    return new Vec2((v.getX()+1)/2*(SCREENX-1), (1-(v.getY()+1)/2)*(SCREENY-1));
  }

  public static Vec2 project(Vec3 v) {
    return new Vec2(v.getX()/(v.getZ()+1), v.getY()/(v.getZ()+1));
  }

  public static void clearScreen() {
    System.out.print("\u001b[H");
  }
  
  public static void resetGrid() {
    for (int i = 0; i < SCREENY; i++) {
      for (int j = 0; j < SCREENX; j++) {
        grid[i][j] = "..";
      }
    }
  }

  public static void drawScreen() {
    clearScreen();

    for (int i = 0; i < SCREENY; i++) {
      System.out.println();
      for (int j = 0; j < SCREENX; j++) {
        System.out.print(grid[i][j]);
      }
    }

    System.out.println();
  }

  public static Vec3 updateZ(Vec3 v, double dz) {
    return new Vec3(v.getX(), v.getY(), v.getZ() + dz);
  }

  public static Vec3 rotatXZ(Vec3 v, double theta) {
    return new Vec3(
        v.getX()*Math.cos(theta) - v.getZ()*Math.sin(theta), 
        v.getY(),
        v.getX()*Math.sin(theta) + v.getZ() * Math.cos(theta)
        );
  }

  public static void wait(int ms) {
    try {
      Thread.sleep(ms);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }



}
