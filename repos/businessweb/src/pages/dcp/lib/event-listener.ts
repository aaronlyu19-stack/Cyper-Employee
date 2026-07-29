/**
 * @description: 保存 所有事件监听，用以清除
 */
export const EVENT_LISTENER = (function () {
  let i = 1;
  let listeners = {};

  return {
    addEventListener: (element, event, handler, capture = false) => {
      element.addEventListener(event, handler, capture);
      listeners[i] = { element, event, handler, capture };
      return i++;
    },
    removeEventListener: (id) => {
      const curListener = listeners[id];
      if (!curListener) {
        return;
      }
      const { element, event, handler, capture } = curListener;
      element.removeEventListener(event, handler, capture);
      delete listeners[id];
    },
    get: () => listeners,
  };
})();
