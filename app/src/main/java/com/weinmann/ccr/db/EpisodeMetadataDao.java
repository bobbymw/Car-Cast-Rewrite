package com.weinmann.ccr.db;

import androidx.lifecycle.LiveData;
import androidx.room.*;

import com.weinmann.ccr.records.EpisodeMetadata;

import java.util.List;

@Dao
public interface EpisodeMetadataDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(EpisodeMetadata entity);

    @Query("SELECT * FROM episode_metadata WHERE enclosureUrl = :enclosureUrl")
    EpisodeMetadata getByUrl(String enclosureUrl);

    @Query("UPDATE episode_metadata SET useForHistory = 0")
    void clearAllHistory();

    @Query("SELECT * FROM episode_metadata WHERE isActive = 1 ORDER BY id ASC")
    LiveData<List<EpisodeMetadata>> getActiveObservable();

    @Query("SELECT * FROM episode_metadata WHERE isActive = 1 AND audioAbsolutePath IS NOT NULL ORDER BY id ASC")
    LiveData<List<EpisodeMetadata>> getPlayableObservable();


    @Query("SELECT * FROM episode_metadata WHERE isActive = 1 ORDER BY id ASC")
    List<EpisodeMetadata> getActive();

    @Query("SELECT * FROM episode_metadata WHERE id = :id LIMIT 1")
    EpisodeMetadata getById(long id);

    @Query("SELECT * FROM episode_metadata WHERE isActive = 1 AND contentLength = 0")
    List<EpisodeMetadata> getToDownload();

    @Query("UPDATE episode_metadata SET currentPos = :currentPos, isListenedTo = :isListenedTo WHERE id = :id")
    void updatePlaybackPosition(long id, int currentPos, boolean isListenedTo);

    @Query("UPDATE episode_metadata SET isActive = 0, currentPos = 0 WHERE id = :id")
    void deactivateById(long id);

    @Update
    void update(EpisodeMetadata entity);

    @Delete
    void delete(List<EpisodeMetadata> entities);
}
