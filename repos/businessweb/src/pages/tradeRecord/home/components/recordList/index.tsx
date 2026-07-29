/* eslint-disable @typescript-eslint/no-unused-vars */
/* eslint-disable react/no-array-index-key */
import { Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useMemo } from 'react';

import { LoadingV3 } from '@/components/Loading3';
import { PullDownRefreshLoading } from '@/components/PullDownRefreshLoading';
import { noRecordIcon } from '@/pages/repayment/img';

import {
  ARROW_ICON,
  // EMPTY_ICON,
  RECORD_ICON,
  RECORD_SUB_ICON,
  TIP_ICON,
} from '../../../images';
import { BUSINESSS_TYPE, DCP_STATUS_MAP, TAB_ITEM_KEYS } from '../../constant';
import styles from './style.less';

const ICON_LOAD_ERROR =
  'https://lattehtml.lattebank.com/assets/images/0-0-1/http-error.png';

const getFixedMonthData = (logList, month) => {
  const thisGrounp = logList?.find((log) => {
    return (
      log?.records?.findIndex((record) => {
        return record?.billMonth === month;
      }) > -1
    );
  });
  const thisItem = thisGrounp?.records?.find((record) => {
    return record?.billMonth === month;
  });
  return thisItem;
};
const getBillMonthKey = (data: any) => {
  const { billCycle } = data || {};
  return {
    billMonth: billCycle,
  };
};
const formatListData = (orgdata: any, type: string) => {
  const realData = orgdata?.[type];
  const { lendLogList = [], repayLogList = [] } = realData || {};
  const isLoan = type === TAB_ITEM_KEYS.LOAN_RECORD; // 是否为借款，否则为还款
  const realList = isLoan ? lendLogList : repayLogList;
  return {
    ...realData,
    logList: realList?.map((item: any) => {
      const { monthTitle, lendDetails = [], repayDetails = [] } = item || {};
      const realSets = isLoan ? lendDetails : repayDetails;
      const extraAtt = {
        thisRecordType: type,
        isLoan: type === TAB_ITEM_KEYS.LOAN_RECORD,
        isRepay: type === TAB_ITEM_KEYS.REPAY_RECORD,
      };
      return {
        ...extraAtt,
        monthTitle,
        records: realSets?.map((itm: any) => {
          const { lendAmt, orderTypeTag, lendTime } = itm || {};
          const { repayAmt, rebateTag, repayTime } = itm || {};
          const billMonthKey = getBillMonthKey(itm);
          return {
            ...extraAtt,
            ...billMonthKey,
            ...itm,
            recordAmt: isLoan ? lendAmt : repayAmt,
            recordTag: isLoan ? orderTypeTag : '',
            reocrdTime: isLoan ? lendTime : repayTime,
          };
        }),
      };
    }),
  };
};

interface IRecordListProps {
  typeValue: string;
  dataSource: any;
  actions: any;
  loanRecordExpandState: object;
  loanRecordExpandData: object;
  modelLoading?: any;
  getLoadingStatus?: any;
  fixedMonthItem?: any;
  lendTabIsError?: boolean;
  repayTabIsError?: boolean;
  hasLoad?: boolean; // 是否进行过加载该类记录
}
interface IRecordsProps {
  data: any;
  actions: any;
}
interface IRecordItemProps {
  data: any;
  actions: any;
  // eslint-disable-next-line react/no-unused-prop-types
  billMonth?: string;
  loanRecordExpandState?: object;
}

