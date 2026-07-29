import { GetMembershipEntryInfoResponse } from '../../../Member/services';
import { ITrackCallback } from './track';

/**
 * 弹窗数据源
 */
export type IInsuranceModalData =
  GetMembershipEntryInfoResponse['data']['bottomWindowContent'];

/**
 * 弹窗组件 Props
 */
export interface InsuranceAddOnModalProps {
  visible: boolean;
  onClose: () => void;
  dataSource: IInsuranceModalData;
  trackFn?: ITrackCallback;
  /** 跳转外部页面后，页面再次可见时触发的回调 */
  onPageVisible?: () => void;
}

/**
 * 按钮配置
 */
export interface IButtonConfig {
  text?: string;
  imageUrl?: string;
  onClick: () => void;
  cornerMark?: string;
  suffixText?: string;
}

/**
 * 按钮布局配置
 */
export interface IButtonLayoutConfig {
  layout: string;
  submitButton: IButtonConfig;
  cancelButton?: IButtonConfig;
  showCloseIcon: boolean;
}
