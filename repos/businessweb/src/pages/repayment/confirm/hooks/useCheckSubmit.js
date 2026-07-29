import { Loading, Toast } from '@shuhecomp/polyfill-js';
import ShuheAPI from '@shuhejs/shuheapi';
import { useState } from 'react';

import ComponentTrack from '@/lib/component-track/componentTrack';

import { REPAY_CONFIRM_POINT } from '../../buriedPoint';
import { checkRepayIsH5, submitRepayAudit } from '../../services';
import { bizTrack, checkBinding } from '../../util';

const { onComponentTrack } = ComponentTrack;

const useCheckSubmit = () => {
  const pageName = '输入还款金额页';
  const [tipVisible, setTipVisible] = useState(false);
  const [settleVisible, setSettleVisible] = useState(false);
  const [modalConfig, setModalConfig] = useState({});
  const { channel = '' } = ShuheAPI.allParams() || ShuheAPI.getUrlParams();

  const handleErrorTip = (content) => {
    const config = {
      content,
      buttons: [
        {
          name: '我知道了',
          onClick: () => {
            onComponentTrack('click_main_btn', { bizKey: 'repayment' });
            bizTrack(`${pageName}_提交还款_拦截弹窗_我知道了_曝光`, {
              reason: content,
            });
            setTipVisible(false);
          },
        },
      ],
    };
    bizTrack(`${pageName}_提交还款_拦截弹窗_曝光`, { reason: content });
    setModalConfig(config);
    setTipVisible(true);
  };

  const handleEarlySettle = (
    { earlySettleOrderNoList, popInfo },
    productType,
  ) => {
    const {
      backgroundImageUrl,
      message,
      orderDesc,
      title,
      positiveInfo,
      negativeInfo,
    } = popInfo || {};
    const buttons = [];

    const onBtnClick = (name, action) => {
      if (action === 'SUBMIT_AUDIT') {
        onComponentTrack('click_main_btn', { bizKey: 'repayment' });
        Loading.show('加载中');
        submitRepayAudit({ earlySettleOrderNoList, productType })
          .then((resp) => {
            Loading.hide();
            handleEarlySettle(resp.data, productType);
          })
          .catch((e) => {
            Loading.hide();
            checkBinding(e, () => {
              setSettleVisible(false);
              handleErrorTip(e?.message || '系统异常，请稍后再试');
            });
          });
      } else {
        onComponentTrack('click_secondary_btn', { bizKey: 'repayment' });
        setSettleVisible(false);
      }
      bizTrack(`${pageName}_确认还款_提前结清拦截弹窗_${title}_${name}_点击`);
    };

    [negativeInfo, positiveInfo].forEach((itm) => {
      if (itm) {
        const { text, action } = itm || {};
        buttons.push({
          name: text,
          onClick: () => onBtnClick(text, action),
        });
      }
    });

    const config = {
      bgUrl: backgroundImageUrl,
      title,
      content: message,
      desc: orderDesc,
      buttons,
    };
    bizTrack(`${pageName}_确认还款_提前结清拦截弹窗_${title}_曝光`);
    setSettleVisible(true);
    setModalConfig(config);
  };

  const checkRepay = async (params, callback) => {
    try {
      params = {
        ...params,
        // displayReserve 作用为标示是否为客服入口（可忽略，原因：当前由 repayEntrance 透传 channel, 并由策略输出支付方式及默认选中）
        displayReserve:
          channel === 'atocusserdg' ||
          channel === 'atocusserdgwx' ||
          channel === 'autocsofflinerepay',
        repayEntrance: channel,
      };
      const resData = await checkRepayIsH5(params);
      let { data } = resData;

      if (!data) {
        Toast.info('系统忙不过来了，请稍后重试');
        return false;
      }

      if (data.showDialog) {
        handleEarlySettle(data, params.productType);
      } else {
        data = { ...data, ...params };
        callback && callback(data);
      }
    } catch (e) {
      checkBinding(e, () => {
        handleErrorTip(e?.message || '系统异常，请稍后再试');
      });
      bizTrack(`${REPAY_CONFIRM_POINT.AMOUNT_CONFIRM_FAIL}_${e?.message}`);
    } finally {
      Loading.hide();
    }
  };

  const checkSubmit = (params, callback) => {
    Loading.show('加载中');
    checkRepay(params, callback);
  };

  return {
    tipVisible,
    settleVisible,
    modalConfig,
    checkSubmit,
  };
};

export default useCheckSubmit;
