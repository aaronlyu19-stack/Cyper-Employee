/* eslint-disable react/no-danger */

import { useEffect } from 'react';

import { Dialog2 } from '@/components';
import tipIcon from '@/pages/repayment/img/confirm/tipIcon.png';
import { copy } from '@/utils/clipboard';

import { ARROW_ICON, ARROW_ICON_LIGHT, BEUSED_ICON } from '../../../images';
import { REPAY_STATUS_MAP } from '../../constant';
import styles from './style.less';

const MainDetailCard = (props: any) => {
  const { dataSource = {}, openPage, track } = props;
  const {
    topLendInfoStr,
    mainCardPendingRepayInfoItem = {},
    usedCouponItem = {},
    repayRemindItem = {},
    orderStatus, // 状态
    orderNo, // 订单号
    // 对客订单 cusOrderNo
    lendCardItem, // 借款卡信息
  } = dataSource;

  const {
    mainTitle = '剩余总待还',
    orderStatusDesc,
    totalPendingRepayAmt = '-',
  } = mainCardPendingRepayInfoItem;

  const { usedCouponDesc, couponids, couponIds } = usedCouponItem;

  const {
    fundContactPhone, // 资方联系方式
    repayRemindMainTips,
    orderSoldTips: overdueOrderTips,
    overdueInfluenceUrl,
  } = repayRemindItem;

  const { soldOrderInfo } = dataSource;
  const soldDesc = soldOrderInfo?.soldDesc;

  // 状态标签样式【还款中 或 借款处理中 或 还款处理中 => 蓝色标签(默认蓝色标签)】【逾期 或 借款失败 => 红色标签】
  const getTagClass = (baseClass: string) => {
    let plusClass = '';
    if (
      [REPAY_STATUS_MAP.OVERDATE, REPAY_STATUS_MAP.FAILED].includes(orderStatus)
    ) {
      plusClass = styles?.[`${baseClass}Warn`];
    }
    return `${styles[baseClass]} ${plusClass}`;
  };

  // 跳转明细
  const handleToLoanInfo = () => {
    track('page134_5_657');
    openPage({
      params: { orderNo },
      mpaasUrl: '',
      webUrl: 'tradeRecord-loanInfo',
    });
  };
  // 跳转优惠券使用页
  const handleToCoupon = () => {
    track('page134_25_677');
    openPage({
      params: { couponIds: (couponids || couponIds)?.join(',') },
      mpaasUrl: '',
      webUrl: 'tradeRecord-couponInfo',
    });
  };

  // 跳转逾期影响
  const handleOverdue = () => {
    track('page134_28_680');
    if (overdueInfluenceUrl) {
      openPage({
        params: {},
        mpaasUrl: '',
        webUrl: 'tradeRecord-overdueImpact',
      });
      // ShuheAPI.openUrl(overdueInfluenceUrl);
    }
  };

  // 复制文本
  const handleCopyOrderNo = (copyText: string) => {
    copy(copyText, '已复制');
  };
  // 拨打电话
  const handleFundPhone = (phone: string) => {
    track('page81_9_873');
    Dialog2.show({
      content: <div>确认拨打：{phone}</div>,
      confirmText: '拨打',
      cancelText: '取消',
      onConfirm: () => {
        track('page81_9_874');
        window.location.href = `tel:${phone}`;
      },
      onCancel: () => {
        track('page81_9_875');
      },
    });
  };

  // 展示soldDesc弹窗
  const handleShowSoldDesc = () => {
    Dialog2.show({
      content: <div>{soldDesc}</div>,
      confirmText: '我知道了',
      showCancelButton: false,
    });
  };

  const renderTopBar = () => {
    return (
      <div className={styles.topBar}>
        <div className={styles.topBarLeft}>{topLendInfoStr}</div>
        {
          // 借款处理中 或 借款失败 无查看跳转
          ![REPAY_STATUS_MAP.PROCESSING, REPAY_STATUS_MAP.FAILED].includes(
            orderStatus,
          ) && (
            <div className={styles.topBarRight} onClick={handleToLoanInfo}>
              查看
              <img className={styles.topBarRightIcon} src={ARROW_ICON_LIGHT} />
            </div>
          )
        }
      </div>
    );
  };
  const renderMainCard = () => {
    // 如果是已结清状态，返回已结清视图
    if ([REPAY_STATUS_MAP.CLEAR].includes(orderStatus)) {
      return (
        <div className={styles.mainContainerTop}>
          <div className={styles.mainClearTitle}>已结清</div>
          <div className={styles.mainClearSubTitle}>
            太棒了，您的订单已结清～
          </div>
          <img className={styles.mainClearIcon} src={BEUSED_ICON} />
          <div className={styles.mainClearIconText}>已结清</div>
        </div>
      );
    }
    return (
      <div className={styles.mainContainerTop}>
        <div className={styles.mainContTitle}>
          {orderStatusDesc && (
            <div className={`${styles.mainContTitleTip} ${styles.hidden}`}>
              {orderStatusDesc}
            </div>
          )}
          {mainTitle}
          {orderStatusDesc && (
            <div className={getTagClass('mainContTitleTip')}>
              {orderStatusDesc}
            </div>
          )}
        </div>
        <div className={styles.mainContAmt}>
          {totalPendingRepayAmt}
          {!!soldDesc && (
            <img
              className={styles.soldDescIcon}
              src={tipIcon}
              onClick={handleShowSoldDesc}
            />
          )}
        </div>
        {/* 分割线 */}
        {(!!usedCouponDesc ||
          !!lendCardItem?.cardDesc ||
          (!!orderNo &&
            [REPAY_STATUS_MAP.PROCESSING, REPAY_STATUS_MAP.FAILED].includes(
              orderStatus,
            ))) && <div className={styles.devideLine} />}
        {!!usedCouponDesc && (
          <div className={styles.subCont}>
            <div
              className={styles.subContLeft}
              dangerouslySetInnerHTML={{
                __html: usedCouponDesc,
              }}
            />
            <div className={styles.subContRight} onClick={handleToCoupon}>
              查看
              <img className={styles.subContRightIcon} src={ARROW_ICON} />
            </div>
          </div>
        )}
        {!!lendCardItem?.cardDesc && (
          <div className={styles.subCont}>
            <div className={styles.subContLeft}>
              {lendCardItem?.cardTypeDesc || '借款卡'}
            </div>
            <div className={styles.subContRight}>
              <img
                className={styles.subContRightLogo}
                src={lendCardItem?.bankLogoUrl}
              />
              {lendCardItem?.cardDesc}
            </div>
          </div>
        )}
        {!!orderNo &&
          [REPAY_STATUS_MAP.PROCESSING, REPAY_STATUS_MAP.FAILED].includes(
            orderStatus,
          ) && (
            <div className={styles.subCont}>
              <div className={styles.subContLeft}>订单号</div>
              <div className={styles.subContRight}>
                {orderNo}{' '}
                <span
                  onClick={() => {
                    handleCopyOrderNo(orderNo);
                  }}
                  className={styles.subContRightCopy}
                >
                  复制
                </span>
              </div>
            </div>
          )}
      </div>
    );
  };

  useEffect(() => {
    // 轻资产资方电话号展示曝光
    if (
      repayRemindMainTips &&
      repayRemindMainTips?.includes(fundContactPhone)
    ) {
      track('page81_9_871');
    }
  }, [repayRemindMainTips, fundContactPhone]);

  const renderRemindMainTipCom = () => {
    // 如果 repayRemindMainTips 中包含资方电话 fundContactPhone  需要将其高亮显示并添加交互事件
    if (
      repayRemindMainTips &&
      repayRemindMainTips?.includes(fundContactPhone)
    ) {
      const index = repayRemindMainTips.indexOf(fundContactPhone);
      const tip = repayRemindMainTips.substring(0, index);
      const restTip = repayRemindMainTips.substring(
        Number(index) + Number(fundContactPhone.length),
      );
      return (
        <>
          {tip}
          <span
            onClick={() => {
              track('page81_9_872');
              handleFundPhone(fundContactPhone);
            }}
            style={{ color: '#00aaf9ff' }}
          >
            {fundContactPhone}
          </span>
          {restTip}
          <span />
        </>
      );
    }
    return <span>{repayRemindMainTips}</span>;
  };
  const renderTipsArea = () => {
    if ([REPAY_STATUS_MAP.CLEAR].includes(orderStatus)) {
      return null;
    }
    return repayRemindMainTips || overdueOrderTips || overdueInfluenceUrl ? (
      <div className={styles.messageContainer}>
        <div className={styles.messageTitle}>还款提醒</div>
        <div className={styles.messageText}>
          {renderRemindMainTipCom()}
          {!!overdueInfluenceUrl && (
            <>
              <span className={styles.messageTextBtn} onClick={handleOverdue}>
                查看逾期影响
              </span>
              <img src={ARROW_ICON} className={styles.messageTextBtnIcon} />
            </>
          )}
        </div>
        {!!overdueOrderTips && (
          <div
            className={styles.messageText}
            dangerouslySetInnerHTML={{
              __html: overdueOrderTips,
            }}
          />
        )}
      </div>
    ) : (
      ''
    );
  };

  /* 埋点 */
  useEffect(() => {
    ![REPAY_STATUS_MAP.PROCESSING, REPAY_STATUS_MAP.FAILED].includes(
      orderStatus,
    ) && track('page134_4_656');
  }, [orderStatus]);

  useEffect(() => {
    if ([REPAY_STATUS_MAP.CLEAR].includes(orderStatus)) return;
    !!orderStatusDesc && track('page134_23_675', orderStatusDesc);
  }, [orderStatus, orderStatusDesc]);

  useEffect(() => {
    if ([REPAY_STATUS_MAP.CLEAR].includes(orderStatus)) return;
    !!usedCouponDesc && track('page134_24_676');
  }, [orderStatus, usedCouponDesc]);

  useEffect(() => {
    if ([REPAY_STATUS_MAP.CLEAR].includes(orderStatus)) return;
    if (repayRemindMainTips || overdueOrderTips || overdueInfluenceUrl) {
      if (overdueOrderTips || overdueInfluenceUrl) {
        track('page134_26_678');
      } else {
        track('page134_27_679');
      }
    }
  }, [overdueInfluenceUrl, overdueOrderTips, repayRemindMainTips, orderStatus]);
  /* 埋点 */

  return (
    <div className={styles.mainDetailContent}>
      {renderTopBar() /* 顶部跳转栏⬇----------------------top */}
      <div className={styles.mainContainer}>
        {renderMainCard() /* 主卡片⬇----------------------top */}
        {renderTipsArea() /* 提示信息区域⬇----------------------top */}
      </div>
    </div>
  );
};

export default MainDetailCard;
