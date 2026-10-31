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
        validateListSize(lst, 2);
        this.x = lst.getFirst();
        this.y = lst.getLast();
    }

    @Override
    public void setCoordinatesFromList(ArrayList<Float> lst) {  // ХЗ КАК СДЕЛАТЬ ПРАВИЛЬНО
        validateListSize(lst, 2);
        this.x = lst.get(0);
        this.y = lst.get(1);
    }

    float x, y;

    @Override
    public String toString() {
        return String.format("x = %f, y = %f", x, y);
    }

    protected void validateListSize(ArrayList<Float> lst, int expectedSize) {
        if (lst == null) {
            throw new VectorConstructorException("List cannot be null");
        }
        if (lst.size() != expectedSize) {
            throw new VectorConstructorException("Vector must contain " + expectedSize + " coordinates");
        }
    }
}
