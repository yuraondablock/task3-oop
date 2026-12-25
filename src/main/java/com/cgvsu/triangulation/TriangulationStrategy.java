package com.cgvsu.triangulation;

import com.cgvsu.model.Polygon;
import java.util.List;

public interface TriangulationStrategy {
    List<Polygon> triangulate(Polygon polygon);
}
