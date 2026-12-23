package com.daldon.skiing;

/** Geometry of the upright cabin under an inclined cable. Coordinates are blocks. */
public final class CabinClearance {
    private CabinClearance() {}
    // The gondola is 2.5 by 2.5 blocks. Its diagonal also covers rotated doors.
    public static final double ROOF_RADIUS = 1.80;
    public static final double ROOF_HEIGHT = 2.835;
    public static final double CABLE_MARGIN = .15;

    /** Lowest cable height whose horizontal projection overlaps the cabin footprint. */
    public static double lowestHeight(double cx, double cz, double ax, double ay, double az,
                                      double bx, double by, double bz) {
        double dx=bx-ax, dz=bz-az, x=ax-cx, z=az-cz;
        double a=dx*dx+dz*dz, c=x*x+z*z-ROOF_RADIUS*ROOF_RADIUS;
        if(a<1e-10) return c<=0?Math.min(ay,by):Double.POSITIVE_INFINITY;
        double dot=x*dx+z*dz, discriminant=dot*dot-a*c;
        if(discriminant<0) return Double.POSITIVE_INFINITY;
        double root=Math.sqrt(discriminant);
        double lo=Math.max(0,(-dot-root)/a), hi=Math.min(1,(-dot+root)/a);
        if(lo>hi) return Double.POSITIVE_INFINITY;
        return ay+(by-ay)*(by>=ay?lo:hi);
    }
    public static double extraHang(double anchorHeight,double lowestHeight,double normalHang){
        if(!Double.isFinite(lowestHeight))return 0;
        return Math.max(0,anchorHeight-lowestHeight+ROOF_HEIGHT+CABLE_MARGIN-normalHang);
    }
}
