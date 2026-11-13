package chuckchock_backend.common.geo;

import java.util.ArrayList;
import java.util.List;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.geom.PrecisionModel;

public final class GeoUtils {
    private static final GeometryFactory FACTORY = new GeometryFactory(new PrecisionModel(), 4326);

    private GeoUtils() {}

    public static Point point(double lat, double lng) {
        return FACTORY.createPoint(new Coordinate(lng, lat));
    }

    public static Polygon polygon(List<double[]> puntosLatLng) {
        List<Coordinate> coords = new ArrayList<>();
        for (double[] p : puntosLatLng) {
            coords.add(new Coordinate(p[1], p[0]));
        }
        if (!coords.get(0).equals2D(coords.get(coords.size() - 1))) {
            coords.add(new Coordinate(coords.get(0)));
        }
        return FACTORY.createPolygon(coords.toArray(new Coordinate[0]));
    }
}
