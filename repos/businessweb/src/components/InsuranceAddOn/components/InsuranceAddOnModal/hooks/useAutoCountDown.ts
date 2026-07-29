import { useCallback, useEffect, useRef, useState } from 'react';

// 纯函数：安全获取 document，SSR/非浏览器环境下返回 null
function getSafeDocument(): Document | null {
  if (typeof document === 'undefined') return null;
  if (typeof document.addEventListener !== 'function') return null;
  return document;
}

// 纯函数：判断页面是否处于隐藏状态（SSR 安全）
function isPageHidden(): boolean {
  const doc = getSafeDocument() as any;
  if (!doc) return false;
  // 某些极端环境可能不存在 hidden 属性，这里做额外保护
  if (typeof doc.hidden === 'boolean') {
    return doc.hidden;
  }
  return false;
}

interface UseAutoCountdownProps {
  /** 是否启用倒计时 */
  enabled: boolean;
  /** 倒计时秒数 */
  countdownSeconds?: number;
  /** 倒计时结束回调 */
  onCountdownEnd?: () => void;
}

interface UseAutoCountdownResult {
  /** 当前剩余秒数 */
  remainingSeconds: number;
  /** 是否正在倒计时中 */
  isCountingDown: boolean;
  /** 停止倒计时 */
  stopCountDown: () => void;
}

/**
 *
 * 提供一个可控制的倒计时功能，当启用时自动开始倒计时，倒计时结束后执行回调函数。
 *
 * @param {UseAutoCountdownProps} props - 倒计时配置参数
 * @param {boolean} props.enabled - 是否启用倒计时，为 false 时不会启动倒计时
 * @param {number} [props.countdownSeconds] - 倒计时秒数，必须大于 0 才会启动倒计时
 * @param {Function} [props.onCountdownEnd] - 倒计时结束时的回调函数
 *
 */
export function useAutoCountdown({
  enabled,
  countdownSeconds,
  onCountdownEnd,
}: UseAutoCountdownProps): UseAutoCountdownResult {
  const [remainingSeconds, setRemainingSeconds] = useState(0);
  const [isCountingDown, setIsCountingDown] = useState(false);
  const timerRef = useRef<NodeJS.Timeout | null>(null);
  const isCancelledRef = useRef(false);
  const isPausedRef = useRef(false);
  const currentSecondsRef = useRef(0);

  // 使用 ref 存储最新的回调函数，避免依赖变化导致倒计时重启
  const onCountdownEndRef = useRef(onCountdownEnd);

  useEffect(() => {
    onCountdownEndRef.current = onCountdownEnd;
  }, [onCountdownEnd]);

  // 停止倒计时的函数
  const stopCountDown = useCallback(() => {
    isCancelledRef.current = true;
    isPausedRef.current = false;
    if (timerRef.current) {
      clearTimeout(timerRef.current);
      timerRef.current = null;
    }
    setIsCountingDown(false);
  }, []);

  // 同步最新剩余秒数到 ref，用于可见性恢复时继续倒计时
  useEffect(() => {
    currentSecondsRef.current = remainingSeconds;
  }, [remainingSeconds]);

  useEffect(() => {
    // 如果未启用或者没有倒计时秒数，则不启动倒计时
    if (!enabled || !countdownSeconds || countdownSeconds <= 0) {
      return;
    }

    // 重置取消标记
    isCancelledRef.current = false;
    isPausedRef.current = false;

    // 初始化倒计时
    setRemainingSeconds(countdownSeconds);
    setIsCountingDown(true);
    currentSecondsRef.current = countdownSeconds;

    // 清除之前的定时器
    if (timerRef.current) {
      clearTimeout(timerRef.current);
    }

    // 使用 setTimeout 递归实现倒计时
    const startCountdown = (seconds: number) => {
      // 如果已被取消，不再继续倒计时
      if (isCancelledRef.current || isPausedRef.current) {
        return;
      }

      if (seconds <= 0) {
        setIsCountingDown(false);
        setRemainingSeconds(0);
        // 只有在未被取消的情况下才执行回调
        if (!isCancelledRef.current) {
          onCountdownEndRef.current?.();
        }
        return;
      }

      timerRef.current = setTimeout(() => {
        // 再次检查是否被取消
        if (isCancelledRef.current || isPausedRef.current) {
          return;
        }
        const nextSeconds = seconds - 1;
        setRemainingSeconds(nextSeconds);
        startCountdown(nextSeconds);
      }, 1000);
    };

    startCountdown(countdownSeconds);

    // 页面可见性变化时，隐藏则暂停，显示则恢复
    const visibilityHandler = () => {
      if (isPageHidden()) {
        // 暂停：清理当前计时器并标记暂停
        isPausedRef.current = true;
        if (timerRef.current) {
          clearTimeout(timerRef.current);
          timerRef.current = null;
        }
      } else if (!isCancelledRef.current && enabled) {
        // 恢复：在未取消、仍启用且剩余时间>0时继续
        const secondsToResume = currentSecondsRef.current;
        if (secondsToResume > 0) {
          isPausedRef.current = false;
          if (timerRef.current) {
            clearTimeout(timerRef.current);
            timerRef.current = null;
          }
          startCountdown(secondsToResume);
        }
      }
    };

    const doc = getSafeDocument();
    if (doc) {
      doc.addEventListener('visibilitychange', visibilityHandler);
    }

    // 清理函数
    return () => {
      if (timerRef.current) {
        clearTimeout(timerRef.current);
        timerRef.current = null;
      }

      if (doc) {
        doc.removeEventListener('visibilitychange', visibilityHandler);
      }
    };
  }, [enabled, countdownSeconds]);

  return {
    remainingSeconds,
    isCountingDown,
    stopCountDown,
  };
}
