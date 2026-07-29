import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useState } from 'react';

import { EVENT_TYPE } from '@/constant';
import EarlySettleDialog from '@/pages/dcpBill/components/reapyDialog/index.jsx';
import { useTrack } from '@/utils';

import { EVENT_KEY_V2, REPAT_BAR_STATUS } from '../../../../constants';
import { getConfirmPageData, setMemory } from '../../../../services';
import { rightArrow } from '../imgs';
import styles from './index.less';

const PAGE_NAME = '还享花主页';

const RepayStatusTips = (props) => {
  const track = useTrack(PAGE_NAME);

  const { dataSource } = props;
  const {
    topRightTag = '',
    pendingRepayAmt = '',
    repayDateTips = '',
    repayStatus = '',
    lastRepayDate: lastRepayDateTips = '',
    itemName = '',
  } = dataSource || {};

  const [earlyRepayData, setEarlyRepayData] = useState();

  const isNoRepay =
    repayStatus === REPAT_BAR_STATUS.NONE ||
    repayStatus === REPAT_BAR_STATUS.CLEAR;
  const isOverdue = repayStatus === REPAT_BAR_STATUS.OVERDUE;
  const isPending = repayStatus === REPAT_BAR_STATUS.UN_CLEAR;

  const submitFastRepayBill = () => {
    const getConfirmPageDataSuccess = (resp) => {
      const { data = {} } = resp || {};

      if (data?.showDialog) {
        setEarlyRepayData({
          data,
          productType: 'ENJOY_PAY',
        });
        return false;
      }

      const setMemoSuccess = (res) => {
        const { data: memoData = {} } = res || {};
        const { key = '' } = memoData || {};

        let jumpUrlToConfirmPage = `${window.origin}/businessweb/repayment-confirm?confirmKey=${key}`;

        if (device.mpaas) {
          jumpUrlToConfirmPage = `huanbei://mPaaS/repaymentConfirm?confirmKey=${key}`;
        }

        console.log('jumpUrlToConfirmPage: ', jumpUrlToConfirmPage);

        ShuheAPI.openUrl(jumpUrlToConfirmPage, null, { beginFlow: true });
      };

      const setMemoFail = (err) => {
        Toast.info(err?.message || '系统异常，请稍后再试', '', 1000);
      };

      const saveData = JSON.stringify(data);
      setMemory({
        key: saveData,
      }).then(setMemoSuccess, setMemoFail);
    };

    const getConfirmPageDataFail = (err) => {
      Toast.info(err?.message || '系统异常，请稍后再试', '', 1000);
    };

    Loading.show();
    getConfirmPageData({
      type: 'one',
    })
      .then(getConfirmPageDataSuccess, getConfirmPageDataFail)
      .finally(Loading.hide);
  };

  const handleClick = () => {
    track({
      eventKey: EVENT_KEY_V2.FAST_REPAY_CLICK,
      eventType: EVENT_TYPE.CLICK.val,
      behaviorName: '快速还款_元素点击',
    });

    if (isNoRepay) {
      // 没有待还，跳转到月账单页
      let jumpUrl = `${window.origin}/businessweb/dcpBill?titleBarHidden=1&billTypeEnum=HISTORY`;

      if (device.mpaas || device.taroIframe || device.weWebview) {
        // 若在mpass、微信小程序、其它小程序的webview内，使用mpaas链接。
        // 目前DCP支持的环境，app内（mpaas）、微信小程序、微信公共号。
        jumpUrl =
          'huanbei://mPaaS/dcpBill?titleBarHidden=1&billTypeEnum=HISTORY';
      }
      console.log('jumpUrl: ', jumpUrl);
      ShuheAPI.openUrl(jumpUrl);
    } else {
      // 有待还，跳转到还款提交页
      // 1.有待还且今日还款，提交当期
      // 2.有待还非今日还款，提前还当期
      // 3.有逾期，提交逾期
      submitFastRepayBill({
        type: 'one',
      });
    }
  };

  return (
    <>
      <div className={styles.repayStatusTips}>
        <div className={styles.left}>
          <div className={styles.leftTop}>
            {itemName && (
              <div
                className={styles.leftDesc}
                dangerouslySetInnerHTML={{
                  __html: `${itemName}${pendingRepayAmt}`,
                }}
              />
            )}
            {topRightTag && (
              <div
                className={`${styles.badge} ${
                  isOverdue ? styles.overdueBadge : ''
                }`}
              >
                {topRightTag}
              </div>
            )}
          </div>
          {Boolean(lastRepayDateTips) && (
            <div className={styles.leftBottom}>{lastRepayDateTips}</div>
          )}
        </div>
        <div className={styles.right} onClick={handleClick}>
          {isNoRepay && repayDateTips && (
            <div className={styles.rightDesc}>{repayDateTips}</div>
          )}
          {(isOverdue || isPending) && (
            <div className={styles.rightDesc}>快速还款</div>
          )}
          <div className={styles.imgBox}>
            <img src={rightArrow} />
          </div>
        </div>
      </div>
      <EarlySettleDialog
        earlyRepayData={earlyRepayData}
        setEarlyRepayData={setEarlyRepayData}
      />
    </>
  );
};

export default RepayStatusTips;
