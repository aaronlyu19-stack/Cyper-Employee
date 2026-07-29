import { useMemo, useState } from 'react';

import { computeDate } from '@/pages/tradeRecord/loanDetail/utils';

import { ARROW_ICON, EMPTY_ICON } from '../../../images';
import styles from './style.less';

// 还款计划条目状态
export const REPAY_PLAN_STATUS_MAP = {
  CLEAR: 'PAY_OFF', // 已结清
  REPAYING: 'REPAYING', // 还款中
  PROCESSING: 'LOAN_PROCESSING', // 借款处理中
  OVERDATE: 'EXCEED', // 已逾期
  FAILED: 'FAILED', // 借款失败
};

const AmcDetailList = (props: any) => {
  const { dataSource = {}, loadingEnd = false } = props;
  const [planExpand, setPlanExpand] = useState(false);

  const { repayPlanInfoItem = [] } = dataSource;

  const handlePlanExpandClick = () => {
    setPlanExpand(!planExpand);
  };

  const renderPlanItem = (
    item: any,
    index: number,
    isLast: boolean,
    allInfo: any,
  ) => {
    const {
      stageStr = '-',
      repayAmtStr = '-',
      repayDate = '-',
      feeDetailsDesc,
      rebateAmtDesc,
      repayDateTag,
      discountTag,
      planRepayStatus, // 当前分期还款状态
      // 其他费用说明文案
      // feeExplanation,
    } = item;
    const isOverDate = [REPAY_PLAN_STATUS_MAP.OVERDATE].includes(
      planRepayStatus,
    );
    const isClear = [REPAY_PLAN_STATUS_MAP.CLEAR].includes(planRepayStatus);
    return (
      <div
        className={`${styles.repayPlanItem}`}
        key={`plan_${index}`}
        style={{ paddingBottom: isLast ? '15px' : '' }}
      >
        <div className={styles.left}>
          <div className={styles.leftMain}>{stageStr}</div>
          <div className={styles.leftSub}>
            {computeDate(repayDate, index, allInfo)}
          </div>
        </div>
        <div className={styles.center}>
          <div
            className={`${styles.centerLine} ${
              isLast ? styles.centerLineLast : ''
            }`}
          />
          <div className={styles.centerCircle}>
            <div className={styles.centerCircleInner} />
          </div>
        </div>
        <div className={styles.right}>
          <div className={styles.rightMain}>
            <span className={styles.rightMainAmt}>{repayAmtStr}</span>
            {!!repayDateTag && (
              <span
                className={`${styles.rightMainTag} ${
                  isOverDate ? styles.rightMainTagWarn : ''
                }`}
              >
                {repayDateTag}
              </span>
            )}
            {!!discountTag && (
              <span
                className={`${styles.rightMainTag} ${styles.rightMainTagSolid}`}
              >
                {discountTag}
              </span>
            )}
            {isClear && (
              <span
                className={`${styles.rightMainTag} ${styles.rightMainTagIgnore}`}
              >
                已支付
              </span>
            )}
          </div>
          {!!feeDetailsDesc && (
            <div className={`${styles.rightDesc}`}>
              <div
                className={`${styles.rightDesc}`}
                dangerouslySetInnerHTML={{
                  __html: feeDetailsDesc,
                }}
              />
            </div>
          )}
          {!!rebateAmtDesc && (
            <div
              className={`${styles.rightDesc}`}
              dangerouslySetInnerHTML={{
                __html: rebateAmtDesc,
              }}
            />
          )}
          {!isLast && <div className={styles.rightDescBottomSpace} />}
        </div>
      </div>
    );
  };

  const renderNoDataView = () => {
    if (!repayPlanInfoItem?.length && loadingEnd) {
      return (
        <div className={styles.emptySpace}>
          <img src={EMPTY_ICON} />
          <span>暂无数据</span>
        </div>
      );
    }
    return null;
  };

  // 依据展开状态获取当前实际的展示计划列表
  const [visiblePlanList, clearStage] = useMemo(() => {
    let currentClearStage = '';
    const unclearStage = repayPlanInfoItem?.findIndex(
      (item: any) => item?.planRepayStatus !== REPAY_PLAN_STATUS_MAP.CLEAR,
    );
    if (unclearStage < 0) {
      // 都结清
      currentClearStage = `1-${repayPlanInfoItem?.length}`;
    } else if (unclearStage === 0) {
      // 无结清
      currentClearStage = '';
    } else if (unclearStage === 1) {
      // 第一期结清
      currentClearStage = `1`;
    } else {
      // 多期结清
      currentClearStage = `1-${unclearStage}`;
    }
    if (planExpand) {
      return [repayPlanInfoItem, currentClearStage];
    }
    const unClearPlan = repayPlanInfoItem?.filter((item: any) => {
      return ![REPAY_PLAN_STATUS_MAP.CLEAR].includes(item?.planRepayStatus);
    });
    return [unClearPlan, currentClearStage];
  }, [repayPlanInfoItem, planExpand]);

  return (
    <div className={styles.repayTabBox}>
      <div className={styles.repayDetailListContainer}>
        <div className={styles.repayDetailList}>
          {renderNoDataView()}
          {repayPlanInfoItem?.length ? (
            <>
              <div className={styles.repayExpandBox}>
                <div
                  className={`${styles.repayExpand} ${
                    clearStage ? '' : styles.repayExpandEmpty
                  }`}
                  onClick={handlePlanExpandClick}
                >
                  {!!clearStage && (
                    <>
                      第{clearStage}期已还清 {planExpand ? '收起' : '展开'}
                      <img
                        // onClick={handlePlanExpandClick}
                        src={ARROW_ICON}
                        className={`${styles.repayExpandIcon} ${
                          planExpand ? styles.repayExpandIconReverse : ''
                        }`}
                      />
                    </>
                  )}
                </div>
              </div>
              {visiblePlanList?.map(
                (item: any, index: number) =>
                  renderPlanItem(
                    item,
                    index,
                    index === visiblePlanList?.length - 1,
                    visiblePlanList,
                  ), // 传入visiblePlanList，用来判断展示的还款日是否需要‘年’
              )}
            </>
          ) : null}
        </div>
      </div>
    </div>
  );
};

export default AmcDetailList;
