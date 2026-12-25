// Firebase-এর functions/index.js ফাইলে বসান। তারপর: firebase deploy --only functions
// ধরে নেওয়া Firestore গঠন (আপনার সাথে না মিললে নামগুলো বদলান):
//   chats/{chatId}                 { name, members: [uid] }
//   chats/{chatId}/messages/{id}   { senderId, senderName, text }
//   users/{uid}                    { fcmTokens: [token] }
const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();
const db = getFirestore();

exports.notifyChat = onDocumentCreated(
  // database অন্য region-এ হলে এখানে region যোগ করুন
  { document: "chats/{chatId}/messages/{messageId}" },
  async (event) => {
    const msg = event.data.data();
    const { chatId } = event.params;
    const chat = (await db.doc(`chats/${chatId}`).get()).data();
    if (!chat) return;

    const ids = (chat.members || []).filter((id) => id !== msg.senderId);
    if (!ids.length) return;
    const users = await db.getAll(...ids.map((id) => db.doc(`users/${id}`)));

    const targets = users.flatMap((u) =>
      (u.get("fcmTokens") || []).map((token) => ({ token, ref: u.ref }))
    );

    for (let i = 0; i < targets.length; i += 500) {
      const batch = targets.slice(i, i + 500);
      const res = await getMessaging().sendEachForMulticast({
        tokens: batch.map((t) => t.token),
        data: {
          chatId,
          title: String(chat.name || msg.senderName || "SPI IT Club"),
          body: `${msg.senderName || "Member"}: ${msg.text || "Attachment"}`.slice(0, 200),
        },
        android: { priority: "high" },
      });
      // বাতিল হয়ে যাওয়া token মুছে ফেলা
      await Promise.all(
        res.responses.map((r, n) =>
          r.error?.code === "messaging/registration-token-not-registered"
            ? batch[n].ref.update({ fcmTokens: FieldValue.arrayRemove(batch[n].token) })
            : null
        )
      );
    }
  }
);
