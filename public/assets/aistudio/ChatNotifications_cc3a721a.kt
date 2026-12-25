// আপনার package নাম বসান: package com.yourclub.app
// gradle: implementation("com.google.firebase:firebase-messaging") (Firebase BoM সহ)
import android.Manifest
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

object PushTokens {
    /** খোলা থাকা চ্যাটের id; chat screen-এ ঢুকলে set, বের হলে null করুন */
    var openChatId: String? = null

    private fun userDoc() = FirebaseAuth.getInstance().currentUser?.uid
        ?.let { FirebaseFirestore.getInstance().collection("users").document(it) }

    fun save(token: String) {
        userDoc()?.set(mapOf("fcmTokens" to FieldValue.arrayUnion(token)), SetOptions.merge())
    }

    /** লগইনের পর ও অ্যাপ চালু হলে ডাকুন */
    fun register() {
        FirebaseMessaging.getInstance().token.addOnSuccessListener { save(it) }
    }

    /** signOut() করার আগে ডাকুন */
    fun unregister(done: () -> Unit) {
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            userDoc()?.update("fcmTokens", FieldValue.arrayRemove(token))
                ?.addOnCompleteListener { done() } ?: done()
        }.addOnFailureListener { done() }
    }
}

class ChatMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) = PushTokens.save(token)

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val chatId = data["chatId"] ?: return
        if (chatId == PushTokens.openChatId) return

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel("chat", "Chat messages", NotificationManager.IMPORTANCE_HIGH)
            )
        }
        val open = packageManager.getLaunchIntentForPackage(packageName)
            ?.putExtra("chatId", chatId)
            ?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val tap = PendingIntent.getActivity(
            this, chatId.hashCode(), open,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(this, "chat")
            .setSmallIcon(android.R.drawable.ic_dialog_email) // নিজের সাদা আইকন দিন
            .setContentTitle(data["title"])
            .setContentText(data["body"])
            .setContentIntent(tap)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        NotificationManagerCompat.from(this).notify(chatId.hashCode(), notification)
    }
}

/* AndroidManifest.xml-এ যোগ করুন:
<uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>
<application ...>
  <service android:name=".ChatMessagingService" android:exported="false">
    <intent-filter><action android:name="com.google.firebase.MESSAGING_EVENT"/></intent-filter>
  </service>
</application>

MainActivity-তে (Android 13+ অনুমতি চাইতে):
  private val askNotif = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}
  // onCreate:
  if (Build.VERSION.SDK_INT >= 33) askNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
*/
