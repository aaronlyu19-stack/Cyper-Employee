import { ARROW_ICON } from '../../../images';
import styles from './index.less';

export const REPAY_STATUS_MAP = {
  CLEAR: 'PAYOFF_REMIND', // 已结清
  REPAYING: 'REPAYING_REMIND', // 还款中
  PROCESSING: 'LEND_PROCESS_REMIND', // 借款处理中
  OVERDATE: 'EXCEED_REMIND', // 已逾期
  FAILED: 'LEND_FAIL_REMIND', // 借款失败
  REPAY_PROCESS_REMIND: 'REPAY_PROCESS_REMIND', // 还款处理中 ，此时禁用提示栏的还款按钮
};

const CardDetail = (props: any) => {
  const { dataSource = {}, openPage } = props;
  const {
    mainCardPendingRepayInfoItem = {},
    usedCouponItem = {},
    // repayRemindItem = {},
    orderStatus, // 状态
    orderNo, // 订单号
    // 对客订单 cusOrderNo
    lendCardItem, // 借款卡信息
  } = dataSource;

  const {
    mainTitle = '剩余总待付(元)',
    // orderStatusDesc,
    totalPendingRepayAmt = '-',
  } = mainCardPendingRepayInfoItem;

  const { usedCouponDesc, couponids, couponIds } = usedCouponItem;

  // 跳转优惠券使用页
  const handleToCoupon = () => {
    openPage({
      params: { couponIds: (couponids || couponIds)?.join(',') },
      mpaasUrl: '',
      webUrl: 'tradeRecord-couponInfo',
    });
  };

  const renderMainCard = () => {
    return (
      <div className={styles.mainContainerTop}>
        <div className={styles.mainContTitle}>{mainTitle}</div>
        <div className={styles.mainContAmt}>{totalPendingRepayAmt}</div>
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
      </div>
    );
  };

  return (
    <div className={styles.mainDetailContent}>
      <div className={styles.mainContainer}>
        {renderMainCard() /* 主卡片⬇----------------------top */}
      </div>
    </div>
  );
};

export default CardDetail;
