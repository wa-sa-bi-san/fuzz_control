package com.fuzznug.apogee;
import com.fuzznug.fuzzcontrol.MainActivity;

import android.graphics.Bitmap;
import android.content.pm.ActivityInfo;
import android.view.View;
import android.widget.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import com.fuzznug.devicecore.Duet3DspProtocol;

public class ScreenTest {
    private static void field(Object o,String name,Object value)throws Exception{Field f=ApogeeControlActivity.class.getDeclaredField(name);f.setAccessible(true);f.set(o,value);}
    private static void render(ApogeeControlActivity a,int tab)throws Exception{field(a,"tab",tab);Method m=ApogeeControlActivity.class.getDeclaredMethod("render");m.setAccessible(true);m.invoke(a);}
    private static boolean containsText(View view,String text){
        if(view instanceof TextView && text.contentEquals(((TextView)view).getText()))return true;
        if(view instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)view;for(int i=0;i<group.getChildCount();i++)if(containsText(group.getChildAt(i),text))return true;}
        return false;
    }
    private static void capture(String filename)throws Exception{
        Bitmap screenshot=InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();assertNotNull(screenshot);
        android.content.ContentResolver resolver=InstrumentationRegistry.getInstrumentation().getTargetContext().getContentResolver();android.content.ContentValues metadata=new android.content.ContentValues();
        metadata.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME,filename);metadata.put(android.provider.MediaStore.Images.Media.MIME_TYPE,"image/png");metadata.put(android.provider.MediaStore.Images.Media.RELATIVE_PATH,"Pictures/FuzzControlChecks");
        android.net.Uri uri=resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,metadata);assertNotNull(uri);try(OutputStream out=resolver.openOutputStream(uri)){assertNotNull(out);assertTrue(screenshot.compress(Bitmap.CompressFormat.PNG,100,out));}screenshot.recycle();
    }
    @Test public void allScreensRenderWithRealisticStateInBothOrientations()throws Exception{
        for(int orientation:new int[]{ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE}){
            try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
                scenario.onActivity(a->a.setRequestedOrientation(orientation));InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                scenario.onActivity(a->{try{
                    // This is a test-only in-memory snapshot; no device/transport is created and no writes occur.
                    field(a,"ready",true);field(a,"inputs",new int[][]{{2,25,10,0,1,0,0,0},{3,20,15,0,0,1,0,1}});
                    field(a,"effects",new float[][]{Duet3DspProtocol.FLAT.clone(),Duet3DspProtocol.FLAT.clone()});field(a,"systemSettings",new int[]{60,70,0,1,2});
                    field(a,"mix",new int[][]{{48,64,0,0},{42,64,0,1},{48,64,0,0},{36,64,1,0},{48,0,0,0}});
                }catch(Exception e){throw new AssertionError(e);}});
                String[] headings={"DIRECT MONITOR MIXER","ANALOG INPUTS","HARDWARE ECS CHANNEL STRIP","OUTPUTS & ROUTING","YOUR PRESETS","DUET SETTINGS","CONNECTION & DIAGNOSTICS"};
                for(int tab=0;tab<7;tab++){final int current=tab;scenario.onActivity(a->{try{render(a,current);assertTrue("Missing screen "+current,containsText(a.findViewById(android.R.id.content),headings[current]));}catch(Exception e){throw new AssertionError(e);}});
                    InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                    // Idle UI messages can precede SurfaceFlinger presenting the new frame.
                    android.os.SystemClock.sleep(350);
                    InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                    capture("screen-"+orientation+"-"+tab+".png");
                    if(orientation==ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE){
                        scenario.onActivity(a->{try{Field f=ApogeeControlActivity.class.getDeclaredField("pageScroll");f.setAccessible(true);((ScrollView)f.get(a)).fullScroll(View.FOCUS_DOWN);}catch(Exception e){throw new AssertionError(e);}});
                        InstrumentationRegistry.getInstrumentation().waitForIdleSync();android.os.SystemClock.sleep(350);capture("lower-"+tab+".png");
                        scenario.onActivity(a->{try{Field f=ApogeeControlActivity.class.getDeclaredField("pageScroll");f.setAccessible(true);((ScrollView)f.get(a)).scrollTo(0,0);}catch(Exception e){throw new AssertionError(e);}});
                    }
                }
            }
        }
    }
    @Test public void pluginPopupRunsInsideHostAndReturnsOnClose()throws Exception{
        android.app.Instrumentation instrumentation=InstrumentationRegistry.getInstrumentation();
        android.app.Instrumentation.ActivityMonitor monitor=instrumentation.addMonitor(ApogeeControlActivity.class.getName(),null,false);
        try(ActivityScenario<MainActivity> host=ActivityScenario.launch(MainActivity.class)){
            host.onActivity(a->{assertFalse(ApogeePlugin.isAvailable(a,null));a.startActivity(new android.content.Intent(a,ApogeeControlActivity.class).putExtra(ApogeePlugin.EXTRA_POPUP,true));});
            android.app.Activity opened=monitor.waitForActivityWithTimeout(5000);assertNotNull("Plugin popup did not open",opened);
            assertEquals(instrumentation.getTargetContext().getPackageName(),opened.getPackageName());
            android.content.pm.ActivityInfo info=opened.getPackageManager().getActivityInfo(opened.getComponentName(),0);assertFalse(info.exported);
            instrumentation.runOnMainSync(()->{try{ApogeeControlActivity a=(ApogeeControlActivity)opened;render(a,0);assertTrue(containsText(a.findViewById(android.R.id.content),"DIRECT MONITOR MIXER"));assertTrue(containsText(a.findViewById(android.R.id.content),"Close"));}catch(Exception e){throw new AssertionError(e);}});
            instrumentation.waitForIdleSync();android.os.SystemClock.sleep(350);
            Bitmap screenshot=instrumentation.getUiAutomation().takeScreenshot();assertNotNull(screenshot);
            android.content.ContentValues metadata=new android.content.ContentValues();metadata.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME,"plugin-popup.png");metadata.put(android.provider.MediaStore.Images.Media.MIME_TYPE,"image/png");metadata.put(android.provider.MediaStore.Images.Media.RELATIVE_PATH,"Pictures/FuzzControlChecks");
            android.content.ContentResolver resolver=instrumentation.getTargetContext().getContentResolver();android.net.Uri uri=resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,metadata);assertNotNull(uri);
            try(OutputStream out=resolver.openOutputStream(uri)){assertNotNull(out);assertTrue(screenshot.compress(Bitmap.CompressFormat.PNG,100,out));}screenshot.recycle();
            instrumentation.runOnMainSync(opened::finish);instrumentation.waitForIdleSync();android.os.SystemClock.sleep(250);
            host.onActivity(a->assertFalse("Host was destroyed by popup",a.isDestroyed()));
        }finally{instrumentation.removeMonitor(monitor);}
    }
    @Test public void presetsRoundTripAndInvalidImportIsAtomic()throws Exception{
        android.content.Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();PresetStore store=new PresetStore(context);
        store.save(new PresetStore.Preset("Test guitar","dsp",Duet3DspProtocol.FLAT));String before=store.exportText();
        assertEquals(17,PresetStore.decode(before).get(0).data.length);
        org.json.JSONObject invalid=new org.json.JSONObject(before);invalid.getJSONArray("presets").getJSONObject(0).getJSONArray("values").put(7,99999);
        try{store.importText(invalid.toString());fail("Invalid parameter accepted");}catch(IllegalArgumentException expected){}
        assertEquals(before,store.exportText());store.delete("Test guitar");
    }
}
