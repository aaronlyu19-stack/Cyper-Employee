/**
 * 按钮布局类型枚举
 */
export const ButtonLayoutType = {
  /** 右上关闭 */
  YSGB: 'ysgb',
  /** 上开下关 */
  SKXG: 'skxg',
} as const;

/**
 * 倒计时类型枚举
 */
export const CountdownDisplayType = {
  /** 角标显示 */
  BADGE: 'BADGE',
  /** 按钮内部显示 */
  MERGE_WITH_BUTTON: 'MERGE_WITH_BUTTON',
} as const;

/**
 * 支持倒计时的按钮布局类型
 */
export const COUNTDOWN_SUPPORTED_LAYOUTS: string[] = [
  ButtonLayoutType.YSGB,
  ButtonLayoutType.SKXG,
];

/**
 * 默认按钮布局类型
 */
export const DEFAULT_BUTTON_LAYOUT = ButtonLayoutType.YSGB;