// 展开行item
const ExpandRecordItem = (props: IRecordItemProps) => {
  const { data, actions, loanRecordExpandState = {}, billMonth } = props;
  const { track } = actions || {};
  const { handleOpenPage } = actions || {};
  const {
    merchantName,
    merchantLogo,
    transAmtStr,
    transAmt,
    tag,
    transTime,
    transStatusDesc, // 状态描述
    transStatus, // 状态
    billId,
    billNo,
    orderStatus, // dcp记录状态，判断是否可以跳转到详情页
  } = data || {};

  // 不能跳转详情的状态
  const notAllowToDetail = [
    DCP_STATUS_MAP.CREATED,
    DCP_STATUS_MAP.INVESTED,
    DCP_STATUS_MAP.THIRD_PAYING,
  ]?.includes(orderStatus);

  // 右侧icon点击
  const handleEnjoyPayClick = () => {
    if (notAllowToDetail) {
      return;
    }
    track?.('page135_7_703');
    handleOpenPage?.({
      params: { billId, billNo, billType: 'NORMAL' },
      webUrl: 'dcpBill-detailV2',
    });
  };

  useEffect(() => {
    if (tag) {
      track?.('page135_6_702');
    }
  }, [tag]);

  return (
    <div
      className={`${styles.expandRecordItemContent} expandRecordItemContent`}
      onClick={handleEnjoyPayClick}
      // eslint-disable-next-line react/no-unknown-property
      stickykey={`${billMonth}_sub`}
    >
      {/* part1 ：左侧icon（不需要展示了） */}
      <div className={styles.expandRecordItemLeft}>
        {/* <img src={merchantLogo || RECORD_SUB_ICON} /> */}
      </div>

      {/* part2 ：中间内容 */}
      <div className={styles.expandRecordItemCenter}>
        <div className={styles.expandCenterLine}>
          <span>{merchantName}</span>
          <span>{transAmtStr}</span>
        </div>
        <div className={`${styles.expandCenterLine} ${styles.expandSubLine}`}>
          <span>{transTime}</span>
          <span>
            {!!tag && (
              <span className={styles.expandCenterLineTagOrange}>{tag}</span>
            )}
            {transStatusDesc}
          </span>
        </div>
      </div>

      {/* part3 ：右侧内容 跳转按钮 */}
      <div className={styles.expandRecordItemRight}>
        {notAllowToDetail ? '' : <img src={ARROW_ICON} />}
      </div>
    </div>
  );
};

