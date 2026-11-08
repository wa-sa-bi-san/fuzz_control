package com.fuzznug.apogee;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import com.fuzznug.devicecore.Duet3Usb;
import java.util.ArrayList;
import java.util.List;

/** In-process controller entry point. No external APK, audio stream, or MIDI ownership. */
public final class ApogeePlugin {
    public static final String VERSION="0.6.0";
    public static final String EXTRA_DEVICE_NAME="com.fuzznug.apogee.DEVICE_NAME";
    public static final String EXTRA_POPUP="com.fuzznug.apogee.POPUP";
    private ApogeePlugin() {}
    public static List<UsbDevice> connectedDevices(Context context){
        List<UsbDevice> result=new ArrayList<>();UsbManager manager=(UsbManager)context.getSystemService(Context.USB_SERVICE);
        if(manager!=null)for(UsbDevice device:manager.getDeviceList().values())if(Duet3Usb.matches(device))result.add(device);
        return result;
    }
    /** Use the exact USB device behind the user's device card, never the first unrelated device. */
    public static boolean isAvailable(Context context,UsbDevice device){
        if(device==null)return false;
        for(UsbDevice current:connectedDevices(context))if(current.getDeviceName().equals(device.getDeviceName())&&current.getVendorId()==device.getVendorId()&&current.getProductId()==device.getProductId())return true;
        return false;
    }
    /** Returns false if unplugged/unsupported. Permission is requested inside the popup when needed. */
    public static boolean open(Activity host,UsbDevice device){
        if(!isAvailable(host,device))return false;
        host.startActivity(createIntent(host,device));return true;
    }
    public static Intent createIntent(Context context,UsbDevice device){
        if(device==null||!Duet3Usb.matches(device))throw new IllegalArgumentException("An Apogee Duet 3 USB device is required");
        return new Intent(context,ApogeeControlActivity.class).putExtra(EXTRA_POPUP,true).putExtra(EXTRA_DEVICE_NAME,device.getDeviceName());
    }
}
