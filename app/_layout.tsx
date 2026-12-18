import { Stack } from 'expo-router';

export default function RootLayout() {
  return (
    <Stack screenOptions={{ headerShown: false }}>
      <Stack.Screen name="now-playing" options={{ presentation: 'modal' }} />
      <Stack.Screen name="queue" options={{ presentation: 'modal' }} />
    </Stack>
  );
}