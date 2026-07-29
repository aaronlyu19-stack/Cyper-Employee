import CopilotRecord from '@shuhe/copilot-record';
import ShuheAPI from '@shuhejs/shuheapi';

const appName = APP_NAME;

const WHITE_LIST = [
  // 待还页
  `/${appName}/repayment`,
  // 全部账单页
  `/${appName}/repayment-allBill`,
  // 月账单页
  `/${appName}/repayment-monthBill`,
  // 还款支付页
  `/${appName}/repayment-confirm`,
  // 还款结果页
  `/${appName}/repayment-result`,
  // 对公还款页
  `/${appName}/repayment-public`,
  // 协商还款页
  `/${appName}/repayment-negotiateDetail`,
  // 借还记录页
  `/${appName}/tradeRecord`,
  // 借款详情页
  `/${appName}/tradeRecord-loanDetail`,
  // 还款详情页
  `/${appName}/tradeRecord-repayDetail`,
  // 逾期影响页
  `/${appName}/tradeRecord-overdueImpact`,
  // 借款明细页
  `/${appName}/tradeRecord-loanInfo`,
  // 已使用优惠券明细页
  `/${appName}/tradeRecord-couponInfo`,
];

/**
 * 获取路径的所有可能的匹配形式
 * @param basePath - 基础路径，如 /appName/repayment
 * @returns 返回包含所有匹配形式的数组
 */
const getPathVariants = (basePath: string): string[] => [
  basePath, // 原始路径
  `${basePath}/`, // 带斜杠的路径
  `${basePath}/index.html`, // 带 index.html 的路径,离线包里会出现
];

/**
 * 检查当前页面是否需要录制
 * @returns 是否需要录制
 */
const isNeedCopilotRecord = (): boolean => {
  const pagePathName = window.location?.pathname || '';
  // 检查当前路径是否匹配白名单中任意路径的任意变体
  return WHITE_LIST.some((path) =>
    getPathVariants(path).includes(pagePathName),
  );
};

/**
 * 初始化 Copilot 录制功能
 * @description 根据当前页面路径判断是否需要录制，如果需要则初始化录制功能
 * @throws {Error} 初始化过程中可能抛出错误，错误会被捕获并上报
 */
export const initCopilotRecord = (): void => {
  if (!isNeedCopilotRecord()) {
    return;
  }

  const { p_u = '', r_c = '' } = ShuheAPI.allParams();

  const initOptions = {
    p_u,
    r_c,
    isProd: UI_RUNTIME_ENV === 'prod',
  };

  try {
    const recorder = new CopilotRecord(initOptions, ShuheAPI);
    recorder.creatCopilotRecord();
  } catch (error) {
    ShuheAPI.debugTrack({
      eventName: `${appName}_copilot_record_init_error`,
      eventParams: {
        error,
        initOptions,
      },
    });
  }
};
