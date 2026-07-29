/**
 * 动码弹窗组件 - 类型定义
 */

/**
 * 动码弹窗Props
 */
export interface MobileVcodePopupProps {
  /** 是否可见 */
  visible: boolean;
  /** 手机号 */
  mobile?: string;
  /** 错误信息（内联展示） */
  errorMsg?: string;
  /** 倒计时按钮文案（如 "59s" 或 "重新发送"） */
  countdownText?: string;
  /** 是否可以点击重发 */
  canResend?: boolean;
  /** 关闭回调 */
  onCancel: () => void;
  /** 确认回调 */
  onConfirm: (vcode: string) => void;
  /** 重新发送验证码回调 */
  onResend?: () => void;
  /** 验证码输入变化回调 */
  onVcodeChange?: (vcode: string) => void;
  /** 是否显示更换手机号入口 */
  showChangeMobile?: boolean;
}
