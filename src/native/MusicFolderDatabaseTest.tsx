
import React, { useEffect, useState } from 'react';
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
  SavedMusicFolder,
} from './MusicFolderManager';

export default function MusicFolderDatabaseTest() {
  const [folders, setFolders] = useState<SavedMusicFolder[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const loadFolders = async () => {
    try {
      setLoading(true);
      setError('');

      const savedFolders = await MusicFolderManager.getSavedFolders();
      setFolders(savedFolders);
    } catch (e) {
      setError(String(e));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadFolders();
  }, []);

  return (
    <View style={styles.container}>
      <Text style={styles.title}>Saved Music Folders</Text>

      <Button title="Refresh" onPress={loadFolders} />

      {loading && <ActivityIndicator />}

      {error !== '' && <Text>{error}</Text>}

      <Text>Total folders: {folders.length}</Text>

      <FlatList
        data={folders}
        keyExtractor={(item) => item.uri}
        renderItem={({ item }) => (
          <View style={styles.folder}>
            <Text style={styles.name}>{item.name}</Text>
            <Text numberOfLines={2}>{item.uri}</Text>
            <Text>
              Added: {new Date(item.dateAdded).toLocaleDateString()}
            </Text>
            <Text>
              Last scanned: {
                item.lastScanned === 0
                  ? 'Never'
                  : new Date(item.lastScanned).toLocaleString()
              }
            </Text>
          </View>
        )}
        ListEmptyComponent={
          !loading ? <Text>No saved folders found.</Text> : null
        }
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 20,
  },
  title: {
    fontSize: 22,
    fontWeight: 'bold',
    marginBottom: 16,
  },
  folder: {
    padding: 14,
    marginVertical: 8,
    backgroundColor: '#eeeeee',
    borderRadius: 10,
  },
  name: {
    fontSize: 17,
    fontWeight: 'bold',
  },
});
