package com.daldon.skiing.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;

/** Original three-seat detachable-style alpine chair. All dimensions below
 * are render-only: seat heights, passenger positions and route logic stay as before. */
final class ChairVisual {
    private static final int[] STEEL={151,163,169}, EDGE={187,195,198}, DARK={73,85,91},
        BOLT={207,214,214},
        ROLLER_STEEL={52,61,65}, BRASS={177,151,99};

    static void draw(PoseStack pose,MultiBufferSource buffers,int light,double travel,float pitch){
        VertexConsumer v=buffers.getBuffer(RenderType.entityCutoutNoCull(new net.minecraft.resources.ResourceLocation(com.daldon.skiing.Skiing.ID,"textures/entity/chair_metal.png")));
        var p=pose.last();

        // Galvanised chassis: a shallow seat pan with a rolled lip, two rails and
        // diagonal seat supports. Preserve the existing passenger seat height.
        box(v,p,-1.15,.42,-.39,1.15,.52,.37,DARK,light);
        box(v,p,-1.125,.515,-.365,1.125,.55,.345,STEEL,light);
        box(v,p,-1.165,.465,.335,1.165,.57,.415,EDGE,light);
        box(v,p,-1.16,.445,-.435,1.16,.535,-.36,EDGE,light);
        for(int side:new int[]{-1,1}){
            double x=side*1.10;
            beam(v,p,x,.41,-.37,x,.41,.35,.035,STEEL,light);
            beam(v,p,x,.41,.3,x,.83,-.35,.035,DARK,light);
            beam(v,p,x,.47,-.35,x,1.42,-.35,.045,STEEL,light);
            // Side cheek plate and pivot hardware.
            box(v,p,x-.068,.69,-.39,x+.068,.91,-.26,DARK,light);
            cylinder(v,p,x-.081,x+.081,.80,-.31,.054,BOLT,light);
            // Safety-rest hinge and arm follow the outside of the riders.
            beam(v,p,x,.80,-.31,x,.94,.46,.033,STEEL,light);
            beam(v,p,x,.94,.46,x,1.0,.53,.033,EDGE,light);
            beam(v,p,x,.94,.48,x,.25,.72,.027,DARK,light);
        }

        // Three bare galvanized seats with steel slats and rounded metal edges.
        for(int i=-1;i<=1;i++){
            double x=i*.72;
            box(v,p,x-.337,.55,-.34,x+.337,.60,.33,DARK,light);
            for(int j=0;j<4;j++){
                double z=-.32+j*.163;
                box(v,p,x-.325,.60,z,x+.325,.635,z+.141,STEEL,light);
                // One painted slat, not two coplanar edge meshes.
            }
            box(v,p,x-.315,.64,-.39,x+.315,.73,-.28,DARK,light);
            for(int j=0;j<4;j++){
                double y=.74+j*.102;
                box(v,p,x-.32,y,-.398,x+.32,y+.081,-.285,STEEL,light);
                // The edge is lit by the face normal.
            }
            box(v,p,x-.306,1.145,-.398,x+.306,1.18,-.29,EDGE,light);
        }
        beam(v,p,-1.10,1.17,-.37,1.10,1.17,-.37,.038,STEEL,light);
        beam(v,p,-1.10,1.42,-.35,1.10,1.42,-.35,.045,STEEL,light);
        beam(v,p,-1.10,1.00,.53,1.10,1.00,.53,.037,EDGE,light);
        // Metal restraint bar and low ski footrest, fixed visually only.
        box(v,p,-.93,.949,.475,.93,1.052,.585,DARK,light);
        beam(v,p,-1.08,.25,.72,1.08,.25,.72,.035,STEEL,light);
        for(int i=-1;i<=1;i++){
            double x=i*.72;
            box(v,p,x-.18,.207,.665,x+.18,.29,.775,DARK,light);
        }

        // Curved head frame: triangular welded braces to an articulated central hanger.
        for(int side:new int[]{-1,1}){
            beam(v,p,side*1.10,1.42,-.35,side*.71,1.76,-.35,.040,EDGE,light);
            beam(v,p,side*.71,1.76,-.35,side*.20,2.02,-.26,.042,STEEL,light);
            beam(v,p,side*1.10,1.25,-.36,side*.45,1.62,-.35,.025,DARK,light);
            box(v,p,side*.71-.057,1.703,-.407,side*.71+.057,1.817,-.293,DARK,light);
            box(v,p,side*1.10-.063,1.357,-.413,side*1.10+.063,1.483,-.287,DARK,light);
        }
        box(v,p,-.28,1.94,-.35,.28,2.10,-.18,DARK,light);
        box(v,p,-.20,2.03,-.455,.20,2.14,-.065,EDGE,light);
        beam(v,p,0,2.10,-.26,0,2.43,-.26,.080,STEEL,light);
        beam(v,p,0,2.43,-.26,0,2.74,-.13,.071,STEEL,light);
        box(v,p,-.104,2.37,-.364,.104,2.49,-.156,DARK,light);
        box(v,p,-.096,2.68,-.226,.096,2.80,-.034,DARK,light);
        beam(v,p,0,2.74,-.13,0,2.96,0,.074,EDGE,light);
        box(v,p,-.155,2.88,-.125,.155,3.035,.125,DARK,light);
        cylinder(v,p,-.182,.182,2.961,0,.065,BOLT,light);

        drawGrip(pose,buffers,light,travel,pitch,2.96,0);
    }
    static void drawGrip(PoseStack pose,MultiBufferSource buffers,int light,double travel,float pitch,double mountY,float hang){
        VertexConsumer v=buffers.getBuffer(RenderType.entityCutoutNoCull(new net.minecraft.resources.ResourceLocation(com.daldon.skiing.Skiing.ID,"textures/entity/chair_metal.png")));
        var p=pose.last();
        double radians=Math.toRadians(pitch);
        double jointY=3.375+(3.025-3.375)*Math.cos(radians);
        double jointZ=-(3.025-3.375)*Math.sin(radians);
        beam(v,p,0,mountY,0,0,jointY+hang,jointZ,.082,STEEL,light);
        pose.pushPose();
        pose.translate(0,3.375+hang,0);pose.mulPose(Axis.XP.rotationDegrees(-pitch));pose.translate(0,-3.375,0);
        p=pose.last();
        // Two steel cheeks, tie rods, recessed spring pack and jaw guide.
        box(v,p,-.13,2.993,-.22,.13,3.065,.22,DARK,light);
        for(int side:new int[]{-1,1}){
            double x=side*.29;
            box(v,p,x-.031,3.025,-.44,x+.031,3.111,.44,STEEL,light);
            box(v,p,x-.037,3.106,-.38,x+.037,3.18,-.075,EDGE,light);
            box(v,p,x-.037,3.106,.075,x+.037,3.18,.38,EDGE,light);
            beam(v,p,x,3.055,-.39,x,3.17,-.235,.035,DARK,light);
            beam(v,p,x,3.055,.39,x,3.17,.235,.035,DARK,light);
        }
        box(v,p,-.22,3.025,-.08,.22,3.092,.08,DARK,light);
        for(double x=-.15;x<=.151;x+=.075)box(v,p,x-.016,3.094,-.075,x+.016,3.139,.075,BRASS,light);
        // The cable is at Y=3.375 with half-thickness .085. The groove touches
        // its underside; flanges flank it instead of leaving a floating gap.
        for(double z:new double[]{-.235,.235}){
            pose.pushPose();pose.translate(0,3.145,z);
            pose.mulPose(Axis.XP.rotationDegrees((float)Math.toDegrees(CableWheelMotion.upperContactAngle(travel,.145))));
            roller(v,pose.last(),light);pose.popPose();
            cylinder(v,p,-.348,-.318,3.145,z,.063,BOLT,light);
            cylinder(v,p,.318,.348,3.145,z,.063,BOLT,light);
        }
        // Split clamp jaws stand on either side of the line, with a clear passage.
        for(int side:new int[]{-1,1}){
            double x=side*.14;
            box(v,p,x-.033,3.20,-.075,x+.033,3.355,.075,DARK,light);
            box(v,p,x-.025,3.355,-.065,x+.025,3.419,.065,EDGE,light);
        }
        box(v,p,-.167,3.181,-.078,.167,3.226,.078,STEEL,light);
        pose.popPose();
    }

