package com.cgvsu.triangulation;

import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import java.util.ArrayList;
import java.util.Arrays;

public class Triangulator {

    public static TriangulatedModel triangulate(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        ArrayList<Polygon> resultPolygons = new ArrayList<>();

        for (Polygon polygon : model.polygons) {
            ArrayList<Integer> vIdx = polygon.getVertexIndices();
            if (vIdx == null || vIdx.size() < 3) {
                throw new IllegalArgumentException(
                        "Polygon must have at least 3 vertices, found: " + (vIdx == null ? 0 : vIdx.size())
                );
            }

            if (vIdx.size() == 3) {
                resultPolygons.add(copyPolygon(polygon));
                continue;
            }

            ArrayList<Integer> vtIdx = polygon.getTextureVertexIndices();
            ArrayList<Integer> vnIdx = polygon.getNormalIndices();
            boolean hasTextures = vtIdx != null && vtIdx.size() == vIdx.size();
            boolean hasNormals = vnIdx != null && vnIdx.size() == vIdx.size();

            for (int i = 1; i < vIdx.size() - 1; i++) {
                Polygon triangle = new Polygon();
                triangle.setVertexIndices(new ArrayList<>(Arrays.asList(
                        vIdx.get(0), vIdx.get(i), vIdx.get(i + 1)
                )));

                if (hasTextures) {
                    triangle.setTextureVertexIndices(new ArrayList<>(Arrays.asList(
                            vtIdx.get(0), vtIdx.get(i), vtIdx.get(i + 1)
                    )));
                }
                if (hasNormals) {
                    triangle.setNormalIndices(new ArrayList<>(Arrays.asList(
                            vnIdx.get(0), vnIdx.get(i), vnIdx.get(i + 1)
                    )));
                }

                resultPolygons.add(triangle);
            }
        }

        return new TriangulatedModel(model, resultPolygons);
    }

    private static Polygon copyPolygon(Polygon source) {
        Polygon copy = new Polygon();
        copy.setVertexIndices(new ArrayList<>(source.getVertexIndices()));
        if (source.getTextureVertexIndices() != null && source.getTextureVertexIndices().size() >= 3) {
            copy.setTextureVertexIndices(new ArrayList<>(source.getTextureVertexIndices()));
        }
        if (source.getNormalIndices() != null && source.getNormalIndices().size() >= 3) {
            copy.setNormalIndices(new ArrayList<>(source.getNormalIndices()));
        }
        return copy;
    }
}