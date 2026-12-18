
import React, { useEffect, useState } from 'react';
import {
  View,
  Text,
  Button,
  FlatList,
  StyleSheet,
  Alert,
} from 'react-native';

import {
  MusicFolderManager,
  SavedMusicFolder,
} from './MusicFolderManager';

export default function MusicFolderTest() {
  const [folders, setFolders] = useState<SavedMusicFolder[]>([]);
  const [loading, setLoading] = useState(false);
  const [scanning, setScanning] = useState(false);
  const [songCount, setSongCount] = useState(0);

  async function loadFolders() {
    try {
      const result = await MusicFolderManager.getSavedFolders();
      setFolders(result);
    } catch (error) {
      Alert.alert('Error', String(error));
    }
  }

  async function addFolder() {
    try {
      setLoading(true);

      const folder = await MusicFolderManager.pickFolder();

      if (folder) {
        await loadFolders();
        Alert.alert('Folder selected', folder.name);
      }
    } catch (error) {
      Alert.alert('Folder error', String(error));
    } finally {
      setLoading(false);
    }
  }

  async function scanMusic() {
    try {
      setScanning(true);

      const tracks = await MusicFolderManager.scanMusicFiles();

      const count = await MusicFolderManager.getSavedSongCount();
      setSongCount(count);

      Alert.alert(
        'Scan complete',
        `Found ${tracks.length} music files.\n${count} songs saved in your library.`
      );

      await loadFolders();
    } catch (error) {
      Alert.alert('Scan error', String(error));
    } finally {
      setScanning(false);
    }
  }

  async function deleteFolder(uri: string) {
    try {
      await MusicFolderManager.removeFolder(uri);
      await loadFolders();
    } catch (error) {
      Alert.alert('Error', String(error));
    }
  }

  function formatLastScanned(timestamp: number): string {
    if (!timestamp || timestamp === 0) {
      return 'Never scanned';
    }

    return new Date(timestamp).toLocaleString();
  }

  useEffect(() => {
    loadFolders();
  }, []);

  return (
    <View style={styles.container}>
      <Text style={styles.title}>Music folders</Text>

      <Button
        title={loading ? 'Opening...' : 'Add music folder'}
        onPress={addFolder}
        disabled={loading}
      />
      <Button
        title={scanning ? 'Scanning...' : 'Scan music'}
        onPress={scanMusic}
        disabled={scanning || loading}
      />

      <Text style={{ marginVertical: 12 }}>
        Songs in library: {songCount}
      </Text>

      <FlatList
        data={folders}
        keyExtractor={(item) => item.uri}
        ListEmptyComponent={
          <Text style={styles.empty}>No folders selected.</Text>
        }
        renderItem={({ item }) => (
          <View style={styles.folder}>
            <View style={styles.info}>
              <Text style={styles.name}>{item.name}</Text>
              <Text style={styles.uri}>Last scanned: {formatLastScanned(item.lastScanned)}</Text>
              <Text style={styles.uri} numberOfLines={2}>
                {item.uri}
              </Text>
            </View>

            <Button
              title="Remove"
              onPress={() => deleteFolder(item.uri)}
            />
          </View>
        )}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 20,
    paddingTop: 60,
  },
  title: {
    fontSize: 24,
    fontWeight: 'bold',
    marginBottom: 24,
  },
  folder: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingVertical: 16,
    borderBottomWidth: StyleSheet.hairlineWidth,
    borderBottomColor: '#888',
  },
  info: {
    flex: 1,
    marginRight: 12,
  },
  name: {
    fontSize: 16,
    fontWeight: '600',
  },
  uri: {
    fontSize: 11,
    marginTop: 4,
    color: '#888',
  },
  empty: {
    marginTop: 24,
    color: '#888',
  },
});
