package com.example.splashscreendemo;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MedicineAlarmReceiver extends BroadcastReceiver {
    static final String CHANNEL_ID = "medicine_channel";
    @Override
    public void onReceive(Context context, Intent intent) {
        String medicineName = intent.getStringExtra("medicineName");
        String medicineType = intent.getStringExtra("medicineType");
        String reminderTime = intent.getStringExtra("reminderTime");
        String endDate = intent.getStringExtra("endDate");
        int requestCode = intent.getIntExtra("requestCode", 1000);

        // SHOW NOTIFICATION
        showNotification(context, medicineName, medicineType, reminderTime);
        // CHECK END DATE
        if (endDate != null && !endDate.isEmpty()) {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                dateFormat.setLenient(false);
                Date end = dateFormat.parse(endDate);
                Calendar endCalendar = Calendar.getInstance();
                endCalendar.setTime(end);

                // Set end date to 11:59:59 PM
                endCalendar.set(Calendar.HOUR_OF_DAY, 23);
                endCalendar.set(Calendar.MINUTE, 59);
                endCalendar.set(Calendar.SECOND, 59);
                endCalendar.set(Calendar.MILLISECOND, 999);
                // If course is finished,
                // do not schedule another alarm.
                if (System.currentTimeMillis() >= endCalendar.getTimeInMillis()) {
                    return;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        // SCHEDULE NEXT DAY
        scheduleNextAlarm(context, medicineName, medicineType, reminderTime, endDate, requestCode);
    }
    // SCHEDULE NEXT ALARM
    void scheduleNextAlarm(Context context, String medicineName, String medicineType, String reminderTime, String endDate, int requestCode) {
        try {
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            Date time = timeFormat.parse(reminderTime);
            if (time == null) {
                return;
            }
            Calendar next = Calendar.getInstance();
            // Tomorrow
            next.add(Calendar.DAY_OF_YEAR, 1);
            // Extract selected hour and minute
            Calendar selectedTime = Calendar.getInstance();
            selectedTime.setTime(time);
            next.set(Calendar.HOUR_OF_DAY, selectedTime.get(Calendar.HOUR_OF_DAY));
            next.set(Calendar.MINUTE, selectedTime.get(Calendar.MINUTE));
            next.set(Calendar.SECOND, 0);
            next.set(Calendar.MILLISECOND, 0);
            long nextAlarmTime = next.getTimeInMillis();
            // CHECK END DATE BEFORE SCHEDULING
            if (endDate != null && !endDate.isEmpty()) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                dateFormat.setLenient(false);
                Date end = dateFormat.parse(endDate);
                if (end != null) {
                    Calendar endCalendar = Calendar.getInstance();
                    endCalendar.setTime(end);
                    endCalendar.set(Calendar.HOUR_OF_DAY, 23);
                    endCalendar.set(Calendar.MINUTE, 59);
                    endCalendar.set(Calendar.SECOND, 59);
                    endCalendar.set(Calendar.MILLISECOND, 999);

                    if (nextAlarmTime > endCalendar.getTimeInMillis()) {
                        return;
                    }
                }
            }
            // ALARM MANAGER
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager == null) {
                return;
            }
            // Android 12+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    return;
                }
            }
            // NEXT INTENT
            Intent nextIntent = new Intent(context, MedicineAlarmReceiver.class);
            nextIntent.putExtra("medicineName", medicineName);
            nextIntent.putExtra("medicineType", medicineType);
            nextIntent.putExtra("reminderTime", reminderTime);
            nextIntent.putExtra("endDate", endDate);
            nextIntent.putExtra("requestCode", requestCode);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCode, nextIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            // SET NEXT ALARM
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextAlarmTime, pendingIntent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // NOTIFICATION
    void showNotification(Context context, String name, String type, String time) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        // Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Medicine Reminder", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Medicine reminder notifications");
            manager.createNotificationChannel(channel);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID);
        builder.setSmallIcon(R.drawable.outline_av_timer_24);
        builder.setContentTitle("Medicine Reminder");
        builder.setContentText("Time to take " + name);
        builder.setStyle(new NotificationCompat.BigTextStyle().bigText("Time to take " + name
                                        + "\n" + type + " • "+ time)
        );
        builder.setPriority(
                NotificationCompat.PRIORITY_HIGH
        );
        builder.setAutoCancel(true);
        builder.setDefaults(NotificationCompat.DEFAULT_ALL);
        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}