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
        if (lst.size() != 3) {
            throw new VectorConstructorException("Vector3f Must contain 3 coordinates");
        }
        this.z = lst.get(2);
    }

    public boolean equals(Vector3f other) {
        // todo: желательно, чтобы это была глобальная константа
        final float eps = 1e-7f;
        return Math.abs(x - other.x) < eps && Math.abs(y - other.y) < eps && Math.abs(z - other.z) < eps;
    }

    float z;
}
