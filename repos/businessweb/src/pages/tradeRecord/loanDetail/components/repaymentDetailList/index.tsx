import { useEffect, useMemo, useRef } from 'react';
import InfiniteScroll from 'react-infinite-scroll-component';

import { LoadingV3 } from '@/components/Loading3';
import { NetworkErrorView } from '@/components/NetWorkError';
import { onThrottle } from '@/pages/dcp/lib';

import { ARROW_ICON, EMPTY_ICON, TIP_ICON } from '../../../images';
import ButtonCustom from '../../components/buttonCustom';
import {
  REPAY_PLAN_STATUS_MAP,
  TAB_ITEM_KEYS,
  TAB_ITEMS,
} from '../../constant';
import { computeDate } from '../../utils';
import styles from './style.less';

const RepaymentDetailList = (props: any) => {
  const {
    dispatch,
    loanDetailStore,
    setModalConfig,
    setModalVisible,
    track,
    trackExtra,
    onChangeTab,
    spaceTagHeight,
    detailTabRef,
    scrollBoxId,
    billOrderNo,
  } = props;
  const {
    dataSource = {},
    currentTabKey = TAB_ITEM_KEYS.PLAN,
    recordExpandState = {},
    planExpand,
    repayLogTabState = {},
    enableRepayTabPagination = false,
  } = loanDetailStore || {};
  const { repayPlanInfoItem = [], repayLogItem = [] } = dataSource;

  const { repayLogError, hasNext, repayLogPageIndex, lastId, extendInfo } =
    repayLogTabState || {};

  const retryCount = useRef(0);
  const retryCountLimit = 1;

  const fetchRepayLogTabData = async (pageIndex?: number) => {
    const res = await dispatch({
      type: 'loanDetailStore/fetchRepayLogPage',
      payload: {
        params: {
          orderNo: billOrderNo,
          lastId,
          pageIndex: pageIndex || repayLogPageIndex,
          extendInfo,
        },
      },
    });
    if (res?.apiErr && retryCount.current < retryCountLimit) {
      retryCount.current += 1;
      setTimeout(() => fetchRepayLogTabData(pageIndex), 500);
      return;
    }
    retryCount.current = 0;
  };

  const repayTabShow = currentTabKey === TAB_ITEM_KEYS.RECORD;
  const loadMore = onThrottle(() => {
    if (hasNext && repayTabShow) {
      fetchRepayLogTabData();
    }
  }, 3000);

  const handleTabClick = (item: any) => {
    currentTabKey === TAB_ITEMS[1].value && track('page134_7_659');
    currentTabKey === TAB_ITEMS[0].value && track('page134_6_658');
    dispatch({
      type: 'loanDetailStore/applyReduce',
      payload: { currentTabKey: item.value },
    });
    onChangeTab?.();
  };

  const handlePlanExpandClick = () => {
    track('page134_44_696');
    dispatch({
      type: 'loanDetailStore/applyReduce',
      payload: { planExpand: !planExpand },
    });
  };

  const handleExplainTipClick = (
    desc: string,
    explain: string,
    customerButtons?: any[],
  ) => {
    setModalConfig({
      title: desc,
      content: explain,
      buttons: customerButtons || [
        {
          name: '我知道了',
          onClick: () => {
            setModalVisible(false);
          },
        },
      ],
    });
    setModalVisible(true);
  };

  const handleRecordExpendClick = (index: number) => {
    track('page134_11_663');
    const newState = {
      [index]: !recordExpandState?.[index],
    };
    dispatch({
      type: 'loanDetailStore/applyReduce',
      payload: { recordExpandState: { ...recordExpandState, ...newState } },
    });
  };

  const renderTabItem = (item: any) => {
    const isSelectedKey = currentTabKey === item.value;
    return (
      <div
        key={item.value}
        className={`${styles.repayTabItem} ${
          isSelectedKey ? styles.repayTabItemSelected : ''
        }`}
        onClick={() => {
          handleTabClick(item);
        }}
      >
        {item.label}
        <div
          className={`${styles.repayTabItemSelectedLine} ${
            isSelectedKey ? styles.repayTabItemSelectedLineSelected : ''
          }`}
        />
      </div>
    );
  };

  const renderItemDetailDesc = (
    desc?: string,
    explanation?: Record<string, any> | string,
  ) => {
    const {
      title = '费用说明',
      message = '其他费用包括资产管理公司收取的资产咨询顾问服务费',
      positiveInfo,
    } = typeof explanation === 'string' ? {} : explanation || {};
    const endMessage = typeof explanation === 'string' ? explanation : message;
    if (!desc) return null;
    // 判断当前文本中，是否需要展示icon（条件：有占位符{infoIcon}且有feeExplanation.message）; 有对应占位时，将其替换为一个icon，支持弹窗交互
    const hasIcon = desc?.includes('{infoIcon}');
    if (!hasIcon) {
      return <span dangerouslySetInnerHTML={{ __html: desc }} />;
    } else {
      const strParts = desc.split('{infoIcon}');
      return (
        <>
          <span
            className={styles.rightDescText}
            dangerouslySetInnerHTML={{ __html: strParts?.[0] || '' }}
          />
          <img
            src={TIP_ICON}
            alt="(说明)"
            className={styles.rightDescTipIcon}
            onClick={() => {
              handleExplainTipClick(title, endMessage, [
                {
                  name: positiveInfo?.text || '我知道了',
                  onClick: () => {
                    setModalVisible(false);
                  },
                },
              ]);
            }}
          />
          <span
            className={styles.rightDescText}
            dangerouslySetInnerHTML={{ __html: strParts?.[1] || '' }}
          />
        </>
      );
    }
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
      feeExplanation,
    } = item;
    const isOverDate = [REPAY_PLAN_STATUS_MAP.OVERDATE].includes(
      planRepayStatus,
    );
    if (isOverDate && repayDateTag) {
      track('page134_33_685');
    }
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
                已还清
              </span>
            )}
          </div>
          {!!feeDetailsDesc && (
            <div className={`${styles.rightDesc}`}>
              {renderItemDetailDesc(feeDetailsDesc, feeExplanation)}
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

  const renderRecordExpand = (item: any) => {
    const { repayAmtDetails = {} } = item;
    const { repayAmtItemList = [], rebateAmtDetails = {} } = repayAmtDetails;
    const { rebateAmtDesc, rebateAmtStr, rebateAmtCard, cardLogoUrl } =
      rebateAmtDetails;

    if (rebateAmtDesc) {
      track('page134_9_661', rebateAmtDesc);
    }
    if (rebateAmtStr) {
      track('page134_9_661', `返现至${rebateAmtCard}${rebateAmtStr}`);
    }
    return (
      <>
        <div className={styles.recordExpandMain}>
          {repayAmtItemList?.map((i_item: any, i_index: number) => {
            const { itemName, itemValue } = i_item;
            return (
              <div
                className={styles.recordExpandMainItem}
                key={`expandItem_${i_index}`}
              >
                <div>{itemName}</div>
                <div>{itemValue}</div>
              </div>
            );
          })}
        </div>
        {!!rebateAmtDesc && (
          <div
            className={styles.recordExpandSub}
            style={{ display: 'block' }}
            dangerouslySetInnerHTML={{
              __html: rebateAmtDesc,
            }}
          />
        )}
        {!!rebateAmtStr && (
          <div className={styles.recordExpandSub}>
            <div className={styles.recordExpandSubLeft}>
              返现至
              <img src={cardLogoUrl} />
              {rebateAmtCard}
            </div>
            <div className={styles.recordExpandSubRight}>{rebateAmtStr}</div>
          </div>
        )}
      </>
    );
  };

  const renderRecordItem = (item: any, index: number, list = []) => {
    const {
      repayMethodTitle,
      rebateAmtTag,
      repayAmtStr,
      repayTime,
      repayStatusDesc,
      // repayStatusExplain,
      alertInfo = {},
    } = item;
    const { title, content: repayStatusExplain } = alertInfo;
    if (rebateAmtTag) track('page134_8_660');
    track('page134_10_662');

    const isLast = list.length - 1 === index;

    return (
      <div
        className={`${styles.repayRecord} ${
          isLast ? styles.lastRepayRecord : ''
        }`}
        key={`record_${index}`}
      >
        <div
          className={`${styles.repayRecordItem}`}
          onClick={() => {
            handleRecordExpendClick(index);
          }}
        >
          <div className={styles.recordLeft}>
            <div className={styles.recordLeftMain}>
              {repayMethodTitle}
              {!!rebateAmtTag && (
                <span className={styles.recordLeftMainTag}>{rebateAmtTag}</span>
              )}
            </div>
            <div className={styles.recordLeftSub}>{repayTime}</div>
          </div>
          <div className={styles.recordRight}>
            <div className={styles.recordRightMain}>{repayAmtStr}</div>
            <div className={styles.recordRightSub}>
              {repayStatusDesc}
              {!!repayStatusExplain && (
                <img
                  onClick={(e) => {
                    e.stopPropagation();
                    handleExplainTipClick(title, repayStatusExplain);
                  }}
                  src={TIP_ICON}
                />
              )}
            </div>
          </div>
          <div
            className={styles.recordExpandIcon}
            // onClick={() => {
            //   handleRecordExpendClick(index);
            // }}
          >
            <img
              className={!recordExpandState?.[index] ? '' : styles.imgRotate}
              src={ARROW_ICON}
            />
          </div>
        </div>
        <div
          className={`${styles.repayRecordExpandItem} ${
            !recordExpandState?.[index]
              ? styles.repayRecordExpandItemHidden
              : ''
          } ${isLast ? styles.lastRepayRecordItem : ''}`}
        >
          <div className={styles.repayRecordExpandItemBox}>
            {renderRecordExpand(item)}
          </div>
        </div>
      </div>
    );
  };

  const getHiddenClass = (oldClass: string, tabKey: string) => {
    return `${oldClass} ${
      currentTabKey !== tabKey ? styles.tabContentHidden : ''
    }`;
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
    if (currentClearStage) {
      // “展开”元素曝光
      track('page134_43_695');
    }
    return [unClearPlan, currentClearStage];
  }, [repayPlanInfoItem, planExpand]);

  useEffect(() => {
    trackExtra('page81_1_811', {
      stage_no: visiblePlanList?.map((item) => {
        return item?.stagePlanNo;
      }),
    });
  }, [visiblePlanList]);

  const renderEmpty = () => {
    return (
      <div className={styles.emptySpace}>
        <img src={EMPTY_ICON} />
        <span>暂无还款记录</span>
      </div>
    );
  };

  const renderNetworkErrorView = () => {
    const handleRefreshBtnClick = () => {
      // 若开启分页，则刷新分页数据
      if (enableRepayTabPagination) {
        fetchRepayLogTabData();
      } else {
        // 若未开启分页，则重新初始化数据
        dispatch({
          type: 'loanDetailStore/initLoanDetailData',
          payload: {
            params: {
              orderNo: billOrderNo,
            },
          },
        });
      }
    };

    return (
      <NetworkErrorView
        title="网络不给力，请稍后重试"
        buttonName="刷新重试"
        onButtonClick={handleRefreshBtnClick}
        cls={styles.networkErrorCls}
        imgCls={styles.networkErrorImgCls}
      />
    );
  };

  const renderNoRecordView = () => {
    if (!repayLogItem?.length) {
      return repayLogError ? renderNetworkErrorView() : renderEmpty();
    }

    return null;
  };

  const renderRepayLogList = () => {
    if (repayLogItem?.length) {
      // 若未开启分页，则不展示加载更多
      const hasMore = enableRepayTabPagination
        ? repayTabShow && hasNext
        : false;
      return (
        <InfiniteScroll
          dataLength={repayLogItem.length}
          next={loadMore}
          hasMore={hasMore}
          pullDownToRefresh={false}
          scrollableTarget={scrollBoxId}
          loader={<LoadingV3 />}
          scrollThreshold={'10px'}
          endMessage={<div className={styles.endMessage} />}
        >
          {repayLogItem?.map((item: any, index: number, originList) =>
            renderRecordItem(item, index, originList),
          )}
        </InfiniteScroll>
      );
    }

    return null;
  };

  return (
    <div className={styles.repayTabBox}>
      <div className={styles.repayTabs} ref={detailTabRef}>
        {TAB_ITEMS.map((item) => renderTabItem(item))}
      </div>
      <div className={styles.repayDetailListContainer}>
        <div
          className={getHiddenClass(styles.repayDetailList, TAB_ITEM_KEYS.PLAN)}
          style={{
            maxHeight:
              currentTabKey === TAB_ITEM_KEYS.PLAN ? '' : `${spaceTagHeight}px`,
          }}
        >
          <div className={styles.repayExpandBox}>
            <div
              className={`${getHiddenClass(
                styles.repayExpand,
                TAB_ITEM_KEYS.PLAN,
              )} ${clearStage ? '' : styles.repayExpandEmpty}`}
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
          <ButtonCustom {...props} />
        </div>
        <div
          className={getHiddenClass(
            styles.repayDetailList,
            TAB_ITEM_KEYS.RECORD,
          )}
          style={{
            maxHeight:
              currentTabKey === TAB_ITEM_KEYS.RECORD
                ? ''
                : `${spaceTagHeight}px`,
          }}
        >
          {renderRepayLogList()}
          {renderNoRecordView()}
          <ButtonCustom {...props} />
        </div>
      </div>
    </div>
  );
};

export default RepaymentDetailList;
