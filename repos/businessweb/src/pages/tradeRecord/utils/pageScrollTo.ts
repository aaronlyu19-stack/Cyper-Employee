let timer: ReturnType<typeof setTimeout>;
const FRAME_DURATION = 17;

/**
 * ease-in-out的函数
 * @param t 0-1的数字
 */
const easeInOut = (t: number) =>
  t < 0.5 ? 4 * t * t * t : (t - 1) * (2 * t - 2) * (2 * t - 2) + 1;

const getTimingFunc = (easeFunc: Function, frameCnt: number) => {
  return (x: number) => {
    if (frameCnt <= 1) {
      return easeFunc(1);
    }
    const t = x / (frameCnt - 1);
    return easeFunc(t);
  };
};

/**
 * 将页面滚动到目标位置
 */
export const pageScrollTo = ({
  scrollTop = 0,
  selector = '',
  offsetTop = 0,
  duration = 300,
}) => {
  let scrollFunc: Function;
  return new Promise(() => {
    try {
      const el: HTMLDivElement | null =
        document.querySelector('#app') ||
        document.querySelector('#App') ||
        (document.querySelector('#root') as HTMLDivElement);

      if (!scrollFunc) {
        if (el) {
          scrollFunc = (pos) => {
            if (pos === undefined) {
              return el.scrollTop;
            } else {
              el.scrollTop = pos;
            }
          };
        } else {
          scrollFunc = (pos) => {
            if (pos === undefined) {
              return window.pageYOffset;
            } else {
              window.scrollTo(0, pos);
            }
          };
        }
      }

      if (scrollTop && selector) {
        console.warn(
          '"scrollTop" 或 "selector" 建议只设一个值，全部设置会忽略selector',
        );
      }
      const from = scrollFunc();
      let to: number;
      if (selector) {
        const ele = document.querySelector(selector) as HTMLElement;
        to = (ele?.offsetTop || 0) + offsetTop;
      } else {
        to = typeof scrollTop === 'number' ? scrollTop : 0;
      }
      const delta = to - from;

      const frameCnt = duration / FRAME_DURATION;
      const easeFunc = getTimingFunc(easeInOut, frameCnt);

      const scroll = (frame = 0) => {
        const dest = from + delta * easeFunc(frame);
        scrollFunc(dest);
        if (frame < frameCnt) {
          timer && clearTimeout(timer);
          timer = setTimeout(() => {
            scroll(frame + 1);
          }, FRAME_DURATION);
        }
      };
      scroll();
    } catch (e) {
      console.log(e);
    }
  });
};
