/**
 * SPI IT Club v4.0 — Firebase Cloud Functions (v2)
 * Triggers push notifications on new notices and chat messages using FCM.
 * Developed by Salman Sadik Siam (Vice President & Lead Developer)
 */

const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");
admin.initializeApp();

const db = admin.firestore();
const messaging = admin.messaging();

// Helper to gather all registered FCM tokens across all club members (excluding sender)
async function getAllFcmTokens(excludeUid) {
  const tokens = [];
  try {
    const membersSnap = await db.collection("members").get();
    for (const memberDoc of membersSnap.docs) {
      if (memberDoc.id === excludeUid) continue;
      const tokensSnap = await memberDoc.ref.collection("fcmTokens").get();
      tokensSnap.forEach((tokenDoc) => {
        const tokenData = tokenDoc.data();
        if (tokenData && tokenData.token) {
          tokens.push(tokenData.token);
        }
      });
    }
  } catch (e) {
    console.error("Error gathering FCM tokens:", e);
  }
  return [...new Set(tokens)]; // Unique tokens
}

// 1. Notice Created Trigger
exports.onNoticeCreated = onDocumentCreated("notices/{noticeId}", async (event) => {
  const notice = event.data.data();
  if (!notice) return;

  const authorUid = notice.authorUid || "";
  const tokens = await getAllFcmTokens(authorUid);
  if (tokens.length === 0) return;

  const message = {
    notification: {
      title: `📢 Club Notice: ${notice.title}`,
      body: notice.body ? notice.body.substring(0, 100) + "..." : "New notice published."
    },
    data: {
      type: "notice",
      noticeId: event.params.noticeId
    },
    tokens: tokens
  };

  try {
    const response = await messaging.sendEachForMulticast(message);
    console.log("Notice push sent successfully:", response.successCount);
  } catch (e) {
    console.error("Error sending notice push:", e);
  }
});

// 2. Chat Message Created Trigger
exports.onMessageCreated = onDocumentCreated("conversations/{chatId}/messages/{msgId}", async (event) => {
  const msg = event.data.data();
  if (!msg) return;

  const senderId = msg.senderId || "";
  const tokens = await getAllFcmTokens(senderId);
  if (tokens.length === 0) return;

  const message = {
    notification: {
      title: `💬 ${msg.senderName || "Club Member"} (${msg.senderPosition || "Member"})`,
      body: msg.text ? msg.text.substring(0, 100) + "..." : "Sent an attachment."
    },
    data: {
      type: "chat",
      chatId: event.params.chatId,
      msgId: event.params.msgId
    },
    tokens: tokens
  };

  try {
    const response = await messaging.sendEachForMulticast(message);
    console.log("Chat push sent successfully:", response.successCount);
  } catch (e) {
    console.error("Error sending chat push:", e);
  }
});
