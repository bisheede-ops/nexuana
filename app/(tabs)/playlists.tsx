import { View, Button } from 'react-native';
import { Text } from 'react-native-paper';
import { router } from 'expo-router';

export default function Playlists() {
  return (
    <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center' }}>
      <Text variant="titleLarge">Playlists</Text>
      <Button
        title="Manage Music Folders"
        onPress={() => router.push('/music-folders')}
      />
      <Button
        title="Manage Music Folders"
        onPress={() => router.push('/settings')}
      />
      <Button
        title="Manage Music Folders"
        onPress={() => router.push('/now-playing')}
      />
      <Button
        title="Manage Music Folders"
        onPress={() => router.push('/queue')}
      />
    </View>
  );
}
