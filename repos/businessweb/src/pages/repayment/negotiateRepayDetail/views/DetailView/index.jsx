import './index.less';

import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useRef, useState } from 'react';

import { composeParams } from '@/utils/composeParams';

import { BottomPopupV2, ModalTip } from '../../../components';
import { LOCAL_STORAGE_KEYS } from '../../../contant';
import {
  checkedV2,
  disableCheckedIconV2,
  rightArrowV2,
  uncheckedV2,
} from '../../../img';
import {
  checkRepayIsH5,
  getNegotiateDetailBillList,
  setMemory,
} from '../../../services';

const DetailView = () => {
  const prefixCls = 'negotiateDetailView';
  const [isCheckAll, setIsCheckAll] = useState(false);
  const [checkList, setCheckList] = useState([]);
  const [isDisableSubmit, setIsDisableSubmit] = useState(true);

  const [bottomPopupVisible, setBottomPopupVisible] = useState(false);
  const [bottomPopupConfig, setBottomPopupConfig] = useState({});

  const [errorTipsModalVisible, setErrorTipsModalVisible] = useState(false);
  const errorTipsModalConfig = useRef({});

  const getPageData = () => {
    const getPageDataSuccess = (resp) => {
      const { data = {} } = resp || {};
      const { negotiateStagePlanList = [] } = data;
      setCheckList(
        negotiateStagePlanList?.map(
          (itm) => ({ ...itm, isChecked: false } || []),
        ),
      );
    };

    const getPageDataFail = (err) => {
      console.log('getPageDataFail err: ', err);
      Toast.info(err?.message || '系统异常，请稍后再试', '', 1500);
    };

    const { orderNo = '' } = composeParams();

    return getNegotiateDetailBillList({
      orderNo,
    }).then(getPageDataSuccess, getPageDataFail);
  };

  const checkIsAllChecked = () => {
    let defaultAllchecked = false;
    if (checkList.length === 0) {
      return defaultAllchecked;
    } else {
      defaultAllchecked = checkList.every((itm) =>
        itm.isDisable ? true : itm.isChecked,
      );
      return defaultAllchecked;
    }
  };

  const checkIsAllDisable = () => {
    let count = 0;
    checkList.forEach((i) => i.isDisable && count++);
    return count === checkList.length;
  };

  const checkIsEmptyChecked = () =>
    checkList.some((itm) => (itm.isDisable ? false : itm.isChecked));

  const handleShowErrorTips = (content) => {
    const showErrorModalConfig = {
      content,
      buttons: [
        {
          name: '我知道了',
          onClick: () => {
            setErrorTipsModalVisible(false);
          },
        },
      ],
    };

    errorTipsModalConfig.current = showErrorModalConfig;
    setErrorTipsModalVisible(true);
  };

  const generateCheckBoxIcon = (gray, checkStatus) => {
    if (gray) {
      return disableCheckedIconV2;
    } else if (checkStatus) {
      return checkedV2;
    } else {
      return uncheckedV2;
    }
  };

  const generateBottomPopupConfig = (contentData, idx) => {
    const configData = {
      title: `${idx + 1}/${checkList.length}期`,
      onClick: () => {
        setBottomPopupVisible(false);
      },
      data: contentData,
    };
    setBottomPopupConfig(configData);
  };

  const renderBillItem = (itm, i, orig) => {
    const itmPrefixCls = `${prefixCls}-billItem`;
    const {
      orderNo = '',
      isDisable = false,
      isChecked = false,
      repaymentDate = '',
      stageDesc = '',
      repayAmount = '',
      repayStatus = '',
    } = itm || {};

    const checkBoxIcon = generateCheckBoxIcon(isDisable, isChecked);

    const isLast = i === orig.length - 1;

    const handleRightClick = (billItem, idx) => {
      const { negotiateStagePlanDetailList = [] } = billItem || {};
      generateBottomPopupConfig(negotiateStagePlanDetailList, idx);
      setBottomPopupVisible(true);
    };

    const handleCheckBoxClick = (idx) => {
      const generateNewCheckList = (prev) => {
        const targetItm = prev[idx] || {};
        const {
          isChecked: targetChecked = false,
          isDisable: targetDisable = false,
        } = targetItm;
        if (targetDisable) return prev;

        const newCheckedVal = !targetChecked;
        const newList = prev.map((bill, index) => {
          const { isDisable: disable = false } = bill || {};
          if (disable) {
            bill.isChecked = false;
            return bill;
          }
          if (newCheckedVal) {
            if (index <= idx) {
              bill.isChecked = newCheckedVal;
            } else {
              bill.isChecked = false;
            }
          } else if (index < idx) {
            bill.isChecked = true;
          } else {
            bill.isChecked = newCheckedVal;
          }
          return bill;
        });

        return newList;
      };

      setCheckList(generateNewCheckList);
    };

    return (
      <div key={`${orderNo}-${i}`} className={itmPrefixCls}>
        <div
          className={`${itmPrefixCls}-planCell`}
          style={isLast ? { borderBottom: 'none' } : {}}
        >
          <div
            className={`${itmPrefixCls}-leftContainer`}
            onClick={() => handleCheckBoxClick(i)}
          >
            <div className={`${itmPrefixCls}-checkBox`}>
              <img
                className={`${itmPrefixCls}-checkBoxImg`}
                src={checkBoxIcon}
              />
            </div>
            <div className={`${itmPrefixCls}-planTimeContainer`}>
              <div className={`${itmPrefixCls}-planTime`}>{repaymentDate}</div>
              <div className={`${itmPrefixCls}-planNumber`}>{stageDesc}</div>
            </div>
          </div>
          <div
            className={`${itmPrefixCls}-rightContainer`}
            onClick={() => handleRightClick(itm, i)}
          >
            <div className={`${itmPrefixCls}-planAmountContainer`}>
              <div className={`${itmPrefixCls}-planAmount`}>{repayAmount}</div>
              <div
                className={`${itmPrefixCls}-planStatus`}
                dangerouslySetInnerHTML={{ __html: repayStatus }}
              />
            </div>
            <div className={`${itmPrefixCls}-planArrowContainer`}>
              <img
                className={`${itmPrefixCls}-planArrowImage`}
                src={rightArrowV2}
              />
            </div>
          </div>
        </div>
      </div>
    );
  };

  const renderBottomBtn = () => {
    const btnPrefixCls = `${prefixCls}-bottomBtn`;

    const countCheckedBill = () =>
      checkList.reduce((pre, i) => (i.isChecked ? ++pre : pre), 0);

    const countCheckedBillAmount = () => {
      const amount = checkList.reduce(
        (pre, i) => (i.isChecked ? pre + i.unPaidAmount : pre),
        0,
      );
      return amount.toFixed(2);
    };

    const handleAllCheckClick = () => {
      if (checkIsAllDisable()) return;
      const newCheckAllVal = !isCheckAll;
      const generateNewCheckList = (itm) => {
        if (itm.isDisable) {
          itm.isChecked = false;
        } else {
          itm.isChecked = newCheckAllVal;
        }
        return itm;
      };
      setIsCheckAll(newCheckAllVal);
      setCheckList((preList) => preList.map(generateNewCheckList));
    };

    const handleSubmitClick = () => {
      if (isDisableSubmit) return;

      const submitStageList = checkList.filter((itm) => {
        const { isDisable = false, isChecked = false } = itm || {};
        if (isDisable) {
          return false;
        } else {
          return isChecked;
        }
      });

      const repaymentList = [];
      const repaymentType = 'RECENT_DAY';

      submitStageList.forEach((bill) => {
        const { pendingNo, stageNo, orderNo } = bill || {};
        repaymentList.push({ pendingNo, stageNo, orderNo });
      });

      const { channel: chn = '' } = composeParams();
      const negotiateSubmitParams = {
        repaymentList,
        billCycleList: [],
        repaymentType,
        productType: '',
        displayReserve:
          chn === 'atocusserdg' ||
          chn === 'atocusserdgwx' ||
          chn === 'autocsofflinerepay',
        repayEntrance: chn,
      };

      const submitSuccess = (resp) => {
        // TODO: 方便本地调试，不跳转
        // return;
        const { data = {} } = resp || {};
        const tmpData = { ...data, ...negotiateSubmitParams };
        const localSaveData = JSON?.stringify(tmpData);
        window?.localStorage?.setItem(
          LOCAL_STORAGE_KEYS.confirm,
          localSaveData,
        );
        const remoteSaveData = { key: localSaveData };

        const setMemorySuccess = ({ data: memoryRes }) => {
          const { key: confirmKey } = memoryRes || {};
          const { channel = '' } = composeParams();

          let url = `${window?.origin}${window?.head?.CONTEXT_PATH}repayment-confirm?pageId=repayment_confirm&surveyPageId=repayment_confirm&confirmKey=${confirmKey}&channel=${channel}`;

          if (device.mpaas) {
            url = `huanbei://mPaaS/repaymentConfirm?surveyPageId=repayment_confirm&confirmKey=${confirmKey}&channel=${channel}`;
          }
          ShuheAPI.openUrl(url, null, { beginFlow: true });
        };

        const setMemoryFail = (err) => {
          console.log('setMemoryFail', err);
        };

        setMemory(remoteSaveData).then(setMemorySuccess, setMemoryFail);
      };

      const submitFail = (e) => {
        handleShowErrorTips(e?.message || '请按顺序勾选未还账期进行还款');
      };

      const submitFinished = () => {
        Loading.hide();
      };

      Loading.show('加载中');
      checkRepayIsH5(negotiateSubmitParams)
        .then(submitSuccess, submitFail)
        .finally(submitFinished);
    };

    return (
      <div className={btnPrefixCls}>
        <div className={`${btnPrefixCls}-allCheckBox`}>
          <div
            className={`${btnPrefixCls}-allCheckBtn`}
            onClick={handleAllCheckClick}
          >
            <img
              src={generateCheckBoxIcon(checkIsAllDisable(), isCheckAll)}
              className={`${btnPrefixCls}-allCheckBtnImg`}
            />
            <div className={`${btnPrefixCls}-allCheckBtnText`}>全选</div>
          </div>
          <div className={`${btnPrefixCls}-countBox`}>
            <div className={`${btnPrefixCls}-billCount`}>
              已选<span>{`${countCheckedBill()}`}</span>笔
            </div>
            <div className={`${btnPrefixCls}-billCountValue`}>
              共计<span>{`¥${countCheckedBillAmount()}`}</span>
            </div>
          </div>
        </div>
        <div
          className={`${btnPrefixCls}-submitBtn ${
            isDisableSubmit ? `${btnPrefixCls}-disableSubmit` : ''
          }`}
          onClick={handleSubmitClick}
        >
          提交还款
        </div>
      </div>
    );
  };

  const renderBottomPopupTopAreaItem = (stagePlan, idx) => {
    const topItmPrefixCls = `${prefixCls}-bottomPopupContent-topArea__topAreaItem`;
    const { key = '', value = '' } = stagePlan || {};

    return (
      <div key={idx} className={topItmPrefixCls}>
        <div className={`${topItmPrefixCls}-left`}>{key}</div>
        <div className={`${topItmPrefixCls}-right`}>{value}</div>
      </div>
    );
  };

  const renderBottomPopupContent = (contentData) => {
    const btmPopupPrefixCls = `${prefixCls}-bottomPopupContent`;
    const dataList = Array.from(contentData || []);

    const lastItm = dataList.pop();
    const { value: amount = '', key: amountDesc = '' } = lastItm || {};

    return (
      <div className={btmPopupPrefixCls}>
        <div className={`${btmPopupPrefixCls}-topArea`}>
          {dataList.map(renderBottomPopupTopAreaItem)}
        </div>
        <div className={`${btmPopupPrefixCls}-btmArea`}>
          <div className={`${btmPopupPrefixCls}-btmArea__desc`}>
            {amountDesc}
          </div>
          <div className={`${btmPopupPrefixCls}-btmArea__value`}>{amount}</div>
        </div>
      </div>
    );
  };

  useEffect(() => {
    const setNav = () => {
      const navBackHandler = () => {
        ShuheAPI.popWindow();
      };
      const NavbarParams = {
        title: '协商还款详情',
        backHandler: navBackHandler,
      };
      ShuheAPI.updateNavigationBar(NavbarParams);

      if (!device.isInApp) {
        document.title = '协商还款详情';
      }
    };

    setNav();

    getPageData();
  }, []);

  useEffect(() => {
    const isAllDisable = checkIsAllDisable();
    if (isAllDisable) {
      setIsCheckAll(false);
      setIsDisableSubmit(true);
    } else {
      setIsCheckAll(checkIsAllChecked());
      setIsDisableSubmit(!checkIsEmptyChecked());
    }
  }, [checkList]);

  return (
    <div className={prefixCls}>
      <div className={`${prefixCls}-billList`}>
        {checkList.map(renderBillItem)}
      </div>
      <div className={`${prefixCls}-bottomPlug`}> </div>
      {renderBottomBtn()}
      <ModalTip
        visible={errorTipsModalVisible}
        {...errorTipsModalConfig.current}
      />
      <BottomPopupV2
        visible={bottomPopupVisible}
        onClick={() => setBottomPopupVisible(false)}
        title={bottomPopupConfig.title}
      >
        {renderBottomPopupContent(bottomPopupConfig.data)}
      </BottomPopupV2>
    </div>
  );
};

export default DetailView;
