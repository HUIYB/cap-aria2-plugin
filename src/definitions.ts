export interface Aria2Plugin {
  echo(options: { value: string }): Promise<{ value: string }>;
}
