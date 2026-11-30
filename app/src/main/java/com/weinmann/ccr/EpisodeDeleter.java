package com.weinmann.ccr;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.weinmann.ccr.db.AppDatabase;
import com.weinmann.ccr.db.EpisodeMetadataDao;
import com.weinmann.ccr.records.EpisodeMetadata;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;

public class EpisodeDeleter {
    private final static String TAG = "EpisodeDeleter";
    private static final ExecutorService deleterExecutor = Executors.newSingleThreadExecutor();
    private final Context context;

    public EpisodeDeleter(Context context) {
        this.context = context;
    }

    public void deleteEpisodes(Predicate<EpisodeMetadata> filter) {
        deleterExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(context);
            EpisodeMetadataDao dao = db.episodeMetadataDao();
            List<EpisodeMetadata> episodesToDelete = dao.getActive();
            if (episodesToDelete == null || episodesToDelete.isEmpty()) {
                return;
            }

            episodesToDelete.removeIf(e -> !filter.test(e));
            if (episodesToDelete.isEmpty()) {
                return;
            }

            List<Long> successfullyDeletedIds = new ArrayList<>();
            int failedCount = 0;

            for (EpisodeMetadata episode : episodesToDelete) {
                boolean fileRemoved = true;
                if (episode.audioAbsolutePath() != null) {
                    try {
                        Path path = Paths.get(episode.audioAbsolutePath());
                        Files.deleteIfExists(path);
                    } catch (Exception e) {
                        Log.e(TAG, "Could not delete audio file: " + episode.audioAbsolutePath(), e);
                        fileRemoved = false;
                        failedCount++;
                    }
                }

                if (fileRemoved) {
                    successfullyDeletedIds.add(episode.id());
                }
            }

            if (!successfullyDeletedIds.isEmpty()) {
                db.runInTransaction(() -> {
                    for (Long id : successfullyDeletedIds) {
                        dao.deactivateById(id);
                    }
                });
            }

            final int successCount = successfullyDeletedIds.size();
            final int failures = failedCount;

            if (context instanceof Activity activity) {
                activity.runOnUiThread(() -> {
                    String message;
                    if (failures > 0) {
                        message = String.format(Locale.getDefault(),
                                "Deleted %d episode%s (%d failed)",
                                successCount, successCount == 1 ? "" : "s", failures);
                    } else {
                        message = String.format(Locale.getDefault(),
                                "%d episode%s deleted",
                                successCount, successCount == 1 ? "" : "s");
                    }
                    Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}
