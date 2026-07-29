import './index.less';

import { Toast } from '@shuhecomp/polyfill-js';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useRef, useState } from 'react';

import { composeParams } from '@/utils/composeParams';

import { BottomPopupV2, FaceModal } from '../../../components';
import { FACE_SCENE_LIST } from '../../../faceVerify/constant';
import { startDetect } from '../../../faceVerify/face-recognition';
import {
  fetchFaceDetectInfo,
  fetchFaceResult,
} from '../../../faceVerify/services';
import {
  arrowRightGrayIcon,
  authErrorBg,
  checkedV2,
  uncheckedV2,
} from '../../../img';
import { submitNegotiateRepayFaceResult } from '../../../services';
import FaceFailView from '../FaceFailView';

const ConfirmView = (props) => {
  const prefixCls = 'confirmView';

  const { dataSource = {}, onChangeView } = props;
  const [repayCardData, setRepayCardData] = useState([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalConfig, setModalConfig] = useState({});
  const [isCheckedProtocol, setIsCheckedProtocol] = useState(false);
  const [faceModalVisible, setFaceModalVisible] = useState(false);
  const faceModalConfig = useRef({});
  const [isFaceFail, setIsFaceFail] = useState(false);
  const faceViewConfig = useRef({});
  const faceDetectStrategyConfig = useRef({});

  const getFaceDetectStrategy = () => {
    const { uid, p_u } = composeParams();
    const params = {
      uid: uid || p_u,
      scene: FACE_SCENE_LIST.NEGOTIATE_REPAYMENT_H5, // 协商还款人脸场景值NEGOTIATE_REPAYMENT_H5
      extraData: {},
    };

    const getFaceDetectStrategySuccess = (resp) => {
      const { data = {} } = resp || {};
      faceDetectStrategyConfig.current = data;
    };

    const getFaceDetectStrategyFail = (err) => {
      console.log('获取人脸策略失败: ', err);
    };

    fetchFaceDetectInfo(params).then(
      getFaceDetectStrategySuccess,
      getFaceDetectStrategyFail,
    );
  };

  const getFaceDetectResultH5 = (params) => fetchFaceResult(params);

  const getNotarizeResult = (params) => submitNegotiateRepayFaceResult(params);

  const faceDetectSuccessCallback = (data) => {
    const { otp = '' } = data || {};
    const { negotiateNo } = composeParams();
    const type = FACE_SCENE_LIST.NEGOTIATE_REPAYMENT_H5;
    const _params = {
      type,
      otp,
      negotiateNo,
    };

    const resultSuccess = (resp) => {
      const { data = {} } = resp || {};
      onChangeView && onChangeView(data);
    };

    const resultFail = (err) => {
      console.log(err);
      Toast.info(err?.message || '系统异常，请稍后再试', '', 1500);
    };

    getNotarizeResult(_params).then(resultSuccess, resultFail);
  };

  const faceDetectFailCallback = (err) => {
    console.log('faceResultFail: ', err);
    setIsFaceFail(true);
  };

  const startFaceDetect = () => {
    const faceParams = {
      scene: FACE_SCENE_LIST.NEGOTIATE_REPAYMENT_H5,
    };

    const { extraData = {}, supplierConfig = {} } =
      faceDetectStrategyConfig.current || {};

    const {
      detectionSequence = [],
      retryCount = 0,
      suppilerOrder: supplierOrder = [],
      permission = {},
    } = supplierConfig;

    const faceConfig = {
      faceAuthLogSerialNo: '', // 服务端无埋点时，无流水号
      faceDetectStrategy: {
        commitUrl: '/userauth/authenticate/face',
        detectionSequence,
        retryCount,
        supplierOrder,
        permission,
        extraData,
      },
    };

    startDetect(
      faceConfig,
      faceParams,
      faceDetectSuccessCallback,
      faceDetectFailCallback,
      getFaceDetectResultH5,
    );
  };

  const handleModalClose = () => {
    setModalVisible(false);
  };

  const generateRepayCardContentData = (contentData) => {
    const {
      orderNo = '',
      negotiateAmountDesc = '',
      deductAmountDesc = '',
      firstRepayDate = '',
      negotiateStageSum = '',
      monthlyAmount = '',
      bankCard = {},
    } = contentData || {};
    const { bankName = '', cardNo = '' } = bankCard || {};
    const lastNum = cardNo && `（${cardNo?.slice(-4)}）`;
    const bankInfo = bankName && `${bankName}${lastNum || ''}`;

    const repayCardContentData = [
      {
        key: '订单号',
        value: orderNo,
      },
      {
        key: '延期金额',
        value: negotiateAmountDesc,
      },
      {
        key: '减免金额',
        value: deductAmountDesc,
      },
      {
        key: '协商还款期数',
        value: negotiateStageSum,
      },
      {
        key: '首期还款日',
        value: firstRepayDate,
      },
      {
        key: '每月应还',
        value: monthlyAmount,
        allowClick: true,
        clickFunc: () => {
          setModalVisible(true);
        },
      },
      {
        key: '还款储蓄卡',
        value: bankInfo,
      },
    ];

    return repayCardContentData;
  };

  const generateModalConfig = (modalData) => {
    const { negotiateStagePlanList = [] } = modalData || {};
    const config = {
      title: '协商还款计划',
      data: negotiateStagePlanList,
    };
    return config;
  };

  const generateFaceModalConfig = ({
    title,
    content,
    desc,
    prompt,
    btnText,
    btnClick,
    onClose,
  }) => {
    return {
      title: title || '人脸识别',
      content:
        content ||
        '为保障账户及资金安全，本次交易需要核实您的身份，采集您的人脸信息与您预留的人脸信息进行比对，请确保是本人操作',
      desc: desc || '人脸识别，保证账户安全',
      prompt: prompt || '刷脸时请根据提示完成',
      btnConfig: {
        btnText: btnText || '立即验证',
        btnClick: () => btnClick && btnClick(),
      },
      onClose: () => onClose && onClose(),
    };
  };

  const renderRepayCardContentItem = (itm, idx) => {
    const contentItmPrefixCls = `${prefixCls}-repayCardBox__repayCardContent__repayCardContentItemBox`;

    const { key = '', value = '', allowClick = false, clickFunc } = itm || {};

    const handleItmClick = (evt) => {
      allowClick && clickFunc && clickFunc(evt);
    };

    return value ? (
      <div key={idx} className={contentItmPrefixCls} onClick={handleItmClick}>
        <div className={`${contentItmPrefixCls}-itm`}>
          <div className={`${contentItmPrefixCls}-left`}>{key}</div>
          <div className={`${contentItmPrefixCls}-right`}>{value}</div>
          {allowClick ? (
            <div className={`${contentItmPrefixCls}-rightArrow`}>
              <img
                src={arrowRightGrayIcon}
                alt="rightArrow"
                className={`${contentItmPrefixCls}-rightArrow__img`}
              />
            </div>
          ) : null}
        </div>
      </div>
    ) : null;
  };

  const renderRepayCardArea = () => {
    return (
      <div className={`${prefixCls}-repayCardBox`}>
        <div className={`${prefixCls}-repayCardBox__repayCardTitle`}>
          以下为您与经办人沟通的协商还款细则，请确认
        </div>
        <div className={`${prefixCls}-repayCardBox__repayCardContent`}>
          {repayCardData.map(renderRepayCardContentItem)}
        </div>
      </div>
    );
  };

  const renderConfirmBtnArea = () => {
    const btnAreaPrefixCls = `${prefixCls}-btnBox`;

    const handleAgreeProtocolClick = () => {
      setIsCheckedProtocol((prev) => !prev);
    };

    const handleProtocalClick = (evt) => {
      evt?.stopPropagation();
      const pageTitle = '相关协议';
      const { negotiateNo } = composeParams();
      const url = `${
        window.origin
      }/businessweb/repayment-protocolList?pageTitle=${encodeURIComponent(
        pageTitle,
      )}&negotiateNo=${negotiateNo}`;
      ShuheAPI.openUrl(url);
    };

    const handleConfirmNegotiateRepayClick = () => {
      if (!isCheckedProtocol) {
        Toast.info('请先阅读并勾选协议');
      } else {
        setFaceModalVisible(true);
      }
    };

    return (
      <div className={btnAreaPrefixCls}>
        <div
          className={`${btnAreaPrefixCls}-protocolInfo`}
          onClick={handleAgreeProtocolClick}
        >
          <img
            className={`${btnAreaPrefixCls}-protocolInfo__img`}
            src={isCheckedProtocol ? checkedV2 : uncheckedV2}
            alt=""
          />
          <div className={`${btnAreaPrefixCls}-protocolInfo__text`}>
            我已阅读并同意
            <span onClick={handleProtocalClick}>协商还款协议</span>
          </div>
        </div>
        <div
          className={`${btnAreaPrefixCls}-confirmNegotiateRepayBtn ${
            isCheckedProtocol ? `${btnAreaPrefixCls}-ableSubmit` : ''
          }`}
          onClick={handleConfirmNegotiateRepayClick}
        >
          确认协商还款
        </div>
      </div>
    );
  };

  const renderNegotiateRepayDescArea = () => {
    return (
      <div className={`${prefixCls}-repayDesc`}>
        <p>温馨提示：</p>
        <p>
          1、债务分期是对原借款订单项下的剩余未还的借款本金及利息、违约金（如有）进行分期还款；
        </p>
        <p>
          2、债务分期并不代表原借款订单项下借款合同及担保合同失效或终止，如果未按照新的分期计划按期偿还，分期计划将被取消，您仍需按照原还款计划还款；
        </p>
        <p>
          3、申请分期不会改变您原有的征信逾期状态，结清欠款后才能更新征信状态；
        </p>
        <p>4、分期不退还已计收的分期利息及担保费或保险费（如有）；</p>
        <p>5、分期手续费：无；</p>
        <p>
          6、分期金额由您与平台协商，如您对分期金额及其他分期详情有异议的，当前分期将取消，请重新与平台进行协商（协商次数仅限3次）；
        </p>
      </div>
    );
  };

  const renderRepayPlanModalContentItm = (item, index, origin) => {
    const repayPlanItmPrefixCls = `${prefixCls}-planItm`;
    return (
      <div key={index} className={`${repayPlanItmPrefixCls}-item`}>
        <div className={`${repayPlanItmPrefixCls}-left`}>
          <div className={`${repayPlanItmPrefixCls}-stage`}>
            <div className={`${repayPlanItmPrefixCls}-stage-name`}>
              {item.stageNo}
            </div>
            <div className={`${repayPlanItmPrefixCls}-stage-date`}>
              {item.repaymentDate}
            </div>
          </div>
          <div className={`${repayPlanItmPrefixCls}-separator`}>
            <div className={`${repayPlanItmPrefixCls}-circle`} />
            {index !== origin.length - 1 && (
              <div className={`${repayPlanItmPrefixCls}-line`} />
            )}
          </div>
        </div>
        <div className={`${repayPlanItmPrefixCls}-right`}>
          <div className={`${repayPlanItmPrefixCls}-amount`}>
            {item.leftAmount}
          </div>
        </div>
      </div>
    );
  };

  useEffect(() => {
    getFaceDetectStrategy();
  }, []);

  useEffect(() => {
    setRepayCardData(generateRepayCardContentData(dataSource));
    setModalConfig(generateModalConfig(dataSource));

    const { faceIdentifyPopInfo = {} } = dataSource || {};

    // 人脸弹窗配置
    faceModalConfig.current = generateFaceModalConfig({
      ...faceIdentifyPopInfo,
      onClose: () => setFaceModalVisible(false),
      btnClick: () => {
        startFaceDetect();
      },
    });

    // 添加人脸失败视图配置
    faceViewConfig.current = {
      src: authErrorBg,
      title: '人脸验证失败，请重新验证',
      btnConfig: {
        btnText: '重新验证',
        btnClick: () => {
          startFaceDetect();
        },
      },
    };
  }, [dataSource]);

  return isFaceFail ? (
    <FaceFailView picProps={faceViewConfig.current} />
  ) : (
    <div className={prefixCls}>
      {renderRepayCardArea()}
      {renderConfirmBtnArea()}
      {renderNegotiateRepayDescArea()}
      <BottomPopupV2
        visible={modalVisible}
        title={modalConfig?.title}
        onClick={handleModalClose}
      >
        <div className={`${prefixCls}-planList`}>
          {modalConfig?.data?.map(renderRepayPlanModalContentItm)}
          <div className={`${prefixCls}-safeArea`} />
        </div>
      </BottomPopupV2>
      <FaceModal visible={faceModalVisible} {...faceModalConfig.current} />
    </div>
  );
};

export default ConfirmView;
