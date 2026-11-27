# Respoi
情報が、あなたに適応する。

Android notification-first proof of concept. Open in Android Studio (JDK 17, SDK 35), sync Gradle and run app. Allow notifications and notification access. Send a test Gmail message, expand Respoi notification, tap 保存 or ポイ. Original Gmail notification and server message remain unchanged. The app stores only Gmail notification payloads locally; no network permission, OAuth, full mail retrieval, attachment handling or server search yet. Duplicate source notifications may occur. Hidden entries retain only ID/time/state for deduplication. No device/build validation has been performed. Next milestone: read-only Gmail API with explicit account selection and reliable message correlation; never infer message identity from a subject alone.
