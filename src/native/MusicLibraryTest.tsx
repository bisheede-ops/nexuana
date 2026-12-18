
import React, { useEffect, useState } from 'react';
import {
  View,
  Text,
  FlatList,
  StyleSheet,
  ActivityIndicator,
  Button,
} from 'react-native';

import {
  MusicFolderManager,
  MusicTrack,
} from './MusicFolderManager';

export default function MusicLibraryTest() {
  const [songs, setSongs] = useState<MusicTrack[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadSongs = async () => {
    try {
      setLoading(true);
      setError(null);

      const savedSongs = await MusicFolderManager.getSavedSongs();
      setSongs(savedSongs);
    } catch (e) {
      setError(
        e instanceof Error ? e.message : 'Failed to load songs'
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadSongs();
  }, []);

  if (loading) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" />
        <Text>Loading music library...</Text>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <Text style={styles.heading}>Nexuana Music Library</Text>

      <Text style={styles.count}>
        {songs.length} songs saved
      </Text>

      <Button title="Refresh Library" onPress={loadSongs} />

      {error && <Text style={styles.error}>{error}</Text>}

      <FlatList
        data={songs}
        keyExtractor={(item) => item.uri}
        renderItem={({ item }) => (
          <View style={styles.song}>
            <Text style={styles.title}>{item.title}</Text>
            <Text style={styles.artist}>{item.artist}</Text>
            <Text style={styles.album}>{item.album}</Text>
          </View>
        )}
        ListEmptyComponent={
          <Text style={styles.empty}>No saved songs found.</Text>
        }
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 20,
    backgroundColor: '#121212',
  },
  center: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    gap: 12,
  },
  heading: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#FFFFFF',
    marginBottom: 8,
  },
  count: {
    color: '#BBBBBB',
    marginBottom: 16,
  },
  song: {
    paddingVertical: 14,
    borderBottomWidth: 1,
    borderBottomColor: '#333333',
  },
  title: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: '600',
  },
  artist: {
    color: '#BBBBBB',
    marginTop: 4,
  },
  album: {
    color: '#888888',
    fontSize: 12,
    marginTop: 3,
  },
  empty: {
    color: '#FFFFFF',
    textAlign: 'center',
    marginTop: 30,
  },
  error: {
    color: '#FF6666',
    marginVertical: 10,
  },
});

