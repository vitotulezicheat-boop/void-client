import dev.ultimatelarp.client.cosmetics.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
public final class PetStudioAssetImportCheck {
 public static void main(String[] args) throws Exception {
  var base=PetStudioProfileStore.presets().get(0);
  var state=PetStudioEditorModel.open(base);
  state=PetStudioEditorModel.add(state,new PetStudioProfileStore.PetEntry("extra_cat","cat",PetStudioProfileStore.Slot.RIGHT_SHOULDER,CosmeticAnimationStudio.PetBehavior.IDLE,.8,false));
  require(state.dirty()&&state.profile().pets().size()==4,"add pet marks profile dirty");
  state=PetStudioEditorModel.setFormation(state,PetGroupController.Formation.TRIANGLE);
  state=PetStudioEditorModel.setSpacing(state,2.0);
  require(PetStudioProfileStore.decode(PetStudioEditorModel.exportProfile(state)).equals(state.profile()),"editor export round trip");
  state=PetStudioEditorModel.removeSelected(state);
  require(state.profile().pets().size()==3,"remove selected pet");
  require(!PetStudioEditorModel.markSaved(state).dirty(),"mark saved");
  byte[] png=tinyPng();
  var meta=CapeTextureAsset.inspect("void","capes/test_frame",png);
  require(meta.width()==1&&meta.height()==1&&meta.resourceId().equals("void:capes/test_frame"),"PNG metadata");
  expectFailure(()->CapeTextureAsset.inspect("void","../escape",png),"path traversal rejected");
  expectFailure(()->CapeTextureAsset.inspect("void","bad",new byte[]{1,2,3}),"non-PNG rejected");
  System.out.println("PetStudioAssetImportCheck: PASS (editor operations, profile export, bounded PNG validation)");
 }
 static byte[] tinyPng() throws Exception {
  ByteArrayOutputStream out=new ByteArrayOutputStream(); DataOutputStream d=new DataOutputStream(out);
  d.write(new byte[]{(byte)137,80,78,71,13,10,26,10});
  ByteArrayOutputStream ih=new ByteArrayOutputStream(); DataOutputStream h=new DataOutputStream(ih);
  h.writeInt(1);h.writeInt(1);h.writeByte(8);h.writeByte(6);h.writeByte(0);h.writeByte(0);h.writeByte(0);chunk(d,"IHDR",ih.toByteArray());
  chunk(d,"IDAT",new byte[]{120,(byte)156,99,96,0,2,0,0,5,0,1}); chunk(d,"IEND",new byte[0]); return out.toByteArray();
 }
 static void chunk(DataOutputStream d,String type,byte[] data)throws Exception{d.writeInt(data.length);byte[] t=type.getBytes(java.nio.charset.StandardCharsets.US_ASCII);d.write(t);d.write(data);CRC32 crc=new CRC32();crc.update(t);crc.update(data);d.writeInt((int)crc.getValue());}
 static void expectFailure(Runnable r,String m){try{r.run();throw new AssertionError(m);}catch(IllegalArgumentException expected){}}
 static void require(boolean v,String m){if(!v)throw new AssertionError(m);}
}
