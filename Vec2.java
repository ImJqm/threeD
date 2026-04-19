public class Vec2 {
  private double x;
  private double y;

  public Vec2() {
    x = 0;
    y = 0;
  }

  public Vec2(double x, double y) {
    this.x = x;
    this.y = y;
  }

  public void setX(double x) {
    this.x = x;
  }

  public void setY(double y) {
    this.y = y;
  }

  public double getX() {
    return this.x;
  }

  public double getY() {
    return this.y;
  }

  public String toString() {
    return ("[" + this.x + "," + this.y + "]");
  }

  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }

    if (obj == null || this.getClass() != obj.getClass()) {
      return false;
    }

    Vec2 vec2 = (Vec2) obj;

    return (x == vec2.getX() && y == vec2.getY());
  }

}
