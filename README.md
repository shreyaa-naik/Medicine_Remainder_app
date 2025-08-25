
# 💊 Medicine Reminder App

A simple Android app built in **Java** that helps users **schedule medicine reminders** with alarm notifications, auto re-rings.

---

## ✨ Features
- ⏰ One-time & recurring medicine reminders
- 🔔 Full-screen alarm notifications
- 💤 Snooze, Dismiss, or Mark as Taken
- 🔁 Auto re-ring after 5 minutes if not taken
- 📧 Optional caretaker email notification if missed
- 🗄️ Uses **Room Database** for local storage

---

## 🛠️ Tech Stack
- **Language:** Java
- **Database:** Room (SQLite)
- **Alarm System:** AlarmManager + BroadcastReceiver
- **Notifications:** NotificationChannel + Foreground Service

---

## 📁 Project Structure
```

app/
├─ java/com/example/medicineremainder/
│   ├─ data/
│   │   ├─ db/AppDatabase.java
│   │   ├─ dao/ReminderDao.java
│   │   └─ model/Reminder.java
│   ├─ alarm/
│   │   ├─ AlarmReceiver.java
│   │   ├─ AlarmScheduler.java
│   │   └─ RingtoneService.java
│   ├─ ui/
│   │   ├─ AddReminderActivity.java
│   │   ├─ ViewRemindersActivity.java
│   │   └─ components/\*
│   ├─ util/TimeUtils.java
│   └─ MainActivity.java
└─ res/
├─ layout/*.xml
├─ drawable/*.xml
└─ values/\*.xml

````

---

## 🔧 Setup Instructions

### 1) Clone the Repository
```
git clone https://github.com/shreyaa-naik/Medicine_Reminder_app.git
cd Medicine_Reminder_app
````

### 2) Open in Android Studio

* Go to **File → Open**
* Select the project folder

### 3) Configure Gradle (`app/build.gradle`)

```gradle
android {
    namespace "com.example.medicineremainder"
    compileSdk 34

    defaultConfig {
        applicationId "com.example.medicineremainder"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }
}

dependencies {
    implementation "androidx.appcompat:appcompat:1.7.0"
    implementation "androidx.core:core-ktx:1.13.1"
    implementation "com.google.android.material:material:1.12.0"

    // Room Database
    implementation "androidx.room:room-runtime:2.6.1"
    annotationProcessor "androidx.room:room-compiler:2.6.1"
}
```

### 4) Add Permissions (`AndroidManifest.xml`)

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>
<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM"/>
<uses-permission android:name="android.permission.FOREGROUND_SERVICE"/>
```

### 5) Run the App

* Connect an emulator or Android device
* Click **▶ Run** in Android Studio

---

## ▶️ Core Java Code Example

### Alarm Scheduler

```java
public class AlarmScheduler {
    public static void schedule(Context context, long triggerAtMillis, int requestCode, String title) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("title", title);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }
}
```

### Alarm Receiver

```java
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");

        Intent serviceIntent = new Intent(context, RingtoneService.class);
        serviceIntent.putExtra("title", title);
        ContextCompat.startForegroundService(context, serviceIntent);
    }
}
```

---

## 🐛 Troubleshooting

* **Alarm not triggering** → Check `SCHEDULE_EXACT_ALARM` permissions
* **Cannot resolve symbol errors** → Verify `strings.xml` references
* **Room errors** → Use `annotationProcessor` instead of `kapt` (Java only)

---

