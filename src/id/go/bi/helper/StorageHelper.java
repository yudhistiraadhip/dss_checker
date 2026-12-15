package id.go.bi.helper;

import java.io.File;

public class StorageHelper {
	public static File getStorageDirectory() {
        String tomcatBase = System.getProperty("catalina.base");
        File storageDir = new File(tomcatBase, "temp/dssreport");
        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }
        return storageDir;
    }
	
	public static String getUploadPath() {
        String tomcatBase = System.getProperty("catalina.base");
        File storageDir = new File(tomcatBase, "temp/mof-upload/");
        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }
        return storageDir.getPath();
    }
}
