/**
 * SubmitButton 组件类型定义
 */

export interface SubmitButtonProps {
  /** 按钮文案 */
  text?: string;
  /** 是否加载中 */
  loading?: boolean;
  /** 点击事件 */
  onClick?: () => void;
  /** 自定义类名 */
  className?: string;
  /** 底部提示文案 */
  tips?: string;
}
