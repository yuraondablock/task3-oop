package com.cgvsu.triangulation;

import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import java.util.ArrayList;

public class TriangulatedModel extends Model {

    public TriangulatedModel(Model sourceModel, ArrayList<Polygon> triangulatedPolygons) {
        this.vertices = new ArrayList<>(sourceModel.vertices);
        this.textureVertices = new ArrayList<>(sourceModel.textureVertices);
        this.normals = new ArrayList<>(sourceModel.normals);
        this.polygons = new ArrayList<>(triangulatedPolygons);
    }
}
