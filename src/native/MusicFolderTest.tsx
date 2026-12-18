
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
  MusicFolder,
} from './MusicFolderManager';

export default function MusicFolderTest() {
  const [folders, setFolders] = useState<MusicFolder[]>([]);
  const [loading, setLoading] = useState(false);

  async function loadFolders() {
    try {
      const result = await MusicFolderManager.getFolders();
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

  async function deleteFolder(uri: string) {
    try {
      await MusicFolderManager.removeFolder(uri);
      await loadFolders();
    } catch (error) {
      Alert.alert('Error', String(error));
    }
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
