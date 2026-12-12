package local.palma.sensorfix;

import android.content.Context;
import android.os.Debug;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;

/** Puts the sensor service into RESTRICTED mode, same as
 *  "adb shell dumpsys sensorservice restrict .batterytest". Needs the DUMP permission. */
final class Fix {
    static final String TAG = "PalmaSensorFix";

    static String apply(Context ctx) {
        dump(ctx, new String[] {"restrict", ".batterytest"});
        String state = dump(ctx, new String[0]);
        String mode = "unknown";
        for (String line : state.split("\n")) {
            if (line.contains("Operating Mode")) { mode = line.trim(); break; }
        }
        String msg = mode;
        Log.i(TAG, msg);
        return msg;
    }

    private static String dump(Context ctx, String[] args) {
        try {
            File f = new File(ctx.createDeviceProtectedStorageContext().getCacheDir(), "dump.txt");
            boolean ok;
            try (FileOutputStream out = new FileOutputStream(f)) {
                ok = Debug.dumpService("sensorservice", out.getFD(), args);
            }
            String s = new String(Files.readAllBytes(f.toPath()));
            f.delete();
            return ok ? s : "dumpService failed\n" + s;
        } catch (Throwable t) {
            Log.e(TAG, "dump failed", t);
            return "error: " + t;
        }
    }
}
