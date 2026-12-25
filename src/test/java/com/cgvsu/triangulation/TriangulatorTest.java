package com.cgvsu.triangulation;

import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

public class TriangulatorTest {

    private Polygon makePolygon(Integer... vertices) {
        Polygon p = new Polygon();
        p.setVertexIndices(new ArrayList<>(Arrays.asList(vertices)));
        return p;
    }

    @Test
    void testTriangleRemainsUnchanged() {
        Model model = new Model();
        model.polygons.add(makePolygon(0, 1, 2));

        TriangulatedModel result = Triangulator.triangulate(model);

        assertEquals(1, result.polygons.size());
        assertEquals(Arrays.asList(0, 1, 2), result.polygons.get(0).getVertexIndices());
    }

    @Test
    void testQuadSplitIntoTwoTriangles() {
        Model model = new Model();
        model.polygons.add(makePolygon(0, 1, 2, 3));

        TriangulatedModel result = Triangulator.triangulate(model);

        assertEquals(2, result.polygons.size());
        assertEquals(Arrays.asList(0, 1, 2), result.polygons.get(0).getVertexIndices());
        assertEquals(Arrays.asList(0, 2, 3), result.polygons.get(1).getVertexIndices());
    }

    @Test
    void testPentagonPreservesTexturesAndNormals() {
        Model model = new Model();
        Polygon pentagon = makePolygon(0, 1, 2, 3, 4);
        pentagon.setTextureVertexIndices(new ArrayList<>(Arrays.asList(10, 11, 12, 13, 14)));
        pentagon.setNormalIndices(new ArrayList<>(Arrays.asList(20, 21, 22, 23, 24)));
        model.polygons.add(pentagon);

        TriangulatedModel result = Triangulator.triangulate(model);

        assertEquals(3, result.polygons.size());
        assertEquals(Arrays.asList(10, 12, 13), result.polygons.get(1).getTextureVertexIndices());
        assertEquals(Arrays.asList(20, 23, 24), result.polygons.get(2).getNormalIndices());
    }

    @Test
    void testEmptyModelReturnsEmptyPolygons() {
        Model model = new Model();
        TriangulatedModel result = Triangulator.triangulate(model);
        assertTrue(result.polygons.isEmpty());
    }

    @Test
    void testPolygonWithLessThanThreeVerticesThrows() {
        Model model = new Model();
        Polygon invalid = new Polygon();
        invalid.getVertexIndices().add(0);
        invalid.getVertexIndices().add(1);
        model.polygons.add(invalid);
        assertThrows(IllegalArgumentException.class, () -> Triangulator.triangulate(model));
    }

    @Test
    void testNullModelThrows() {
        assertThrows(IllegalArgumentException.class, () -> Triangulator.triangulate(null));
    }

    @Test
    void testNullStrategyThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Triangulator(null));
    }

    @Test
    void testCustomStrategyUsedPolymorphically() {
        AtomicInteger calls = new AtomicInteger(0);
        TriangulationStrategy customStrategy = polygon -> {
            calls.incrementAndGet();
            return Collections.singletonList(polygon);
        };

        Model model = new Model();
        model.polygons.add(makePolygon(0, 1, 2, 3));
        model.polygons.add(makePolygon(4, 5, 6));

        Triangulator triangulator = new Triangulator(customStrategy);
        TriangulatedModel result = triangulator.process(model);

        assertEquals(2, calls.get());
        assertEquals(2, result.polygons.size());
    }
}
