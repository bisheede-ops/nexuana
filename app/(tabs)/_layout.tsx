import { Tabs } from 'expo-router';
import { MaterialCommunityIcons } from '@expo/vector-icons';

type IconName = React.ComponentProps<typeof MaterialCommunityIcons>['name'];

const icon = (name: IconName) =>
  ({ color, size }: { color: string; size: number }) => (
    <MaterialCommunityIcons name={name} color={color} size={size} />
  );

export default function TabsLayout() {
  return (
    <Tabs screenOptions={{ headerShown: false }}>
      <Tabs.Screen name="index" options={{ title: 'Songs', tabBarIcon: icon('music-note') }} />
      <Tabs.Screen name="albums" options={{ title: 'Albums', tabBarIcon: icon('album') }} />
      <Tabs.Screen name="artists" options={{ title: 'Artists', tabBarIcon: icon('account-music') }} />
      <Tabs.Screen name="playlists" options={{ title: 'Playlists', tabBarIcon: icon('playlist-music') }} />
    </Tabs>
  );
}