// 主列表item
const RecordItem = (props: IRecordItemProps) => {
  const { data, actions, loanRecordExpandState } = props;
  const {
    track,
    handleTipClick,
    handleOpenPage,
    handleEnjoyPayDetailClick,
    checkLoanToDetail,
  } = actions || {};
  const {
    isLoan, // 是否为借款
    isRepay, // 是否为还款
    businessType, // 业务类型
    mainTitle = '-',
    recordAmt,
    recordTag,
    reocrdTime = '-',
    orderStatusDesc, // 状态描述
    orderStatus, // 状态
    // 还款包含属性
    showDetail, // (还款)是否能跳转详情
    alertInfo, // (还款)状态说明信息
    rebateTag, // 返现tag
    repayApplyId, // 还款申请流水号
    repayApplyNo,

    // 借款包含属性
    preloanTag, // 预借款tag
    apiChannelName, // api渠道相关-名称、URL、对客描述、订单说明
    apiIcon,
    apiDesc,
    apiOrderExplain,
    billMonth, // 还享花账单-包含billMonth属性，标识展开内容的key
    orderNo, // 普通借款跳转所需参数
    dcpTransMonthStartTime = '-', // dcp交易月的起始时间(仅dcp账单)
    dcpTransMonthEndTime = '-', // dcp交易月的起始时间(仅dcp账单)
    aoReverse, // 是否为线下还款
    repayAmtNum, // 线下还款账单金额
  } = data || {};

  const { title, content } = alertInfo || {}; // 还款状态说明
  const isEnjoyPayRepay = businessType === BUSINESSS_TYPE.ENJOY_PAY && isRepay; // 是还享花还款
  const isEnjoyPayLoan = businessType === BUSINESSS_TYPE.ENJOY_PAY && isLoan; // 是还享花借款
  const isExpand = isEnjoyPayLoan && loanRecordExpandState?.[billMonth]; // 还享花借款是否展开

  const isAoSuccessStatus = [DCP_STATUS_MAP.AO_SUCC].includes(orderStatus);
  const repayTabItmShouldShowArrow = showDetail || isAoSuccessStatus;

  // 还款右侧icon点击
  const handleRepayClick = () => {
    if (repayTabItmShouldShowArrow && isRepay) {
      let openPageData = {
        params: { repayApplyId: repayApplyId || repayApplyNo },
        webUrl: 'tradeRecord-repayDetail',
      };
      // 是线下还款
      if (aoReverse) {
        openPageData = {
          params: {
            content: 0, // 0: 线下还款转账提示弹窗
            amount: repayAmtNum,
          },
          webUrl: 'repayment-public',
        };
      }

      handleOpenPage?.(openPageData);
    }
  };
  // 借款右侧icon点击
  const handleLoanClick = () => {
    // 如果是还享花借款，执行展开收起操作
    if (isEnjoyPayLoan) {
      track('page135_5_701');
      handleEnjoyPayDetailClick(data);
    } else {
      track('page135_2_698');
      // 需要调用详情接口，依据返回结果决定是否可以跳转
      checkLoanToDetail(orderNo, (res: any) => {
        console.log('debug-res222', res);
        const { code, developerMessage, message } = res || {};
        if (code === 0) {
          handleOpenPage?.({
            params: { orderNo },
            webUrl:
              'tradeRecord-loanDetail?titleBarHidden=1&enableRepaymentType=1', // enableRepaymentType 标识当前为新版本,进入详情页携带该参数时，查询详情需携带repaymentType参数
          });
          return;
        }
        if (code === 300002) {
          const {
            text,
            title: tipTitle,
            message: tipMessage,
          } = JSON.parse(developerMessage || '{}');
          handleTipClick({
            title: tipTitle,
            content: tipMessage || message,
          });
          return;
        }
        Toast.info(message);
      });
    }
  };

  const handleItemClick = () => {
    if (isLoan) {
      handleLoanClick();
      return;
    }
    if (isRepay) {
      track('page146_5_623');
      handleRepayClick();
    }
  };

  useEffect(() => {
    // 借款埋点
    if (isLoan) {
      //
    }
    // 还款埋点
    if (isRepay) {
      !isEnjoyPayRepay && track('page146_1_619');
      isEnjoyPayRepay && track('page146_2_620');
      isRepay &&
        content &&
        ['INIT_ABORT', 'FAILURE'].includes(orderStatus) &&
        track('page146_3_621');
    }
  }, []);

  return (
    <div
      className={`${styles.recordItemContent} recordItemContent`}
      onClick={handleItemClick}
      // eslint-disable-next-line react/no-unknown-property
      stickykey={isEnjoyPayLoan ? `${billMonth}_main` : ''}
    >
      {/* part1 ：左侧icon */}
      <div className={styles.recordItemLeft}>
        <img
          src={
            isEnjoyPayRepay || isEnjoyPayLoan ? RECORD_ICON : RECORD_SUB_ICON
          }
        />
      </div>

      {/* part2 ：中间内容 包含pre，line，sub三行 */}
      <div className={styles.recordItemCenter}>
        {/* 【借款】———— 有api订单信息行(当前所有数据都不返回该字段，表示隐藏该行api信息) */}
        {isLoan && apiChannelName && (
          <div className={`${styles.centerLine} ${styles.preLine}`}>
            <span>
              <img className={styles.preLineIcon} src={apiIcon} />
              {apiChannelName}
              <img
                src={TIP_ICON}
                onClick={(e) => {
                  e.stopPropagation();
                  handleTipClick?.({
                    title: apiDesc,
                    content: apiOrderExplain,
                  });
                }}
              />
            </span>
          </div>
        )}
        <div className={styles.centerLine}>
          <span>
            {mainTitle}
            {!!recordTag && (
              <span className={styles.centerLineTag}>{recordTag}</span>
            )}
            {/* 【还款】———— 有返现tag */}
            {isRepay && !!rebateTag && (
              <span
                className={`${styles.centerLineTag} ${styles.orangeLineTag}`}
              >
                {rebateTag}
              </span>
            )}
            {/* 【借款】———— 有借款类型tag */}
            {isLoan && !!preloanTag && (
              <span className={`${styles.centerLineTag} ${styles.blueLineTag}`}>
                {preloanTag}
              </span>
            )}
          </span>
          <span
            className={
              isEnjoyPayLoan && !orderStatusDesc ? styles.onlyAmtExtra : ''
            }
          >
            {recordAmt}
          </span>
        </div>
        <div className={`${styles.centerLine} ${styles.subLine}`}>
          <span>
            {isEnjoyPayLoan
              ? `${dcpTransMonthStartTime}-${dcpTransMonthEndTime}`
              : reocrdTime}
          </span>
          {!!orderStatusDesc && (
            <span>
              {orderStatusDesc}
              {/* 【还款】———— 有状态说明tip */}
              {isRepay &&
                content &&
                ['INIT_ABORT', 'FAILURE', DCP_STATUS_MAP.AO_FAIL].includes(
                  orderStatus,
                ) && (
                  <img
                    src={TIP_ICON}
                    onClick={(e) => {
                      e.stopPropagation();
                      track('page146_4_622');
                      handleTipClick?.({
                        title,
                        content,
                      });
                      track('page146_9_627');
                    }}
                  />
                )}
            </span>
          )}
        </div>
      </div>

      {/* part3 ：右侧内容 跳转按钮 */}
      {/* 【还款】———— 依据showDetail有跳转按钮 */}
      <>
        {isRepay && (
          <div className={styles.recordItemRight}>
            {repayTabItmShouldShowArrow && <img src={ARROW_ICON} />}
          </div>
        )}
        {/* 【借款】———— 有‘展开’或‘跳转’按钮(依据业务类型区分) */}
        {isLoan && (
          <div className={styles.recordItemRight}>
            <img
              className={`${isEnjoyPayLoan ? styles.enjoyPayIcon : ''} ${
                isExpand ? styles.enjoyPayIconInvert : ''
              }`}
              src={ARROW_ICON}
            />
          </div>
        )}
      </>
    </div>
  );
};

