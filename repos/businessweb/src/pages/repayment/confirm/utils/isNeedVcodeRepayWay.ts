import { REPAY_WAY } from '../../contant';

export const isNeedVcodeRepayWay = (way: string): boolean =>
  way !== REPAY_WAY.wechat &&
  way !== REPAY_WAY.public &&
  way !== REPAY_WAY.alipay;
