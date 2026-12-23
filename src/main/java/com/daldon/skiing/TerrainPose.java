package com.daldon.skiing;
/** Pure contact-plane math, useful for regression tests outside Minecraft. */
public final class TerrainPose {
    public record Pose(float pitch,float roll,float height){}
    public static float clamp(float a,float lo,float hi){return Math.max(lo,Math.min(hi,a));}
    public static Pose solve(double fl,double fr,double rl,double rr,double frontRear,double frontWidth,double rearWidth){
        double f=(fl+fr)*0.5,r=(rl+rr)*0.5;
        double cross=0.5*((fr-fl)/frontWidth+(rr-rl)/rearWidth);
        float pitch=clamp((float)Math.toDegrees(Math.atan2(f-r,frontRear)),-30,30);
        float roll=clamp((float)Math.toDegrees(Math.atan(cross)),-22,22);
        double lo=Math.min(Math.min(fl,fr),Math.min(rl,rr));
        double hi=Math.max(Math.max(fl,fr),Math.max(rl,rr));
        return new Pose(pitch,roll,clamp((float)((lo+hi)*0.5),-.40F,.42F));
    }
    /** Reduce sensitivity to small, irregular snow layers but retain actual hills. */
    public static Pose snowSupport(double fl,double fr,double rl,double rr,double frontRear,double frontWidth,double rearWidth){
        Pose raw=solve(fl,fr,rl,rr,frontRear,frontWidth,rearWidth);
        double lo=Math.min(Math.min(fl,fr),Math.min(rl,rr)),hi=Math.max(Math.max(fl,fr),Math.max(rl,rr));
        if(hi-lo>.72)return raw;
        float pitch=raw.pitch*.28f,roll=raw.roll*.24f;
        double slope=Math.tan(Math.toRadians(pitch)),cross=Math.tan(Math.toRadians(roll));
        double f=frontRear/2,r=-f;
        // Chassis clearance must cover every visible snow surface, not their mean.
        double required=Math.max(Math.max(fl-f*slope+frontWidth/2*cross,fr-f*slope-frontWidth/2*cross),
            Math.max(rl-r*slope+rearWidth/2*cross,rr-r*slope-rearWidth/2*cross));
        return new Pose(pitch,roll,clamp((float)required+.025f,-.40f,.85f));
    }
    public static float snowOffset(float previous,double previousBase,double newBase,float target){
        float relative=(float)(previousBase+previous-newBase);
        return clamp(Math.max(target-.025f,approach(relative,target,relative>target?.065f:.15f)),-.65f,.85f);
    }
    public static final double MAX_STEP_DOWN=1.02;
    public static boolean isStepDown(double distance){
        return Double.isFinite(distance)&&distance>=0&&distance<=MAX_STEP_DOWN;
    }
    public static float smoothOffset(float previous,double previousBase,double newBase,float target,float step){
        float relative=(float)(previousBase+previous-newBase);
        return clamp(approach(relative,target,step),-.65F,.85F);
    }
    public static float approach(float a,float b,float step){return a<b?Math.min(b,a+step):Math.max(b,a-step);}
}


