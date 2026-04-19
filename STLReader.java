import java.io.File;
import java.io.IOException;
import java.util.Scanner;
import java.util.ArrayList;


//ascii only for now
public class STLReader {

  private ArrayList<Vec3> vertices = new ArrayList<Vec3>();
  private ArrayList<Vec3> normals = new ArrayList<Vec3>();
  private ArrayList<Vec3[]> faces = new ArrayList<Vec3[]>();

  private double minX = 0;
  private double maxX = 0;
  private double minY = 0;
  private double maxY = 0;
  private double maxZ = 0;
  private double minZ = 0;

  private double maxHalf = 0.0;

  private boolean vertexing = false;


  public void readFile(File file) throws IOException {

    Scanner input = new Scanner(file);
    while(input.hasNextLine()) {
      String line = input.nextLine();
      Scanner lineReader = new Scanner(line);
      if (lineReader.hasNext() && !vertexing) {
        switch (lineReader.next()) {
          case "solid":
            String name = lineReader.next();
            System.out.println(name);
            break;
          case "facet":
            lineReader.next();
            Vec3 normal = new Vec3(Double.valueOf(lineReader.next()), Double.valueOf(lineReader.next()), Double.valueOf(lineReader.next()));
            normals.add(normal);
            System.out.println(normal);
            break;
          case "outer":
            System.out.println("we got an outer");
            vertexing = true;
            break;
          case "endloop":
            System.out.println("endloop");
            break;
          case "endfacet":
            System.out.println("endfacet");
            break;
          case "endsolid":
            System.out.println("We are done!");
            input.close();
            lineReader.close();
            return;
          default:
            System.out.println("Nah ts not a solid bruh");
        }
      } else if (lineReader.hasNext() && vertexing) {
        for (int i = 0; i<3; i++) {
          while (lineReader.hasNext()) {
            lineReader.next();
            Vec3 vertex = new Vec3(Double.valueOf(lineReader.next()), Double.valueOf(lineReader.next()), Double.valueOf(lineReader.next()));
            System.out.println(vertex);
            vertices.add(vertex);
          }
          if (i<2) {
            line = input.nextLine();
            lineReader = new Scanner(line);
          }
        }
        vertexing = false;
      }
    }

  }

  public void initFaces() {
    if (vertices.size()%3!=0) {
      System.out.println("Error compiling Faces. Are you sure you are using triangles? ");
    }

    for (int i = 0; i<vertices.size();i+=3) {
      faces.add(new Vec3[]{vertices.get(i),vertices.get(i+1),vertices.get(i+2)});
    }

    for (Vec3[] vecs : faces) {
      for (Vec3 vec : vecs) {
        System.out.println(vec);
      }

      System.out.println("-----------------------------------");
    }

  }

  public Vec3[] getVertices() {
    Vec3[] returnedArr = new Vec3[vertices.size()];
    for (int i = 0; i<vertices.size(); i++) {
      returnedArr[i] = vertices.get(i);
    }
    return returnedArr;

  }

  public Vec3[][] getFaces() {
    if (faces.size() == 0) {
      System.out.println("Error getting faces, please init faces first");
      return null;
    }
    Vec3[][] returnedArr = new Vec3[faces.size()][3];
    for (int i = 0; i<faces.size(); i++) {
      returnedArr[i] = faces.get(i);
    }
    return returnedArr;
  }

  public Vec3 getCenter() {
    double sumX = 0.0;
    double sumY = 0.0;
    double sumZ = 0.0;
    for (int i = 0; i<vertices.size();i++) {
      sumX+=vertices.get(i).getX();
      sumY+=vertices.get(i).getY();
      sumZ+=vertices.get(i).getZ();
    }
    return new Vec3(sumX/((double)vertices.size()),sumY/((double)vertices.size()), sumZ/((double)vertices.size()));
  }

  public void normalize() {
    Vec3 center = getCenter();

    for (int i = 0; i<vertices.size(); i++) {
      minX = (vertices.get(i).getX() < minX ? vertices.get(i).getX() : minX);
      maxX = (vertices.get(i).getX() > minX ? vertices.get(i).getX() : maxX);

      minY = (vertices.get(i).getY() < minY ? vertices.get(i).getY() : minY);
      maxY = (vertices.get(i).getY() > minY ? vertices.get(i).getY() : maxY);

      minZ = (vertices.get(i).getZ() < minZ ? vertices.get(i).getZ() : minZ);
      maxZ = (vertices.get(i).getZ() > minZ ? vertices.get(i).getZ() : maxZ);
    }

    double halfX = (maxX - minX) / 2.0;
    double halfY = (maxY - minY) / 2.0;
    double halfZ = (maxZ - minZ) / 2.0;

    maxHalf = Math.max(halfX, Math.max(halfY, halfZ));

    for (int i = 0; i<vertices.size();i++) {
      vertices.set(i, new Vec3((vertices.get(i).getX() - center.getX())/maxHalf, (vertices.get(i).getY() - center.getY())/maxHalf, (vertices.get(i).getZ() - center.getZ())/maxHalf ));
    }
  }




  
}
