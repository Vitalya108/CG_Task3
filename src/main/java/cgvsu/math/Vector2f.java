package cgvsu.math;

import java.util.ArrayList;

// Это заготовка для собственной библиотеки для работы с линейной алгеброй
public class Vector2f implements Vector {

    protected static class VectorConstructorException extends RuntimeException {
        public VectorConstructorException(String str) {
            super(str);
        }
    }

    public Vector2f(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public Vector2f() {}

    public Vector2f(ArrayList<Float> lst) {
        if (lst.size() != 2) {
            throw new VectorConstructorException("Vector2f Must contain 2 coordinates");
        }
        this.x = lst.getFirst();
        this.y = lst.getLast();
    }

    float x, y;
}
