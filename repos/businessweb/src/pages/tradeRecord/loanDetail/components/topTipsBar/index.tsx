import { useEffect, useRef, useState } from 'react';

import styles from './style.less';

const iconNode = (
  <svg
    className={styles.topTipsBtnArrow}
    xmlns="http://www.w3.org/2000/svg"
    width="14"
    height="14"
    viewBox="0 0 14 14"
    fill="none"
  >
    <rect opacity="0.01" width="14" height="14" fill="black" />
    <path
      d="M9.85827 7.01666C9.85827 7.20416 9.79993 7.32916 9.68327 7.45416L5.13327 12.3292C4.89993 12.5792 4.54993 12.5792 4.3166 12.3292C4.08327 12.0792 4.08327 11.7042 4.3166 11.4542L8.45827 7.01666L4.3166 2.57916C4.08327 2.32916 4.08327 1.95416 4.3166 1.70416C4.54993 1.45416 4.89993 1.45416 5.13327 1.70416L9.68327 6.57916C9.79993 6.70416 9.85827 6.82916 9.85827 7.01666Z"
      fill="#E02020"
    />
  </svg>
);

interface ITopTipsBarProps {
  topTips?: {
    title: string;
    buttonText?: string;
  };
  onButtonClick: () => void;
}

const TopTipsBar = (props: ITopTipsBarProps) => {
  const { topTips, onButtonClick } = props;

  const topTipsTextRef = useRef<HTMLDivElement>(null);
  const wrapperRef = useRef<HTMLDivElement>(null);
  const [needScroll, setNeedScroll] = useState(false);

  useEffect(() => {
    if (topTipsTextRef.current && wrapperRef.current && topTips?.title) {
      // 延迟检测，确保 DOM 渲染完成
      const timer = setTimeout(() => {
        if (topTipsTextRef.current && wrapperRef.current) {
          const textWidth = topTipsTextRef.current.scrollWidth;
          const containerWidth = wrapperRef.current.offsetWidth;
          console.log(
            'textWidth:',
            textWidth,
            'containerWidth:',
            containerWidth,
          );
          setNeedScroll(textWidth > containerWidth);
        }
      }, 100);
      return () => clearTimeout(timer);
    }
  }, [topTips?.title]);

  if (!topTips?.title) return null;

  return (
    <div className={styles.topTipsBar}>
      <div
        ref={wrapperRef}
        className={`${styles.topTipsTextWrapper} ${
          needScroll ? styles.scrolling : ''
        }`}
        onClick={onButtonClick}
      >
        <div className={styles.topTipsText} ref={topTipsTextRef}>
          {topTips.title}
          {needScroll && <span className={styles.separator}> </span>}
          {needScroll && topTips.title}
        </div>
      </div>
      <div className={styles.topTipsBtn} onClick={onButtonClick}>
        {topTips.buttonText || '前往处理'}
        {iconNode}
      </div>
    </div>
  );
};

export default TopTipsBar;
