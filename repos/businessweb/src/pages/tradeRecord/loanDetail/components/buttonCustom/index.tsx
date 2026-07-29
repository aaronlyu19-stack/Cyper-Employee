import { device } from '@shuhejs/device';
import { useEffect, useMemo, useRef } from 'react';

import { composeParams } from '@/utils/composeParams';
import {
  EVENT_TYPE,
  FLOW_TRACK_EVENTS,
  flowTrack,
  generateFlowId,
  saveFlowId,
  TRACK_FIELD,
} from '@/utils/flowTrack';

import {
  BUTTON_TYPES,
  NOTICE_ACTICE_MAP,
  REPAY_PLAN_STATUS_MAP,
  REPAY_STATUS_MAP,
} from '../../constant';
import styles from './style.less';

const ButtonCustom = (props: any) => {
  const { loanDetailStore = {}, actions, track, trackExtra } = props;
  const { dataSource = {}, btnStyleMap = {} } = loanDetailStore;
  const { buttomButton = {}, orderStatus, orderNo } = dataSource;
  const { buttonName, buttonType } = buttomButton;

  const bottomAreaRef = useRef();

  const handleClick = () => {
    const isfixed = btnStyleMap?.[buttonType] === 'fixed';
    let action = null;
    // 联系客服
    if (buttonType === BUTTON_TYPES.CUSTOMER) {
      action = actions?.[NOTICE_ACTICE_MAP.TO_CUSTOM];
    }
    // 查看协商还款
    if (buttonType === BUTTON_TYPES.NEGOTIATE_REPAY) {
      action = actions?.[NOTICE_ACTICE_MAP.TO_CONSULT];
    }
    // 提前还款
    if (buttonType === BUTTON_TYPES.EARLY_REPAY) {
      // 生成并保存 flowId
      const flowId = generateFlowId();
      saveFlowId(flowId);

      const { uid, p_u } = composeParams();

      // 上报提前结清按钮点击埋点
      flowTrack({
        eventName: FLOW_TRACK_EVENTS.EARLY_REPAY_CLICK,
        eventType: EVENT_TYPE.CLICK,
        [TRACK_FIELD.USER_ID]: uid || p_u,
        [TRACK_FIELD.ORDER_ID]: orderNo,
      });
      action = () =>
        actions?.[NOTICE_ACTICE_MAP.TO_REPAY]?.(false, null, {
          enableEarlySettlementSurvey: true,
        });
      isfixed ? track('page134_35_687') : track('page134_42_694');
      trackExtra('page81_4_814', {
        stage_no: dataSource?.repayPlanInfoItem
          ?.filter(
            (item) =>
              ![REPAY_PLAN_STATUS_MAP.CLEAR].includes(item.planRepayStatus),
          )
          ?.map((itm) => itm.stagePlanNo),
      });
    }
    // 前往合作机构处理/查询
    if (
      buttonType === BUTTON_TYPES.SOLD_REPAY ||
      buttonType === BUTTON_TYPES.SOLD_QUERY
    ) {
      action = actions?.[NOTICE_ACTICE_MAP.TO_SOLD_DETAIL];
    }
    // 还款处理中'REPAY_PROCESSING'，无操作
    action && action();
  };

  useEffect(() => {
    const isfixed = btnStyleMap?.[buttonType] === 'fixed';
    // 提前还款
    if (buttonType === BUTTON_TYPES.EARLY_REPAY) {
      if (isfixed) {
        track('page134_34_686');
        track('page81_7_817');
      } else {
        track('page134_41_693');
      }
    }
  }, [btnStyleMap, buttonType]);

  const isReversedBtn = useMemo(() => {
    // 提前还款, 处理中是白底蓝边
    if (
      [BUTTON_TYPES.EARLY_REPAY, BUTTON_TYPES.REPAY_PROCESSING].includes(
        buttonType,
      )
    ) {
      return true;
    }
    return false;
  }, [buttonType]);

  const isFixedBtn = useMemo(() => {
    if (btnStyleMap?.[buttonType] === 'fixed') {
      return true;
    }
    if (btnStyleMap?.[buttonType] === 'followed') {
      return false;
    }
    // 出让订单按钮：根据 sticky 字段判断是否吸底，默认 true
    if (
      [BUTTON_TYPES.SOLD_REPAY, BUTTON_TYPES.SOLD_QUERY].includes(buttonType)
    ) {
      return buttomButton?.sticky !== false;
    }
    return false;
  }, [btnStyleMap, buttonType, buttomButton]);

  if (
    !buttonName ||
    [REPAY_STATUS_MAP.CLEAR, REPAY_STATUS_MAP.FAILED].includes(orderStatus)
  ) {
    return null;
  }

  return (
    <>
      <div
        className={`${styles.bottomButtonArea} ${
          isFixedBtn ? styles.bottomButtonAreaFixed : ''
        }`}
        ref={bottomAreaRef}
      >
        <div
          className={`${styles.bottomButton} ${
            isReversedBtn ? styles.bottomButtonReversed : ''
          } ${
            [BUTTON_TYPES.REPAY_PROCESSING].includes(buttonType)
              ? styles.bottomButtonDisabled
              : ''
          } ${isReversedBtn && !isFixedBtn ? styles.bottomButtonShort : ''}`}
          data-testid="loan-detail-bottom-button"
          onClick={handleClick}
        >
          {buttonName}
        </div>
        {!!device?.ios && <div className={`${styles.bottomSpace}`} />}
      </div>
      {isFixedBtn && (
        <div
          className={styles.bottomButtonAreaSpace}
          style={{
            width: '100%',
            minHeight: `${bottomAreaRef.current?.clientHeight}px`,
          }}
        />
      )}
    </>
  );
};

export default ButtonCustom;
