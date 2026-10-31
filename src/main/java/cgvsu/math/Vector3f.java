package cgvsu.math;

import java.util.ArrayList;

// Это заготовка для собственной библиотеки для работы с линейной алгеброй
public class Vector3f extends Vector2f {

    public Vector3f(float x, float y, float z) {
        super(x, y);
        this.z = z;
    }

    public Vector3f() {super();}

    public Vector3f(ArrayList<Float> lst) {
        super();
        validateListSize(lst, 3);
        this.x = lst.get(0);
        this.y = lst.get(1);
        this.z = lst.get(2);
    }

    public boolean equals(Vector3f other) {
        // todo: желательно, чтобы это была глобальная константа
        final float eps = 1e-7f;
        return Math.abs(x - other.x) < eps && Math.abs(y - other.y) < eps && Math.abs(z - other.z) < eps;
    }

    @Override
    public void setCoordinatesFromList(ArrayList<Float> lst) {
        validateListSize(lst, 3);
        this.x = lst.get(0);
        this.y = lst.get(1);
        this.z = lst.get(2);
    }

    float z;

    @Override
    public String toString() {
        return super.toString() + String.format(", z = %f", z);
    }
}
