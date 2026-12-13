package local.palma3.sensorfix;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public final class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        TextView tv = new TextView(this);
        tv.setTextSize(20);
        tv.setPadding(48, 96, 48, 48);
        tv.setText("Palma 3 Sensor Fix\n\n" + Fix.apply(this));
        setContentView(tv);
    }
}
