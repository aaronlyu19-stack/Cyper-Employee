export * from './chooseImage';
export * from './className';
export * from './formatTimestamp';
export * from './getSystemInfoSync';
export * from './pageScrollTo';
export * from './uuid';

export function throttle(fn, threshold = 250, scope?) {
  let lastTime = 0;
  let deferTimer: ReturnType<typeof setTimeout>;
  return function (...args) {
    const context = scope || this;
    const now = Date.now();
    if (now - lastTime > threshold) {
      fn.apply(this, args);
      lastTime = now;
    } else {
      clearTimeout(deferTimer);
      deferTimer = setTimeout(() => {
        lastTime = now;
        fn.apply(context, args);
      }, threshold);
    }
  };
}

export function debounce(fn, ms = 250, scope?) {
  let timer: ReturnType<typeof setTimeout>;

  return function (...args) {
    const context = scope || this;
    clearTimeout(timer);
    timer = setTimeout(() => {
      fn.apply(context, args);
    }, ms);
  };
}
