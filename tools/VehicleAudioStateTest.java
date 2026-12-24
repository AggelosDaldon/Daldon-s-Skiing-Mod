import com.daldon.skiing.VehicleAudioState;
/** Execute with the Java toolchain when a build is requested. */
public class VehicleAudioStateTest {
 private static void eq(int value,int expected){if(value!=expected)throw new AssertionError(value+" != "+expected);}
 public static void main(String[] args){
  VehicleAudioState state=new VehicleAudioState();
  eq(state.update(false,.12f,1),0); // cranking
  eq(state.update(true,0,1),0); // throttle without actual motion
  eq(state.update(true,.1f,1),1);eq(state.update(true,.3f,1),0);
  eq(state.update(true,.25f,2),0); // braking, not reversing
  eq(state.update(true,-.1f,2),-1);eq(state.update(true,-.16f,2),0);
  eq(state.update(true,-.05f,1),0);eq(state.update(true,.12f,1),1);
  eq(state.update(true,0,0),0);eq(state.update(true,.01f,0),0);
  eq(state.update(true,0,0),0);eq(state.direction(),0);
  eq(state.update(true,.1f,1),1);
  eq(state.update(false,.15f,1),0);eq(state.direction(),0);
 }
}