// 展开行-列表
const EnjoyPayDataList = (props: any) => {
  const {
    loanRecordExpandData = {},
    loanRecordExpandState = {},
    data = {},
    actions,
  } = props;
  const showExpand =
    data?.billMonth && loanRecordExpandState?.[data?.billMonth]; // 当前订单是否为展开状态
  const thisData = loanRecordExpandData?.[data?.billMonth];
  const { transDetailsList = [], bottomTips, hasNextPage } = thisData || {};

  if (!showExpand) {
    return null;
  }

  return transDetailsList?.length ? (
    <>
      {transDetailsList?.map((enjoyPayData: any) => {
        return (
          <ExpandRecordItem
            data={enjoyPayData}
            actions={actions}
            billMonth={data?.billMonth}
          />
        );
      })}
      {!!bottomTips && hasNextPage && (
        <div className={styles.inlineBottomTip}>{bottomTips}</div>
      )}
    </>
  ) : (
    <div className={styles.inlineBottomTip}>加载中...</div>
  );
};

// 空状态
const renderEmptyCom = (
  notExistLogJumpInfo: any,
  actions: any,
  typeValue: string,
  modelLoading: any,
  getLoading: Function,
  lendTabIsError: boolean,
  repayTabIsError: boolean,
  hasLoad?: boolean,
) => {
  const effectMap = {
    [TAB_ITEM_KEYS.LOAN_RECORD]: 'tradeRecordHomeStore/fetchLoanRecord',
    [TAB_ITEM_KEYS.REPAY_RECORD]: 'tradeRecordHomeStore/fetchRepayRecord',
  };
  const isLoading =
    getLoading && getLoading(modelLoading, [effectMap[typeValue]]);
  const isError =
    typeValue === TAB_ITEM_KEYS.LOAN_RECORD ? lendTabIsError : repayTabIsError;
  const { guideTips, buttonName, jumpUrl, buttomPicUrl, buttonPicUrl } =
    notExistLogJumpInfo || {};
  if (!hasLoad) {
    return null;
  }
  return (
    <div className={styles.empty}>
      {isLoading && <div className={styles.emptyPlaceholder} />}
      {!isError && !isLoading && (
        <img src={buttomPicUrl || buttonPicUrl || noRecordIcon} />
      )}
      {isError && !isLoading && <img src={ICON_LOAD_ERROR} />}
      <div className={styles.emptyText}>
        {isLoading && (
          <div className={styles.initLoading}>
            <PullDownRefreshLoading />
            <span>努力加载中</span>
          </div>
        )}
        {!isLoading && isError && '网络不给力，点击重新加载'}
        {!isLoading && !isError && (guideTips || '暂无记录')}
      </div>
      {!isLoading && isError && (
        <div
          className={styles.emptyBtn}
          onClick={() => {
            actions?.handleRefresh?.(typeValue);
          }}
        >
          重新加载
        </div>
      )}
      {!isLoading && !isError && buttonName && (
        <div
          className={styles.emptyBtn}
          onClick={() => {
            jumpUrl && ShuheAPI.openUrl(jumpUrl);
          }}
        >
          {buttonName}
        </div>
      )}
    </div>
  );
};

