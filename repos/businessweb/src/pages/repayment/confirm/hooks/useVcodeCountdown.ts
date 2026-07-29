import { useMemoizedFn } from '@shuhecomp/hooks';
import { useEffect, useRef } from 'react';

import { CountdownTimer } from '../utils/CountdownTimer';

interface UseVcodeCountdownOptions {
  /** 是否激活倒计时（通常绑定到验证码弹窗的显示状态） */
  isActive: boolean;
  /** 倒计时完成回调 */
  onComplete: () => void;
  /** 倒计时持续时间（秒） */
  duration?: number;
}

// 默认超时为5分钟
const DEFAULT_DURATION = 60 * 5;

/**
 * 验证码倒计时 Hook
 * 封装倒计时的创建、销毁和配置获取逻辑
 */
export const useVcodeCountdown = (options: UseVcodeCountdownOptions) => {
  const { isActive, onComplete, duration } = options;

  const timerRef = useRef<CountdownTimer | null>(null);
  const durationRef = useRef(duration || DEFAULT_DURATION);
  durationRef.current = duration || DEFAULT_DURATION;

  // 稳定的回调函数，内部调用最新的 onComplete
  const onCompleteCallback = useMemoizedFn(() => {
    onComplete();
  });

  // 管理倒计时的创建和销毁
  useEffect(() => {
    if (isActive) {
      // 创建并启动倒计时
      timerRef.current = new CountdownTimer({
        duration: durationRef.current,
        onComplete: onCompleteCallback,
      });
      timerRef.current.start();
    } else {
      // 销毁倒计时
      timerRef.current?.destroy();
      timerRef.current = null;
    }

    // 清理函数：组件卸载或依赖变化时销毁倒计时
    return () => {
      timerRef.current?.destroy();
      timerRef.current = null;
    };
  }, [isActive, onCompleteCallback]);

  /**
   * 手动销毁倒计时（用于特殊场景，如提交前需要停止倒计时）
   */
  const destroy = useMemoizedFn(() => {
    timerRef.current?.destroy();
    timerRef.current = null;
  });

  return {
    /** 倒计时实例 */
    timer: timerRef.current,
    /** 手动销毁 */
    destroy,
    /** 配置的时长 */
    duration: durationRef.current,
  };
};
