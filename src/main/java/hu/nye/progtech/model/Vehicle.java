package hu.nye.progtech.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Vehicle {
    private final String id;
    private final Orientation orientation;
    private final int length;
    private final Coordinate head;
    private final boolean heroA;
    private final boolean heroB;

    public Vehicle(
            final String id,
            final Orientation orientation,
            final int length,
            final Coordinate head,
            final boolean heroA,
            final boolean heroB
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.orientation = Objects.requireNonNull(orientation, "orientation must not be null");
        this.head = Objects.requireNonNull(head, "head must not be null");
        if (id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (length <= 0) {
            throw new IllegalArgumentException("length must be positive");
        }
        if (heroA && heroB) {
            throw new IllegalArgumentException("A vehicle cannot be both heroA and heroB");
        }
        this.length = length;
        this.heroA = heroA;
        this.heroB = heroB;
    }

    public String getId() {
        return id;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public int getLength() {
        return length;
    }

    public Coordinate getHead() {
        return head;
    }

    public boolean isHeroA() {
        return heroA;
    }

    public boolean isHeroB() {
        return heroB;
    }

    public List<Coordinate> getOccupiedCells() {
        final List<Coordinate> cells = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                cells.add(new Coordinate(head.row(), head.col() + i));
            } else {
                cells.add(new Coordinate(head.row() + i, head.col()));
            }
        }
        return Collections.unmodifiableList(cells);
    }

    public Vehicle withHead(final Coordinate newHead) {
        return new Vehicle(id, orientation, length, newHead, heroA, heroB);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vehicle other)) {
            return false;
        }
        return length == other.length
                && heroA == other.heroA
                && heroB == other.heroB
                && id.equals(other.id)
                && orientation == other.orientation
                && head.equals(other.head);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, orientation, length, head, heroA, heroB);
    }

    @Override
    public String toString() {
        return "Vehicle{"
                + "id='" + id + '\''
                + ", orientation=" + orientation
                + ", length=" + length
                + ", head=" + head
                + ", heroA=" + heroA
                + ", heroB=" + heroB
                + '}';
    }
}
