
import React, { useState } from 'react';
import {
  View,
  Text,
  Button,
  FlatList,
  StyleSheet,
  ActivityIndicator,
} from 'react-native';

import {
  MusicFolderManager,
  MusicTrack,
} from './MusicFolderManager';

export default function MusicScannerTest() {
  const [tracks, setTracks] = useState<MusicTrack[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const scanMusic = async () => {
    try {
      setLoading(true);
      setError(null);

      const result = await MusicFolderManager.scanMusicFiles();

      setTracks(result);
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Music scan failed'
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <View style={styles.container}>
      <Text style={styles.title}>Music Scanner Test</Text>

      <Button
        title="Scan Music Files"
        onPress={scanMusic}
        disabled={loading}
      />

      {loading && <ActivityIndicator style={styles.loader} />}

      {error && <Text style={styles.error}>{error}</Text>}

      <Text style={styles.count}>
        Found {tracks.length} audio files
      </Text>

      <FlatList
        data={tracks}
        keyExtractor={(item) => item.uri}
        renderItem={({ item }) => (
            <View style={styles.track}>
                <Text style={styles.trackName}>{item.title}</Text>

                <Text style={styles.details}>
                Artist: {item.artist}
                </Text>

                <Text style={styles.details}>
                Album: {item.album}
                </Text>

                <Text style={styles.details}>
                Duration: {Math.floor(item.duration / 60000)}:
                {String(Math.floor((item.duration % 60000) / 1000)).padStart(2, '0')}
                </Text>

                <Text style={styles.details}>
                Track: {item.trackNumber || 'Unknown'}
                </Text>

                <Text style={styles.details}>
                Genre: {item.genre || 'Unknown'}
                </Text>

                <Text style={styles.details}>
                Year: {item.year || 'Unknown'}
                </Text>
            </View>
        )}
        ListEmptyComponent={
          !loading ? (
            <Text style={styles.empty}>
              No music files found. Select a music folder first.
            </Text>
          ) : null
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
  title: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#FFFFFF',
    marginBottom: 20,
  },
  loader: {
    margin: 20,
  },
  count: {
    color: '#FFFFFF',
    marginVertical: 20,
    fontSize: 16,
  },
  track: {
    padding: 14,
    backgroundColor: '#242424',
    borderRadius: 10,
    marginBottom: 10,
  },
  trackName: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: '600',
  },
  details: {
    color: '#AAAAAA',
    marginTop: 5,
  },
  empty: {
    color: '#AAAAAA',
    marginTop: 20,
  },
  error: {
    color: '#FF6B6B',
    marginTop: 15,
  },
});
