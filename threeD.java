import java.io.IOException;
import java.io.File;
import java.util.Scanner;

public class threeD {

  private static int SCREENX = 0;
  private static int SCREENY = 0;

  private static int[] dimensions = null;

  private static final boolean square = false;

  private static final boolean moveZ = false;
  private static final boolean moveTheta = true;

  private static final boolean rotXZ = true;
  private static final boolean rotYZ = false;
  private static final boolean rotXY = false;


  private static final double zInc = 0.0005;
  private static final double XZInc = -0.02;
  private static final double YZInc = -0.005;
  private static final double XYInc = 0.01;

  private static final double zNaught = 1.5;
  private static final double XZNaught = 2.0;
  private static final double YZNaught = 0.0;
  private static final double XYNaught = 0.0;

  private static int count = 0;

  private static final String vertice = "##";
  private static final String line = "--";

  private static String[][] grid = null;

  //Here you can define an arbitary pivot point
  //It defaults to the average verticie of the object
  private static Vec3 center;

  public static void main(String[] args) throws IOException {

    //hide cursor
    System.out.println("\033[?25l");

    dimensions = getDimensions();

    SCREENX = dimensions[1]/2 ;
    SCREENY = dimensions[0] -2;
    //SCREENX = 43;
    //SCREENY = 37;

    //init grid
    grid = new String[SCREENY][SCREENX];

    System.out.println(dimensions[0]);
    System.out.println(dimensions[1]);

    resetGrid();

    //Vec3[] vertices = {
    //  new Vec3(2.0,2.0,4.0),
    //  new Vec3(-2.0,2.0,4.0),
    //  new Vec3(-2.0,-2.0,4.0),
    //  new Vec3(2.0,-2.0,4.0),
    //  new Vec3(2.0,2.0,0.0),
    //  new Vec3(-2.0,2.0,0.0),
    //  new Vec3(-2.0,-2.0,0.0),
    //  new Vec3(2.0,-2.0,0.0)
    //};


    //Vec3[][] faces = {
    //  {vertices[0],vertices[1],vertices[2],vertices[3]},
    //  {vertices[4],vertices[5],vertices[6],vertices[7]},
    //  {vertices[0],vertices[4]},
    //  {vertices[1],vertices[5]},
    //  {vertices[2],vertices[6]},
    //  {vertices[3],vertices[7]},
    //};

    double dz = zNaught;
    double dXZ = XZNaught;
    double dYZ = YZNaught;
    double dXY = XYNaught;

    resetGrid();
    clearScreen();

    STLReader reader = new STLReader();
    reader.readFile(new File("tux.stl"));
    reader.normalize();
    reader.initFaces();

    Vec3[] vertices = reader.getVertices();

    Vec3[][] faces = reader.getFaces();

    double sumX = 0.0;
    double sumY = 0.0;
    double sumZ = 0.0;
    for (int i = 0; i<vertices.length;i++) {
      sumX+=vertices[i].getX();
      sumY+=vertices[i].getY();
      sumZ+=vertices[i].getZ();
    }
    center = new Vec3(sumX/((double)vertices.length),sumY/((double)vertices.length), sumZ/((double)vertices.length));



    while(true) {

      if (moveZ) {
        dz+=zInc;
      }

      if (rotXZ) {
        dXZ += XZInc;
      }

      if (rotYZ) {
        dYZ += YZInc;
      }

      if (rotXY) {
        dXY += XYInc;
      }

      clearScreen();

      resetGrid();

      for (int i =0; i<faces.length; i++) {
        for (int j = 0; j< faces[i].length; j++) {
          drawLine(screen(project(updateZ(rotateXZ(rotateXY(rotateYZ(faces[i][j], dYZ), dXY),dXZ),dz))), screen(project(updateZ(rotateXZ(rotateXY(rotateYZ(faces[i][(j+1)%faces[i].length], dYZ), dXY),dXZ),dz))));
        }
      }


      for (Vec3 v : vertices) {
        addPoint(screen(project(updateZ(rotateXZ(rotateXY(rotateYZ(v, dYZ), dXY), dXZ),dz))), vertice);
      }


  
      drawScreen();

      wait(1);

      count++;

    }

  }

  public static void addPoint(Vec2 v, String s) {
    if (v == null) {
      return;
    }
    int x = (int)Math.round(v.getX());
    int y = (int)Math.round(v.getY());
    if ((x>=0 && x<SCREENX) && (y>=0 && y<SCREENY)) {
      grid[y][x] = s;
    }
  }