// 主列表
const RecordList = (props: IRecordListProps) => {
  const {
    typeValue,
    dataSource,
    actions,
    loanRecordExpandState,
    modelLoading,
    getLoadingStatus,
    fixedMonthItem,
    lendTabIsError,
    repayTabIsError,
    hasLoad,
  } = props;

  const { logList, notExistLogJumpInfo, hasNext } = useMemo(() => {
    return formatListData(dataSource, typeValue);
  }, [dataSource, typeValue]);

  const thisTopItem = useMemo(() => {
    if (!fixedMonthItem) {
      return null;
    }
    return (
      <RecordItem
        key={`fixed_${fixedMonthItem}`}
        data={getFixedMonthData(logList, fixedMonthItem)}
        actions={actions}
        loanRecordExpandState={loanRecordExpandState}
      />
    );
  }, [actions, fixedMonthItem, loanRecordExpandState, logList]);

  return logList && logList?.length ? (
    <>
      {fixedMonthItem && typeValue === TAB_ITEM_KEYS.LOAN_RECORD && (
        <div
          className={`${styles.enjoyPayFixedItem}`}
          style={device?.ios ? { position: 'fixed' } : {}}
        >
          {thisTopItem}
        </div>
      )}
      <div className={styles.listContent}>
        {logList?.map((item: any, index: number) => {
          const { monthTitle = '-', records = [] } = item || {};
          return (
            <div className={styles.recordItemBox} key={`recordItem_${index}`}>
              <div className={styles.recordItemTitle}>{monthTitle}</div>
              {records?.map((itm: any, idx: number) => {
                const isEnjoyPayLoan =
                  itm?.businessType === BUSINESSS_TYPE.ENJOY_PAY && itm?.isLoan; // 是还享花借款,此时需要额外渲染可展开的二级记录
                return (
                  <>
                    <RecordItem
                      key={`inRecordItem_${index}_${idx}`}
                      data={itm}
                      actions={actions}
                      loanRecordExpandState={loanRecordExpandState}
                    />
                    {isEnjoyPayLoan && (
                      <EnjoyPayDataList {...props} data={itm} />
                    )}
                  </>
                );
              })}
            </div>
          );
        })}
      </div>
      <div className={styles.bottomText}>
        {hasNext ? (
          <span
            onClick={() => {
              actions?.handleRefresh(typeValue);
            }}
          >
            <LoadingV3 className={styles.loadingV3Top} />
          </span>
        ) : (
          <span>没有更多了</span>
        )}
      </div>{' '}
    </>
  ) : (
    renderEmptyCom(
      notExistLogJumpInfo,
      actions,
      typeValue,
      modelLoading,
      getLoadingStatus,
      lendTabIsError,
      repayTabIsError,
      hasLoad,
    )
  );
};

export default RecordList;
