package local.palma3.sensorfix;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public final class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx, Intent intent) {
        Log.i(Fix.TAG, "received " + intent.getAction());
        Fix.apply(ctx);
    }
}
