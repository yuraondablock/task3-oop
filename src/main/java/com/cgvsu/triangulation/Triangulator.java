package com.cgvsu.triangulation;

import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import java.util.ArrayList;

public class Triangulator {

    private final TriangulationStrategy strategy;

    public Triangulator(TriangulationStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }
        this.strategy = strategy;
    }

    public Triangulator() {
        this(new FanTriangulationStrategy());
    }

    public TriangulatedModel process(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        ArrayList<Polygon> resultPolygons = new ArrayList<>();
        for (Polygon polygon : model.polygons) {
            resultPolygons.addAll(strategy.triangulate(polygon));
        }

        return new TriangulatedModel(model, resultPolygons);
    }

    public static TriangulatedModel triangulate(Model model) {
        return new Triangulator().process(model);
    }
}
