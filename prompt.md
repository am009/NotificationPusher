现在是一个安卓的empty activity模板应用，Java语言，需要进一步实现一个简单的安卓应用，基于NotificationListener，将收到的通知推动到指定的API端点处。主要是实现一个通知监听服务，和一个简单的配置页面作为main activity。配置页面可以指定一个http或https端点，将获取的推送编码为json格式后，通过post请求推送到/on-notification端点。另外要加一个端点联通检测按钮，推送一个空的json，应当返回200，有问题就弹toast。

app\src\main\java\com\example\notificationpusher\NotifyService.java 已经从网上获取了一个通知服务，你需要把他从broadcast改成logcat打印得到的通知，用于debug。

监听服务，通过 onListenerConnected 你可以快速判断服务是否成功启用，通过 onNotificationPosted 可以读取系统通知栏的消息。需要把服务启用状态要展示在主Activity。

需要在 AndroidManifest 声明服务，就可以使用对应的通知栏内容监听能力。

     <service
            android:name=".view.NotificationListener"
            android:exported="true"
            android:permission="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE">
            <intent-filter>
                <action android:name="android.service.notification.NotificationListenerService" />
            </intent-filter>
        </service>
​
页面增加功能，跳转到打开权限的地方：通过 ACTION_NOTIFICATION_LISTENER_SETTINGS 来实现调整打开：

    try {
        Intent intent;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP_MR1) {
            intent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
        } else {
            intent = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
        }
        startActivity(intent);
    } catch (Exception e) {
        e.printStackTrace();
    }