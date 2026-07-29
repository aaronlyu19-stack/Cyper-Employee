import { useMemoizedFn } from '@shuhecomp/hooks';
import { useEffect, useRef, useState } from 'react';

type ICallback = (visible: boolean) => void;

/**
 * @description 监听页面可见性变化的自定义 Hook
 * @returns isVisible - 页面是否可见
 * @returns onVisibilityChange - 注册页面可见性变化的回调函数
 */
export const usePageVisibility = () => {
  const [isVisible, setIsVisible] = useState(!document.hidden);
  const callbackRef = useRef<ICallback | null>(null);

  useEffect(() => {
    const handleVisibilityChange = () => {
      const visible = !document.hidden;
      setIsVisible(visible);

      // 如果注册了回调函数，则执行
      if (callbackRef.current) {
        callbackRef.current(visible);
      }
    };

    document.addEventListener('visibilitychange', handleVisibilityChange);

    return () => {
      document.removeEventListener('visibilitychange', handleVisibilityChange);
    };
  }, []);

  const onVisibilityChange = useMemoizedFn((callback: ICallback) => {
    callbackRef.current = callback;
  });

  return { isVisible, onVisibilityChange };
};
