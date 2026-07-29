import { setStyle } from '@shuhejs/utils';
import { useEffect, useRef, useState } from 'react';

import {
  checkedIcon,
  infoDetailIcon,
  modalCloseIcon,
  noteIcon,
  uncheckedIcon,
} from './imgs';
import styles from './index.less';

const BILL_REPAY_TYPE_MAP = {
  FREE_REPAY: 'FREE_REPAY', // 灵活还款
  ANY_REPAY: 'ANY_REPAY', // 随机随还
};

let scrollTop = 0;

const initDataSource = (dataSource: any) => {
  const { repayPlanDetails = [] } = dataSource || {};
  const newRepayPlanDetails = repayPlanDetails.map((itm: any) => ({
    ...itm,
    isSelected: true,
  }));
  const newDataSource = {
    ...dataSource,
    repayPlanDetails: newRepayPlanDetails,
  };

  return newDataSource || {};
};

const OverdueRepayModal = (props) => {
  const {
    track = () => {},
    visible = false,
    mask = true,
    dialogWrapperCls,
    dialogContentCls,
    dialogBodyCls,
    onClose,
    onConfirm,
    dataSource,
    onIconClick,
  } = props;

  const trackFuncRef = useRef<any>([]); // 记录需要的埋点（为防止每次render重复埋点）
  const [modalData, setModalData] = useState(initDataSource(dataSource));

  const [isSelectedAll, setIsSelectedAll] = useState(false);

  const countSelectedStage = () => {
    const { repayPlanDetails = [] } = modalData || {};

    const selectedStage = repayPlanDetails.filter((itm) => itm.isSelected);

    const totalAmt =
      selectedStage.reduce((acc, itm) => acc + itm.repayAmt, 0) / 100;

    return [selectedStage.length, totalAmt.toFixed(2), selectedStage];
  };

  const checkIsSelectedAll = () => {
    const { repayPlanDetails = [] } = modalData || {};

    let defaultSelectedAll = false;

    if (repayPlanDetails.length > 0) {
      defaultSelectedAll = repayPlanDetails.every((itm: any) => itm.isSelected);
    } else {
      defaultSelectedAll = false;
    }

    return defaultSelectedAll;
  };

  const renderHeader = () => {
    const { overDueOrderPopupTitle = '' } = modalData || {};
    return (
      <div className={styles.modalHeader}>
        <span className={styles.modalCloseImage} />
        <span className={styles.modalTitle}>
          {overDueOrderPopupTitle || '逾期合并还款'}
        </span>
        <div
          className={styles.modalCloseWrapper}
          onClick={() => onClose && onClose()}
        >
          <img className={styles.modalCloseImage} src={modalCloseIcon} />
        </div>
      </div>
    );
  };

  const renderBillList = (billList) => {
    const {
      lendAmt = '',
      billRepayTypeTag = '',
      repayPlanDetails = [],
    } = billList || {};
    const isFreeRepay = billRepayTypeTag === BILL_REPAY_TYPE_MAP.FREE_REPAY;

    const renderBillItm = (itm, idx) => {
      const {
        currentBillRepayInfo = '',
        repayAmtStr = '',
        repayDayStr = '',
        exceedDaysTag: repayDateTag = '',
        rebateDesc = '',
        hadRepayAmtStr = '',
        hadRepayAmtExplain = '',
        isSelected = false,
      } = itm;

      const handleSelect = (i: number) => {
        track?.('page134_15_667');
        setModalData((prev: any) => {
          const { repayPlanDetails: checkList = [] } = prev;
          const targetItm = checkList[i];
          const newSelectedVal = !targetItm.isSelected;

          const newCheckList = checkList.map((checkedItm, index) => {
            if (newSelectedVal) {
              if (index <= i) {
                checkedItm.isSelected = newSelectedVal;
              } else {
                checkedItm.isSelected = false;
              }
            } else if (index < i) {
              checkedItm.isSelected = true;
            } else {
              checkedItm.isSelected = newSelectedVal;
            }

            return checkedItm;
          });

          return {
            ...prev,
            repayPlanDetails: newCheckList,
          };
        });
      };

      const handleInfoDetailClick = () => {
        track?.('page134_18_670');
        onIconClick &&
          onIconClick({
            message: hadRepayAmtExplain,
          });
      };

      trackFuncRef.current.push('page134_14_666');
      if (repayDateTag) {
        trackFuncRef.current.push('page134_13_665');
      }
      if (hadRepayAmtStr) {
        trackFuncRef.current.push('page134_17_669');
      }
      if (rebateDesc) {
        trackFuncRef.current.push('page134_19_671');
      }

      return (
        <div className={styles.billStageItmBox} key={`${idx}-${repayAmtStr}`}>
          <div
            className={styles.billStageItmLeftBox}
            onClick={() => handleSelect(idx)}
          >
            <img
              className={styles.stageSelectIcon}
              src={isSelected ? checkedIcon : uncheckedIcon}
            />
          </div>
          <div className={styles.billStageItmRightBox}>
            <div className={styles.billStageInfo}>
              <div className={styles.billStageText}>
                <span className={styles.date}>{repayDayStr}</span>
                {Boolean(currentBillRepayInfo) && (
                  <span className={styles.desc}>{currentBillRepayInfo}</span>
                )}
              </div>
              {Boolean(repayDateTag) && (
                <div className={styles.billStageTag}>{repayDateTag}</div>
              )}
            </div>
            <div className={styles.billStageAmount}>
              <span className={styles.dollar}>¥</span>
              <span className={styles.amt}>{repayAmtStr}</span>
            </div>
            {Boolean(rebateDesc) && (
              <div className={styles.billStageRebateDesc}>{rebateDesc}</div>
            )}
            {Boolean(hadRepayAmtStr) && (
              <div className={styles.billStageHadRepayAmtBox}>
                <span className={styles.billStageHadRepayAmtText}>
                  {hadRepayAmtStr}
                </span>
                <img
                  className={styles.billStageHadRepayAmtIcon}
                  src={infoDetailIcon}
                  onClick={handleInfoDetailClick}
                />
              </div>
            )}
          </div>
        </div>
      );
    };

    return (
      <div className={styles.billBox}>
        <div className={styles.billTitleBox}>
          <div className={styles.title}>
            <img className={styles.noteIcon} src={noteIcon} />
            <span className={styles.titleText}>{lendAmt}</span>
          </div>
          {isFreeRepay && <div className={styles.freeTag}>灵活还款</div>}
        </div>
        {repayPlanDetails.map(renderBillItm)}
      </div>
    );
  };

  const renderBody = () => {
    const setDialogBodyCls = () => {
      const cls = [styles.dialogBody];
      dialogBodyCls && cls.push(dialogBodyCls);
      return cls.join(' ');
    };

    const { repayExplain = '' } = modalData || {};

    return (
      <div className={setDialogBodyCls()}>
        <div className={styles.billDesc}>{repayExplain}</div>
        <div className={styles.billListViewArea}>
          {renderBillList(modalData)}
        </div>
      </div>
    );
  };

  const renderFooter = () => {
    const [stageNum, stageAmt, selectedStageList] = countSelectedStage();

    const isDisableBtnClick = !stageNum;

    const disableBtnStyl = {
      background: 'linear-gradient(125deg, #99E1F5 11.89%, #AFCBF5 100%)',
    };

    const handleBtnClick = () => {
      if (isDisableBtnClick) return;

      onConfirm && onConfirm(selectedStageList);
    };

    const handleClickSelectedAll = () => {
      track?.('page134_16_668');
      const newVal = !isSelectedAll;
      const generateNewSelectedStageList = (itm: any) => ({
        ...itm,
        isSelected: newVal,
      });
      setIsSelectedAll(newVal);
      setModalData((prev) => ({
        ...prev,
        repayPlanDetails: prev.repayPlanDetails.map(
          generateNewSelectedStageList,
        ),
      }));
    };

    return (
      <div className={styles.submitBox}>
        <div className={styles.countBox}>
          <div className={styles.selectStatus} onClick={handleClickSelectedAll}>
            <img
              className={styles.selectIcon}
              src={isSelectedAll ? checkedIcon : uncheckedIcon}
            />
            <span className={styles.text}>全选</span>
          </div>
          <div className={styles.countNum}>
            已选
            <span className={styles.billNum}>{stageNum}</span>期 共计¥
            <span className={styles.amount}>{stageAmt}</span>
          </div>
        </div>
        <div
          className={styles.submitBtn}
          onClick={handleBtnClick}
          style={isDisableBtnClick ? disableBtnStyl : {}}
        >
          立即还款
        </div>
      </div>
    );
  };

  const handleClickContent = (e) => {
    // 弹窗区域禁止事件冒泡
    e.stopPropagation();
  };

  const setDialogWrapperCls = () => {
    const cls = [styles.dialogWrapper];

    dialogWrapperCls && cls.push(dialogWrapperCls);

    return cls.join(' ');
  };

  const setDialogContentCls = () => {
    const cls = [styles.dialogContent];

    dialogContentCls && cls.push(dialogContentCls);

    return cls.join(' ');
  };

  useEffect(() => {
    const allowBodyScrolling = () => {
      setStyle(document.body, { top: '0px' });
      document.body.classList.remove(styles.pageHidden);
      if (scrollTop) {
        if (document.scrollingElement) {
          document.scrollingElement.scrollTop = scrollTop;
        } else {
          document.body.scrollTop = scrollTop;
          document.documentElement.scrollTop = scrollTop;
        }
        scrollTop = 0;
      }
    };

    const forbidBodyScrolling = () => {
      if (document.scrollingElement) {
        scrollTop = document.scrollingElement.scrollTop;
      } else {
        scrollTop = Math.max(
          window.pageYOffset,
          document.documentElement.scrollTop,
          document.body.scrollTop,
        );
      }

      setStyle(document.body, { top: `${-scrollTop}px` });
      document.body.classList.add(styles.pageHidden);
    };

    visible ? forbidBodyScrolling() : allowBodyScrolling();
  }, [visible]);

  const dataSourceRef = useRef<any>(null);
  useEffect(() => {
    // 仅当dataSource有实际变化时，才重新初始化本组件数据状态
    if (JSON.stringify(dataSource) !== JSON.stringify(dataSourceRef.current)) {
      setModalData(initDataSource(dataSource) || {});
      dataSourceRef.current = dataSource;
    }
  }, [dataSource]);

  useEffect(() => {
    setIsSelectedAll(checkIsSelectedAll());
  }, [modalData]);

  useEffect(() => {
    track?.('page134_12_664');
  }, []);

  useEffect(() => {
    if (trackFuncRef.current?.length) {
      trackFuncRef.current?.forEach((trackId: any) => track?.(trackId));
      trackFuncRef.current = [];
    }
  }, []);

  return (
    <div
      className={styles.dialog}
      style={{ display: visible ? 'initial' : 'none' }}
    >
      {mask && <div className={styles.dialogMask} />}
      {visible && (
        <div className={setDialogWrapperCls()}>
          <div className={setDialogContentCls()} onClick={handleClickContent}>
            {renderHeader()}
            {renderBody()}
            {renderFooter()}
          </div>
        </div>
      )}
    </div>
  );
};

export default OverdueRepayModal;
