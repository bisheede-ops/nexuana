
import { NativeModules } from 'react-native';

export interface MusicFolder {
  uri: string;
  name: string;
}

export interface MusicTrack {
  uri: string;
  name: string;
  folderName: string;
  mimeType: string | null;
  size: number;
}

interface NativeMusicFolderModule {
  pickFolder(): Promise<MusicFolder | null>;
  getFolders(): Promise<MusicFolder[]>;
  removeFolder(uri: string): Promise<boolean>;
  checkFolderAccess(uri: string): Promise<boolean>;

  scanMusicFiles(): Promise<MusicTrack[]>;
}

const MusicFolder =
  NativeModules.MusicFolder as NativeMusicFolderModule | undefined;

if (!MusicFolder) {
  throw new Error(
    'MusicFolder native module not found. Rebuild the Android application.'
  );
}

export const MusicFolderManager = {
  pickFolder: (): Promise<MusicFolder | null> =>
    MusicFolder.pickFolder(),

  getFolders: (): Promise<MusicFolder[]> =>
    MusicFolder.getFolders(),

  removeFolder: (uri: string): Promise<boolean> =>
    MusicFolder.removeFolder(uri),

  checkFolderAccess: (uri: string): Promise<boolean> =>
    MusicFolder.checkFolderAccess(uri),

  scanMusicFiles: (): Promise<MusicTrack[]> =>
    MusicFolder.scanMusicFiles(),
};
