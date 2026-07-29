import { device } from '@shuhejs/device';
import { useMemo } from 'react';

import { ModalWrap } from '@/components/NormalModal';

import { repayment, settle } from './imgs';
import styles from './style.less';

const ICON_BORROW_ALERT_CLOSE = `data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAC0AAAAtCAYAAAA6GuKaAAAACXBIWXMAACE4AAAhOAFFljFgAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAHcSURBVHgB7ZgxbsIwFIZNwtCRFRjgCBEsHekNeoRygs6dytitK51KN67QqTCDUHsDusAlEqXvjxoprezEsd+b8CdZwsbx+/II8ZOVCgQCgYshrvtyMpk89/v9JbXe+XzeKmGm0+k9xVoPh8Px6XR6N80zSidJMouiaNnpdHrUZrSYkhSnBD1SnCfEo+41iW9J/KibG5kW6Xa7f/q02AILKwF+hRfVsTRNj6b5xkzjLim737TYbTkmkXGdMP3C88PhsDFdU/tMk9ynpLhJeLfbrequq5UGUuKuwqBRGnCL+wgDK2nAJe4rDKylga84hzBoJQ1cxbmEQWtp0FacUxg4SQNbcW5h4CwNmsQlhIsYigGSuyO513/DG2qz6gCHMPDKdIku48S4OodLGLBIA4N4AadwsZ7iZaQbzLJspBhhy7TuT1fCXR2ySBuE36glZYdT3Fva9Frb7/cLqbLWS7rpPSxV1jpL224cEuJO0m13Om7x1tKuWzOneCtp31qCS9xamqv44RC3kuau1nzFG6Wlyksf8aazPBHhEldxYz2Ns7w4jj+UkHAVXT1O/RvaVTe6+dZneVLCgI7AVnmez23n25zloftAd71WguBRGQwGX/TximK+SMcLBAKXyA+sUX8dwzS/fQAAAABJRU5ErkJggg==`;

export interface IDialogData {
  // 弹窗标题
  title: string;
  // 本笔订单资方名称
  bankName?: string;
  // 上线后该条字段废弃
  bankNameDesc?: string;
  // 黑暗期描述
  repayDarkDesc: string;
  // 黑暗期值
  multiRepayDarkVoList: RepayDarkVo[];
  // 还款规则明细
  repayRuleDetailTips: string;
  // 按期还款标题
  repayPlanTitle: string;
  // 还款日是否支持还款
  expireRepay: string;
  // 是否支持还款日前还款
  earlyRepay: string;
  // 是否支持部分还款
  appBeforePartRepayExceed: string;
  // 放款后X天内不得还款
  repayLimitByRepayPlanDesc: string;
  // 提前结清标题
  earlySettleTitle: string;
  // 放款后X天内不得提前结清
  repayLimitByEarlySettleDesc: string;
  // 提前结清有违约金
  containClearEarlyFee: string;
  // 支持最后一期提前结清
  clearEarlyOnlyLastPlan: string;
  // 固定展示提前结清将收回已享受优惠
  earlySettleTips: string;
}
interface RepayDarkVo {
  // 还款黑暗期开始日期
  repayDarkStartDate: string;
  // 还款黑暗期开始时间
  repayDarkStartTime: string;
  // 还款黑暗期结束日期
  repayDarkEndDate: string;
  // 还款黑暗期结束时间
  repayDarkEndTime: string;
}
interface RepayRuleDialogProps {
  visible: boolean;
  mountNode?: any;
  onCloseDialog: () => void;
  dialogData: IDialogData;
}

