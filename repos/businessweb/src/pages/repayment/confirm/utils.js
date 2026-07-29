import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl } from '@shuhejs/utils';

import { cancelOrder, getRepayStateByApplyNo, setMemory } from '../services';

/*
  需要跨页面使用的的大量数据通过远端存储和获取
*/
export const handleStorageMemory = (wantSaveData, callback) => {
  if (!wantSaveData) {
    return;
  }
  setMemory({ key: JSON.stringify(wantSaveData) })
    .then((result) => {
      console.log('debug-result111', result);
      const { data } = result || {};
      const { key } = data || {};
      callback && callback(key);
    })
    .catch((error) => {
      Toast.info('系统忙不过来了');
    });
};
/*
  第三方支付进入待支付页面的方法
*/
export const goPendingPayPage = (
  key,
  payWay,
  repayApplyNo = '',
  isReLoadPending = false,
  countTime = 0,
) => {
  console.log('debug-devicexxxxxx', device);
  // 如果在微信小程序中，打开小程序原生页面， 否则打开h5页面
  const weappUrl = `huanbei://lc/confirmPendingRepayPage?payWay=${payWay}&storageKey=${key}&repayApplyNo=${repayApplyNo}&isReLoadPending=${isReLoadPending}&countTime=${countTime}`; // 小程序使用该链接
  const webUrl = `${window?.location?.origin}/taroweb/pending-repay?payWay=${payWay}&storageKey=${key}&repayApplyNo=${repayApplyNo}&isReLoadPending=${isReLoadPending}&countTime=${countTime}`; // h5使用该链接
  const routePath = `/taroweb/pending-repay`;
  const path = parseUrl(routePath, {
    // 离线包使用该链接
    payWay,
    storageKey: key,
    repayApplyNo,
    isReLoadPending,
    countTime,
  });
  const mpaasPath = `huanbei://lc/wm?relativeUrl=${encodeURIComponent(
    path?.url,
  )}`;
  let endUrl = webUrl;
  if (device.wechat && (device.weWebview || device.taroIframe)) {
    endUrl = weappUrl;
  }
  if (device.isInApp) {
    if (device.mpaas) {
      endUrl = mpaasPath;
    }
    if (device.dmlife) {
      endUrl = webUrl;
    }
  }
  if (isReLoadPending) {
    Toast.info('您尚未完成支付，即将重新跳转');
    setTimeout(() => {
      ShuheAPI.openUrl(endUrl);
    }, 1500);
  } else {
    ShuheAPI.openUrl(endUrl);
  }
};

/*
    第三方支付 待支付页返回后的兜底逻辑  查询状态并依据状态弹窗或跳转
  */
/*
    查询订单状态
  */
