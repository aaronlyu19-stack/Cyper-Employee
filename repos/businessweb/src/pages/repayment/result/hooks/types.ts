import type { IRepayStatus } from '../constants';
import type {
  IButtonInfo,
  IRepayResultSuccessInfo,
  ISoldRepayResultData,
} from '../types';

/** REPAY_RESULT 映射值 */
export interface IResultObj {
  name?: string;
  icon?: string;
  headImg?: string;
}

/**
 * 缓存取回后组装的数据源
 * 只包含结果页实际需要的字段；初始为空对象，异步加载后填充
 */
export type ICooperationResultDataSource = Partial<
  Pick<
    ISoldRepayResultData,
    | 'status'
    | 'repayLogId'
    | 'buttonInfo'
    | 'repayResultInfo'
    | 'repayResultWaitingTimeInfo'
    | 'describe'
  >
>;

/** 成功信息（传给 RepayResult 组件） */
export interface ICooperationSuccessInfo {
  repayResultSuccessInfo?: IRepayResultSuccessInfo;
  isSuccess?: boolean;
}

/** 重置后的结果信息 */
export interface IResetResultInfo {
  status: IRepayStatus;
  describe?: string;
}

/** 状态处理器的上下文 */
export interface IStatusHandlerContext {
  cachedData: ICooperationResultDataSource;
  countdown: number | null;
  isHandling: boolean;
}

/** 状态处理器的返回值 */
export interface IStatusHandlerResult {
  resultInfo: IResetResultInfo;
  buttons: IButtonInfo[];
  successInfo?: ICooperationSuccessInfo;
  terminal: boolean;
}
