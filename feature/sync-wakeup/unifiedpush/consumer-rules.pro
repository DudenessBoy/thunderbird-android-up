# The worker is instantiated reflectively by WorkManager's default WorkerFactory because the
# project's custom factory only handles the legacy namespaces.
-keep class net.thunderbird.feature.syncwakeup.worker.SyncWakeupWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
