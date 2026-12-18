
import React, { useState } from 'react';
import {
  View,
  Text,
  Button,
  StyleSheet,
} from 'react-native';

import { MusicFolderManager } from './MusicFolderManager';

export default function MusicDatabaseTest() {
  const [songCount, setSongCount] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const checkDatabase = async () => {
    try {
      setLoading(true);
      setError(null);

      const count = await MusicFolderManager.getSavedSongCount();
      setSongCount(count);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Database error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <View style={styles.container}>
      <Text style={styles.title}>Music Database Test</Text>

      <Text style={styles.count}>
        Saved songs: {songCount ?? 'Not checked'}
      </Text>

      <Button
        title={loading ? 'Checking...' : 'Check Database'}
        onPress={checkDatabase}
        disabled={loading}
      />

      {error && <Text style={styles.error}>{error}</Text>}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    padding: 24,
    gap: 16,
  },
  title: {
    fontSize: 24,
    fontWeight: 'bold',
  },
  count: {
    fontSize: 20,
  },
  error: {
    color: 'red',
    textAlign: 'center',
  },
});