export const handlePendingStatus = (orgData, callback, ignoreErr) => {
  const { data, repayToken, payWay } = orgData || {};
  const { repayApplyNo } = data || {};
  // 存在则查询订单状态
  if (repayApplyNo) {
    // fetch status
    Loading.show();
    getRepayStateByApplyNo({ repayApplyNo })
      .then((orgRes) => {
        Loading.hide();
        // 字段映射
        const res = {
          data: {
            // 支付状态
            payState: orgRes?.data?.deductStatusStr,
            // 解锁状态
            lockStatus: orgRes?.data?.repayStatusStr,
          },
        };
        console.log('debug-getRepayState1-result', res);
        callback?.(orgData, res);
      })
      .catch((err) => {
        Loading.hide();
        if (!ignoreErr) {
          Toast.info(err?.message || '系统忙不过来了');
        }
      });
  }
};
// 依据流程设计 处理不同支付/解锁状态的响应
export const handleRepayState = (orgData, res) => {
  const {
    data,
    repayToken,
    payWay,
    repayStausMap,
    actions,
    countPendingPageTime,
  } = orgData || {};
  const { changeEnterPayPengingStatus, changeCountPendingPageTime } =
    actions || {};
  const { payState } = res?.data || {};
  // 支付成功，代表已进入过结果页，关闭当前“支付确认“页
  if (repayStausMap?.successMap?.includes(payState)) {
    changeCountPendingPageTime();
    Toast.info('支付成功');
    setTimeout(() => {
      ShuheAPI.popWindow();
    }, 800);
    return;
  }
  // 支付失败或取消，主动关单；轮询RepayState，查询RE解锁状态 :: 如果在限定时间内解锁，则提示“重新支付”并返回确认页，如果超时未解锁则提示“处理中”，无操作；
  if (repayStausMap?.failedMap?.includes(payState)) {
    changeCountPendingPageTime();
    if (device.isInApp) {
      // app中可以保证回到“确认页”时已经处于关单解锁状态，无需处理，
    } else {
      // 在非app环境（小程序）中，为保证非正常返回的情况，调用一次关单并正常提示
      // 关单, 并在回调中执行“轮询RE解锁状态”
      handleClosePayNotify(orgData, fetchLockedState);
    }
    return;
  }
  // 未支付，再次进入待支付页面， 此时需要带入 参数1 isReLoadPending 表示'展示弹窗'且'不主动拉起支付', 参数2 countTime 表示第一次进入页面计时，用来减扣倒计时
  if (repayStausMap?.undoneMap?.includes(payState)) {
    changeEnterPayPengingStatus();
    handleStorageMemory({ data, repayToken: repayToken || '' }, (key) => {
      goPendingPayPage(
        key,
        payWay,
        data?.repayApplyNo,
        true,
        countPendingPageTime?.countTime || 0,
      );
    });
  }
};
// 关单
const handleClosePayNotify = (orgData, callback) => {
  const { data, repayToken } = orgData || {};
  if (!repayToken) {
    return;
  }
  const params = {
    repayToken,
    status: 'cancel',
    repayLogId: data?.repayLogId || '',
    operationType: 'CHANGE_PAY_TYPE', // 触发当前关单的场景为：小程序右滑关闭待支付页，此时算作用户主动关单传入参数
  };
  Loading.show();
  cancelOrder(params)
    .then((res) => {
      Loading.hide();
      callback && callback(orgData);
    })
    .catch((err) => {
      Loading.hide();
      Toast.info(err?.message || '系统忙不过来了');
      /*
        关单失败，展示弹窗?，弹窗文案“支付状态处理中，请重试”， 以便流程继续
      */
    });
};

// 轮询RE解锁状态
const fetchLockedState = (orgData) => {
  const { pollingReleteStatus, actions } = orgData || {};
  const { isOverTime, fetchTimer } = pollingReleteStatus || {};
  const { changePollingReleteStatus } = actions || {};
  console.log('debug-进入了轮询');
  if (isOverTime) {
    Toast.info('支付状态处理中，请重试');
    /*
      查询超时 未解锁 显示弹窗?, 弹窗文案“支付状态处理中，请重试”， 以便流程继续
    */
    // 状态重置
    changePollingReleteStatus({ isOverTime: false });
    return;
  }
  if (!fetchTimer) {
    console.log('debug-启动定时器关单后查询解锁状态', isOverTime);
    const timer = setTimeout(() => {
      changePollingReleteStatus({ isOverTime: true });
      clearTimeout(timer);
      changePollingReleteStatus({ fetchTimer: null });
    }, 3000);
    changePollingReleteStatus({ fetchTimer: timer });
  }
  handlePendingStatus(orgData, reFetchLockStateCallback, true);
};

const reFetchLockStateCallback = (orgData, res) => {
  const { repayStausMap, pollingReleteStatus, actions } = orgData || {};
  const { changePollingReleteStatus } = actions || {};
  const { fetchTimer } = pollingReleteStatus || {};
  const { lockStatus } = res?.data || {};
  /*
    状态查询，当状态不满足时，继续查询状态
  */
  /*
    已经解锁，提示，停留在当前页面，可继续操作支付
  */
  if (repayStausMap?.orderUnlocked?.includes(lockStatus)) {
    // Toast.info('请重新发起还款');
    // 状态重置
    clearTimeout(fetchTimer);
    changePollingReleteStatus({
      fetchTimer: null,
      isOverTime: false,
    });
    return;
  }
  setTimeout(() => {
    fetchLockedState(orgData);
  }, 0);
};