    private static void roller(VertexConsumer v,PoseStack.Pose p,int light){
        // A real, twelve-sided grooved sheave. Exposed outer rings and rotating
        // alternating spokes make the direction visible without a fake texture scroll.
        band(v,p,-.108,.108,.145,ROLLER_STEEL,light);
        for(int side:new int[]{-1,1}){
            double a=side<0?-.225:.108,b=side<0?-.108:.225;
            band(v,p,a,b,.196,STEEL,light);
            annulus(v,p,side*.108,0,0,.145,.196,STEEL,light,-side);
            double face=side*.226;
            annulus(v,p,face,0,0,.15,.196,EDGE,light,side);
            annulus(v,p,face-side*.002,0,0,.062,.15,DARK,light,side);
            for(int i=0;i<6;i++){
                double angle=i*Math.PI/3;
                double y=Math.cos(angle),z=Math.sin(angle);
                beam(v,p,face+side*.007,y*.062,z*.062,face+side*.007,y*.164,z*.164,.014,STEEL,light);
            }
            cylinder(v,p,side<0?-.248:.226,side<0?-.226:.248,0,0,.062,BOLT,light);
        }
    }
    private static void box(VertexConsumer v,PoseStack.Pose p,double x,double y,double z,double X,double Y,double Z,int[] c,int light){
        TrailerRenderer.box(v,p,x,y,z,X,Y,Z,c[0],c[1],c[2],light);
    }
    private static void beam(VertexConsumer v,PoseStack.Pose p,double x,double y,double z,double X,double Y,double Z,double radius,int[] c,int light){
        CableAnchorRenderer.beam(v,p,new Vec3(x,y,z),new Vec3(X,Y,Z),radius,c[0],c[1],c[2],light);
    }
    private static Vec3 radial(double x,double y,double z,double r,double angle){
        return new Vec3(x,y+r*Math.cos(angle),z+r*Math.sin(angle));
    }
    private static void quad(VertexConsumer v,PoseStack.Pose p,Vec3 a,Vec3 b,Vec3 c,Vec3 d,Vec3 n,int[] rgb,int light){
        CableAnchorRenderer.vertex(v,p,a,n,0,0,light,rgb[0],rgb[1],rgb[2]);
        CableAnchorRenderer.vertex(v,p,b,n,1,0,light,rgb[0],rgb[1],rgb[2]);
        CableAnchorRenderer.vertex(v,p,c,n,1,1,light,rgb[0],rgb[1],rgb[2]);
        CableAnchorRenderer.vertex(v,p,d,n,0,1,light,rgb[0],rgb[1],rgb[2]);
    }
    private static void band(VertexConsumer v,PoseStack.Pose p,double x,double X,double r,int[] c,int light){
        band(v,p,x,X,0,0,r,c,light);
    }
    private static void band(VertexConsumer v,PoseStack.Pose p,double x,double X,double y,double z,double r,int[] c,int light){
        for(int i=0;i<12;i++){
            double a=i*Math.PI/6,b=(i+1)*Math.PI/6,m=(a+b)*.5;
            quad(v,p,radial(x,y,z,r,a),radial(X,y,z,r,a),radial(X,y,z,r,b),radial(x,y,z,r,b),
                new Vec3(0,Math.cos(m),Math.sin(m)),c,light);
        }
    }
    private static void annulus(VertexConsumer v,PoseStack.Pose p,double x,double y,double z,double inner,double outer,int[] c,int light,int side){
        for(int i=0;i<12;i++){
            double a=i*Math.PI/6,b=(i+1)*Math.PI/6;
            Vec3 p0=radial(x,y,z,inner,a),p1=radial(x,y,z,outer,a),p2=radial(x,y,z,outer,b),p3=radial(x,y,z,inner,b);
            if(side<0)quad(v,p,p3,p2,p1,p0,new Vec3(-1,0,0),c,light);
            else quad(v,p,p0,p1,p2,p3,new Vec3(1,0,0),c,light);
        }
    }
    private static void cylinder(VertexConsumer v,PoseStack.Pose p,double x,double X,double y,double z,double r,int[] c,int light){
        band(v,p,x,X,y,z,r,c,light);annulus(v,p,x,y,z,0,r,c,light,-1);annulus(v,p,X,y,z,0,r,c,light,1);
    }
}
