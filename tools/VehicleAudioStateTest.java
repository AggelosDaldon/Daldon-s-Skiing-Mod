import com.daldon.skiing.VehicleAudioState;
public class VehicleAudioStateTest {
 private static void eq(int value,int expected){if(value!=expected)throw new AssertionError(value+" != "+expected);}
 public static void main(String[] args){
  VehicleAudioState s=new VehicleAudioState();
  eq(s.update(false,.12f,1),0);
  eq(s.update(true,0,1),0);
  eq(s.update(true,.10f,1),0);eq(s.update(true,.13f,1),1);
  // A stop or stutter with the same gear does not replay the click.
  for(int i=0;i<80;i++){eq(s.update(true,0,1),0);eq(s.update(true,.05f,1),0);}
  for(int i=0;i<100;i++)eq(s.update(true,0,0),0);
  eq(s.direction(),1);
  eq(s.update(true,.12f,1),0);
  eq(s.update(true,.09f,2),0); // brake while going forward
  eq(s.update(true,-.10f,2),0);eq(s.update(true,0,2),0);
  eq(s.update(true,-.09f,2),0);eq(s.update(true,-.12f,2),-1);
  for(int i=0;i<80;i++){eq(s.update(true,0,2),0);eq(s.update(true,-.06f,2),0);}
  eq(s.direction(),-1);
  eq(s.update(true,-.09f,1),0);eq(s.update(true,.09f,1),0);eq(s.update(true,.12f,1),1);
  eq(s.update(false,.12f,1),0);eq(s.direction(),0);
  eq(s.update(true,.06f,1),0);eq(s.update(true,.09f,1),1);
 }
}
