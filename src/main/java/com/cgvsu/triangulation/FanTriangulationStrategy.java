package com.cgvsu.triangulation;

import com.cgvsu.model.Polygon;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FanTriangulationStrategy implements TriangulationStrategy {

    @Override
    public List<Polygon> triangulate(Polygon polygon) {
        if (polygon == null) {
            throw new IllegalArgumentException("Polygon cannot be null");
        }

        ArrayList<Integer> vIdx = polygon.getVertexIndices();
        if (vIdx == null || vIdx.size() < 3) {
            throw new IllegalArgumentException(
                    "Polygon must have at least 3 vertices, found: " + (vIdx == null ? 0 : vIdx.size())
            );
        }

        List<Polygon> result = new ArrayList<>();
        if (vIdx.size() == 3) {
            result.add(copyPolygon(polygon));
            return result;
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

            result.add(triangle);
        }

        return result;
    }

    private Polygon copyPolygon(Polygon source) {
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
