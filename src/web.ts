import { WebPlugin } from '@capacitor/core';

import type { Aria2Plugin } from './definitions';

export class Aria2Web extends WebPlugin implements Aria2Plugin {
  async echo(options: { value: string }): Promise<{ value: string }> {
    console.log('ECHO', options);
    return options;
  }
}
