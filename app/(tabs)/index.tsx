import { View } from 'react-native';
import { Text } from 'react-native-paper';
import { Link } from 'expo-router';

export default function Songs() {
  return (
    <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center' }}>
      <Text variant="titleLarge">Songs</Text>
      <Link href="/library-test">Library Test</Link>
      <Link href="/folder-database-test">folder databaseTest</Link>
      <Link href="/music-folders">/music-folders Test</Link>
      <Link href="/music-scanner">/music-scanner Test</Link>
      <Link href="/database-test">database-test</Link>
      <Link href="/test">Test</Link>
      <Link href="/test">Test</Link>
      <Link href="/test">Test</Link>






    </View>
  );
}
