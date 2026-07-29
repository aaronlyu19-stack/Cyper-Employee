interface CountdownTimerOptions {
  /** 倒计时时长（秒） */
  duration: number;
  /** 倒计时结束回调 */
  onComplete?: () => void;
  /** 每秒倒计时回调 */
  onTick?: (remainingTime: number) => void;
  /** 是否自动启动 */
  autoStart?: boolean;
}

/**
 * 纯倒计时模块
 */
export class CountdownTimer {
  /** 倒计时总时长（秒） */
  private duration: number;
  /** 剩余时间（秒） */
  private remainingTime: number;
  /** 是否正在运行 */
  private isRunning: boolean;
  /** 是否已完成 */
  private isCompleted: boolean;
  /** 定时器 */
  private timer: ReturnType<typeof setInterval> | null;
  /** 回调函数 */
  private onComplete?: () => void;
  private onTick?: (remainingTime: number) => void;

  constructor(options: CountdownTimerOptions) {
    const { duration, onComplete, onTick, autoStart = false } = options;

    this.duration = duration;
    this.remainingTime = duration;
    this.isRunning = false;
    this.isCompleted = false;
    this.timer = null;
    this.onComplete = onComplete;
    this.onTick = onTick;

    if (autoStart) {
      this.start();
    }
  }

  /**
   * 启动倒计时
   */
  start(): void {
    if (this.isRunning) {
      console.warn('倒计时已在运行中');
      return;
    }

    if (this.isCompleted) {
      console.warn('倒计时已完成，请先重置');
      return;
    }

    this.isRunning = true;

    this.timer = setInterval(() => {
      this.tick();
    }, 1000);
  }

  /**
   * 每秒执行
   */
  private tick(): void {
    this.remainingTime -= 1;

    // 触发回调
    this.onTick?.(this.remainingTime);

    // 倒计时结束
    if (this.remainingTime <= 0) {
      this.complete();
    }
  }

  /**
   * 倒计时完成
   */
  private complete(): void {
    this.isCompleted = true;
    this.isRunning = false;
    this.stop();
    this.onComplete?.();
  }

  /**
   * 暂停倒计时
   */
  pause(): void {
    if (!this.isRunning) {
      return;
    }
    this.isRunning = false;
    this.clearTimer();
  }

  /**
   * 恢复倒计时
   */
  resume(): void {
    if (this.isRunning || this.isCompleted) {
      return;
    }
    this.start();
  }

  /**
   * 停止倒计时
   */
  stop(): void {
    this.isRunning = false;
    this.clearTimer();
  }

  /**
   * 重置倒计时
   */
  reset(): void {
    this.stop();
    this.remainingTime = this.duration;
    this.isCompleted = false;
  }

  /**
   * 重置并启动
   */
  restart(): void {
    this.reset();
    this.start();
  }

  /**
   * 清理定时器
   */
  private clearTimer(): void {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = null;
    }
  }

  /**
   * 销毁实例
   */
  destroy(): void {
    this.stop();
    this.onComplete = undefined;
    this.onTick = undefined;
  }

  /**
   * 设置新的时长并重置
   */
  setDuration(duration: number): void {
    this.stop();
    this.duration = duration;
    this.remainingTime = duration;
    this.isCompleted = false;
  }

  /**
   * 获取剩余时间（秒）
   */
  getRemainingTime(): number {
    return this.remainingTime;
  }

  /**
   * 获取总时长（秒）
   */
  getDuration(): number {
    return this.duration;
  }

  /**
   * 是否正在运行
   */
  getIsRunning(): boolean {
    return this.isRunning;
  }

  /**
   * 是否已完成
   */
  getIsCompleted(): boolean {
    return this.isCompleted;
  }

  /**
   * 获取已用时间（秒）
   */
  getElapsedTime(): number {
    return this.duration - this.remainingTime;
  }

  /**
   * 获取进度百分比（0-100）
   */
  getProgress(): number {
    return ((this.duration - this.remainingTime) / this.duration) * 100;
  }

  /**
   * 格式化剩余时间为 mm:ss
   */
  getFormattedTime(): string {
    const minutes = Math.floor(this.remainingTime / 60);
    const seconds = this.remainingTime % 60;
    return `${minutes.toString().padStart(2, '0')}:${seconds
      .toString()
      .padStart(2, '0')}`;
  }

  /**
   * 格式化剩余时间为 hh:mm:ss
   */
  getFormattedTimeWithHours(): string {
    const hours = Math.floor(this.remainingTime / 3600);
    const minutes = Math.floor((this.remainingTime % 3600) / 60);
    const seconds = this.remainingTime % 60;
    return `${hours.toString().padStart(2, '0')}:${minutes
      .toString()
      .padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
  }

  /**
   * 格式化剩余时间为中文
   */
  getFormattedTimeChinese(): string {
    const minutes = Math.floor(this.remainingTime / 60);
    const seconds = this.remainingTime % 60;
    if (minutes > 0) {
      return `${minutes}分${seconds}秒`;
    }
    return `${seconds}秒`;
  }
}