  public static Vec2 screen(Vec2 v) {
    if (v==null) {
      return null;
    }
    return new Vec2(
        (v.getX()+1)/2*(SCREENX-1), 
        (1-(v.getY()+1)/2)*(SCREENY-1)
        );
  }

  public static Vec2 project(Vec3 v) {
    if (v.getZ() + 1 <= 0) return null;
    return new Vec2(v.getX()/(v.getZ()+1), v.getY()/(v.getZ()+1));
  }

  public static void drawLine(Vec2 v1, Vec2 v2) {
    if (v1 == null || v2 == null) {
      return;
    }
    double precision = 2.0/(((double)SCREENX + (double)SCREENY)/2.0);
    double dx = v2.getX() - v1.getX();
    double dy = v2.getY() - v1.getY();
    double distance = Math.sqrt(
        Math.pow(v2.getX()-v1.getX(),2)
        + Math.pow(v2.getY()-v1.getY(),2)
        );
    int subdivisions = (int)(distance/precision);
    double[] X = new double[subdivisions];
    double[] Y = new double[subdivisions];
    //System.out.println(subdivisions);
    //System.out.println(precision);
    for (int i = 0; i<subdivisions; i++) {
      X[i] = v1.getX() + (double)i * (dx/((double)subdivisions));
    }
    for (int i = 0; i<subdivisions; i++) {
      Y[i] = v1.getY() + (double)i * (dy/((double)subdivisions));
    }
    //for (double d : X) {
    //  System.out.println(d);
    //}
    //for (double d : Y) {
    //  System.out.println(d);
    //}
    for (int i = 0; i<subdivisions; i++) {
      //System.out.println(X[i] + "," + Y[i]);
      addPoint(new Vec2(X[i],Y[i]), line);
    }
  }

  public static void clearScreen() {
    System.out.print("\u001b[H");
  }
  
  public static void resetGrid() throws IOException {

    if (count % 100 == 0) {
      dimensions = getDimensions();

      if (square) {
        int min = Math.min(Math.abs(dimensions[1]/2), Math.abs(dimensions[0] -2));
        SCREENX = min;
        SCREENY = min;
      } else {
        SCREENX = Math.abs(dimensions[1]/2 );
        SCREENY = Math.abs(dimensions[0] -2);
      }
      grid = null;
      grid = new String[SCREENY][SCREENX];
    }

    for (int i = 0; i < SCREENY; i++) {
      for (int j = 0; j < SCREENX; j++) {
        grid[i][j] = "  ";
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

  public static Vec3 rotateXZ(Vec3 v, double theta) {
    //rotates around the y axis
    if (rotXZ) {
      double a = center.getX();
      double b = center.getY();
      double c = center.getZ();

      double x = v.getX();
      double y = v.getY();
      double z = v.getZ();

      double cos = Math.cos(theta);
      double sin = Math.sin(theta);

      return new Vec3(
          (x-a)*cos + (z-c)*sin + a,
          y,
          (a-x)*sin + (z-c)*cos + c
          );

    } else {
      return v;
    }
  }

  public static Vec3 rotateXY(Vec3 v, double theta) {
    //Z-Axis rotation
    if (rotXY) {
      double a = center.getX();
      double b = center.getY();
      double c = center.getZ();

      double x = v.getX();
      double y = v.getY();
      double z = v.getZ();

      double cos = Math.cos(theta);
      double sin = Math.sin(theta);

      return new Vec3(
          (x-a)*cos + (b-y)*sin + a,
          (x-a)*sin + (y-b)*cos + b,
          z
          );
    } else {
      return v;
    }
  }

  public static Vec3 rotateYZ(Vec3 v, double theta) {
    // x axis rotation
    if (rotYZ) {
      double a = center.getX();
      double b = center.getY();
      double c = center.getZ();

      double x = v.getX();
      double y = v.getY();
      double z = v.getZ();

      double cos = Math.cos(theta);
      double sin = Math.sin(theta);

      return new Vec3(
          x,
          (y-b)*cos + (c-z)*sin + b,
          (y-b)*sin + (z-c)*cos + c
          );
    } else {
      return v;
    }

  }

  public static void wait(int ms) {
    try {
      Thread.sleep(ms);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  public static int[] getDimensions() throws IOException {
    Process process = Runtime.getRuntime().exec(new String[]{"sh", "-c", "stty size </dev/tty"});
    String output = new String(process.getInputStream().readAllBytes()).trim();
    // output is "rows cols", e.g. "40 220"
    String[] parts = output.split(" ");
    int rows = Integer.parseInt(parts[0]);
    int columns = Integer.parseInt(parts[1]);
    return new int[] {rows, columns};
  }

}
