package com.blackeagle1903.powertile;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

/** Home screen widget with a power menu button and a sleep button. */
public class PowerWidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_power);
        views.setOnClickPendingIntent(R.id.btn_power, pending(context, ActionActivity.ACTION_POWER, 1));
        views.setOnClickPendingIntent(R.id.btn_sleep, pending(context, ActionActivity.ACTION_SLEEP, 2));
        for (int id : appWidgetIds) {
            manager.updateAppWidget(id, views);
        }
    }

    private static PendingIntent pending(Context c, String action, int requestCode) {
        Intent i = new Intent(c, ActionActivity.class);
        i.setAction(action);
        return PendingIntent.getActivity(c, requestCode, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
