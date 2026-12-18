import { View } from 'react-native';
import { Text } from 'react-native-paper';
import { Link } from 'expo-router';

export default function Songs() {
  return (
    <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center' }}>
      <Text variant="titleLarge">Songs</Text>
      <Link href="/library-test">Open Music Library Test</Link>
      <Link href="/folder-database-test">folder databaseTest</Link>
      <Link href="/test">Test</Link>



    </View>
  );
}
