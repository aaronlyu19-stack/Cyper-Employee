import type { CSSProperties, FC } from 'react';
import { useEffect, useRef, useState } from 'react';

import styles from './index.module.less';

interface MarqueeProps {
  /** 跑马灯文本内容 */
  text?: string;
}

/**
 * 跑马灯组件
 * 单行显示,文本超出容器宽度时循环滚动
 */
const Marquee: FC<MarqueeProps> = ({ text }) => {
  const wrapRef = useRef<HTMLDivElement>(null);
  const textRef = useRef<HTMLDivElement>(null);
  const [needScroll, setNeedScroll] = useState(false);
  const [duration, setDuration] = useState(0);

  useEffect(() => {
    if (!wrapRef.current || !textRef.current) return;

    const raf = requestAnimationFrame(() => {
      const wrapWidth = wrapRef.current?.offsetWidth;
      const textWidth = textRef.current?.scrollWidth;

      if (wrapWidth && textWidth && textWidth > wrapWidth) {
        setNeedScroll(true);
        // 速率:50px/s
        setDuration(textWidth / 50);
      }
    });

    return () => cancelAnimationFrame(raf);
  }, [text]);

  if (!text) return null;

  const textStyle: CSSProperties | undefined = needScroll
    ? { animationDuration: `${duration}s` }
    : undefined;

  return (
    <div className={styles.wrap} ref={wrapRef}>
      <div
        ref={textRef}
        className={needScroll ? styles.scroll : styles.text}
        style={textStyle}
      >
        {text}
      </div>
    </div>
  );
};

export default Marquee;