const RepayRuleDialog = (props: RepayRuleDialogProps) => {
  const { visible, mountNode, onCloseDialog, dialogData } = props;
  const {
    title: modalTitle = '',
    bankName = '',
    bankNameDesc = '',
    multiRepayDarkVoList = [],
    repayRuleDetailTips = '',
    repayDarkDesc = '',
  } = dialogData || {};

  const cardItem = useMemo(() => {
    const {
      repayPlanTitle = '',
      expireRepay = '',
      earlyRepay = '',
      appBeforePartRepayExceed = '',
      repayLimitByRepayPlanDesc = '',
      earlySettleTitle = '',
      clearEarlyOnlyLastPlan = '',
      containClearEarlyFee = '',
      repayLimitByEarlySettleDesc = '',
      earlySettleTips = '',
    } = dialogData || {};

    const repayRuleInfo = {
      title: repayPlanTitle,
      desc: [
        expireRepay,
        earlyRepay,
        appBeforePartRepayExceed,
        repayLimitByRepayPlanDesc,
      ],
      bgIcon: repayment,
    };

    const earlySettleInfo = {
      title: earlySettleTitle,
      desc: [
        clearEarlyOnlyLastPlan,
        containClearEarlyFee,
        repayLimitByEarlySettleDesc,
        earlySettleTips,
      ],
      bgIcon: settle,
    };

    return [repayRuleInfo, earlySettleInfo];
  }, [dialogData]);

  const getHeaderContent = (modalHeaderTitle: string) => {
    const titleStr = modalHeaderTitle || '还款规则说明';
    return (
      <div className={styles.modalHeader}>
        <span className={styles.modalCloseImage} />
        <span className={styles.modalTitle}>{titleStr}</span>
        <div className={styles.modalCloseWrapper} onClick={onCloseDialog}>
          <img
            className={styles.modalCloseImage}
            src={ICON_BORROW_ALERT_CLOSE}
          />
        </div>
      </div>
    );
  };

  const renderCardItem = (itm: any, idx: number) => {
    const { title = '', desc = [], bgIcon = '' } = itm || {};
    return title ? (
      <div key={idx} className={styles.cardBox}>
        <div className={styles.cardTitle}>
          <div>{title}</div>
          <div className={styles.cardTitleBg} />
        </div>
        <div className={styles.cardList}>
          {desc.map((text: string, i_index: number) => {
            let node: any = null;
            if (text)
              node = (
                <div key={`i_node_${i_index}`} className={styles.cardListItem}>
                  <div className={styles.cardListItemCycle} />
                  <div className={styles.cardListItemText}>{text}</div>
                </div>
              );
            return node;
          })}
        </div>
        <img className={styles.cardBoxBgImg} src={bgIcon || repayment} />
      </div>
    ) : null;
  };

  const getBodyContent = ({
    orderDesc = '',
    allDarkPhase = [],
    darkPhaseDesc = '',
    repayRuleDetail = '',
    ruleCardItems = [],
  }) => {
    const darkPhase = allDarkPhase.map((darkTime) => {
      const {
        // 还款黑暗期开始日期
        repayDarkStartDate = '',
        // 还款黑暗期开始时间
        repayDarkStartTime = '',
        // 还款黑暗期结束日期
        repayDarkEndDate = '',
        // 还款黑暗期结束时间
        repayDarkEndTime = '',
      } = darkTime;

      return `${repayDarkStartDate} ${repayDarkStartTime} - ${repayDarkEndDate} ${repayDarkEndTime} `;
    });

    return (
      <div className={styles.modalContent}>
        <div className={styles.contentTips}>
          <div className={styles.contentTipsOne}>
            {`${orderDesc || ''}${darkPhaseDesc || ''}${darkPhase.join(' ')}`}
          </div>
          <div className={styles.contentTipsTwo}>{repayRuleDetail}</div>
        </div>
        {ruleCardItems.map(renderCardItem)}
      </div>
    );
  };

  const getFooterContent = (modaleFooterText?: string) => {
    return (
      <div className={styles.modaleFooter}>
        <div
          className={styles.buttomBtn}
          onClick={() => {
            onCloseDialog('isBtn');
          }}
        >
          {modaleFooterText || '我知道了'}
        </div>
        {!!device?.ios && <div className={`${styles.bottomSpace}`} />}
      </div>
    );
  };

  return (
    <ModalWrap visible={visible} mountNode={mountNode} type="bottom">
      <div className={styles.ruleModalBox}>
        {getHeaderContent(modalTitle)}
        {getBodyContent({
          orderDesc: bankName || bankNameDesc,
          darkPhaseDesc: repayDarkDesc,
          repayRuleDetail: repayRuleDetailTips,
          allDarkPhase: multiRepayDarkVoList,
          ruleCardItems: cardItem,
        })}
        {getFooterContent()}
      </div>
    </ModalWrap>
  );
};

export default RepayRuleDialog;
