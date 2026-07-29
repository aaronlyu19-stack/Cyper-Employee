const randomString = '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ';

const random = (size) => {
  const result: number[] = [];
  while (size-- > 0) {
    result.push(Math.floor(Math.random() * 256));
  }
  return result;
};

export const uuid = (size = 21, url = randomString) => {
  let id = '';
  let bytes: number[] = [];
  const len = url.length - 1;
  if (typeof crypto !== 'undefined' && crypto.getRandomValues) {
    // @ts-ignore
    bytes = crypto.getRandomValues(new Uint8Array(size));
  } else {
    bytes = random(size);
  }
  while (size-- > 0) {
    id += url[bytes[size] & len] as string;
  }
  return id;
};
