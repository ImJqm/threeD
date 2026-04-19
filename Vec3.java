public class Vec3 {
  private double x;
  private double y;
  private double z;

  public Vec3() {
    x = 0;
    y = 0;
    z = 0;
  }

  public Vec3(double x, double y, double z) {
    this.x = x;
    this.y = y;
    this.z = z;
  }

  public Vec2 get2D() {
    return new Vec2(this.getX(), this.getY());
  }

  public void setX(double x) {
    this.x = x;
  }

  public void setY(double y) {
    this.y = y;
  }

  public void setZ(double z) {
    this.z = z;
  }

  public double getX() {
    return this.x;
  }

  public double getY() {
    return this.y;
  }

  public double getZ() {
    return this.z;
  }

  public String toString() {
    return ("[" + this.x + "," + this.y + "," + this.z + "]");
  }

  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }

    if (obj == null || this.getClass() != obj.getClass()) {
      return false;
    }

    Vec3 vec3 = (Vec3) obj;

    return (x == vec3.getX() && y == vec3.getY() && z == vec3.getZ());
  }

}
