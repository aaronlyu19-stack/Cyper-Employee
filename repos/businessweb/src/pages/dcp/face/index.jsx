import './styles.less';

import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useState } from 'react';

import { Button, MessageBox, NavigationBar } from '@/components';
import { EVENT_TYPE } from '@/constant';
import faceBg from '@/pages/dcp/images/face_bg.png';
import { back, getUrlQueries, jump, showToast, useTrack } from '@/utils/index';

import { nextStep } from '../lib';
import { EVENT_KEY } from './constants';
import { startDetect } from './face-recognition';
import Api from './services';

const DcpFace = () => {
  const track = useTrack('还享花-开户-人脸识别_H5');

  const { p_u, sh_bizParams } =
    ShuheAPI.allParams() || getUrlQueries(location.href) || {};
  const { bank, openAcctChannel, openAccountId, payChannel, scene } =
    sh_bizParams || getUrlQueries(location.href) || {};

  const [fData, setFData] = useState({});
  const [faceConfig, setFaceConfig] = useState();
  const [faceSeconds, setSeconds] = useState();
  // const [supplierParams, setSupplierParams] = useState();
  const [onType, setOnType] = useState(false);
  const [permission, setPermission] = useState({});
  const [protocolConfig, setProtocolConfig] = useState({});

  const getData = () => {
    Api.getConfig().then(async (res) => {
      const _r = res.data;
      if (_r) {
        setFData(_r);
        if (_r.stepInfo) {
          setFaceConfig({ ...faceConfig, ..._r.stepInfo });
        }

        if (_r.countDownInfo && _r.countDownInfo.needCountdown) {
          onCoundDown(_r.countDownInfo.countdownSeconds);
        }

        if (_r.faceProtocolConfig) {
          setProtocolConfig(_r.faceProtocolConfig);
        }
      }
    });
  };

  let timerCount;

  const onCoundDown = (second) => {
    let _s = second;
    setSeconds(_s);
    timerCount = setInterval(() => {
      if (Number(_s) === 0) {
        clearInterval(timerCount);
      } else {
        _s--;
        setSeconds(_s);
      }
    }, 1000);
  };

  // 人脸识别
  const detectFace = (extraInfo) => {
    const params = {
      componentScene: 'enjoypay',
      extraInfo,
    };

    ShuheAPI.openModule({
      name: 'livenessDetectCommon',
      params,
      callback: (resp) => {
        const { code, data } = resp;
        if (Number(code) === 0) {
          if (extraInfo.faceVerifyStep === 'Verify') {
            uploadDetectInfo(data);
          }

          if (extraInfo.faceVerifyStep === 'Upload') {
            showToast(faceConfig.supplierConfig.successMsg);
            setTimeout(() => {
              nextStep(data.nextStep, data);
            }, 1000);
          }
        } else {
          setConfig(data);
          setShowModal(true);
        }
      },
    });
  };

  const onSuccess = (data) => {
    showToast(faceConfig.supplierConfig.successMsg);
    setTimeout(() => {
      nextStep(data.nextStep, data);
    }, 1000);
  };

  const onError = (data) => {
    setConfig(data);
    setShowModal(true);
  };

  // 调用人脸识别
  const onFace = async () => {
    track({
      behaviorName: `刷脸认证_点击`,
      eventKey: EVENT_KEY.PAGE_BUTTON_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    startDetect({
      componentScene: 'enjoypay',
      ...faceConfig.supplierConfig,
      faceUploadUrl: '/creditpay/dataCreditPay/face/info/supplement',
      faceAuthLogSerialNo: faceConfig.faceAuthLogSerialNo,
      permission,
      scene: scene || 'ACCOUNT_OPEN',
      extraData: '',
      onSuccess,
      onError,
    });
  };

  const onClickFace = () => {
    setOnType(true);
    onFace();
  };

  // 上传人脸
  const uploadDetectInfo = (o) => {
    const currentSdk = faceConfig.currentSupplier;
    const curSdkBaseParams = getSupplier(currentSdk);
    const params = {
      faceVerifyStep: 'Upload',
      currentSupplier: currentSdk,
      scene: scene || 'ACCOUNT_OPEN',
      faceVerifyResultFileKey: o.faceVerifyResultFileKey,
      faceAuthLogSerialNo: faceConfig.faceAuthLogSerialNo,
      faceUploadRequestParams: {
        url: '/creditpay/dataCreditPay/face/info/supplement',
        method: 'POST',
        options: {
          showLoading: true,
        },
        params: {
          // 上传需要的参数
          uid: p_u,
          supplier: currentSdk,
          scene: scene || 'ACCOUNT_OPEN',
          bank,
          openAccountId,
          payChannel,
          openAcctChannel,
          faceImageData: curSdkBaseParams,
        },
      },
    };
    detectFace(params);
  };

  /**
   * @description 人脸识别相关常量
   */
  const FACE_RECOGNITION = {
    PROCESS: 'FACE_RECOGNIZE',
    SUPPLIER: {
      ST: {
        key: 'ST',
        value: '商汤',
      },
      TC: {
        key: 'TC',
        value: '腾讯云',
      },
      YT: {
        key: 'YT',
        value: '依图',
      },
      MEGVII: {
        key: 'MEGVII',
        value: 'face++',
      },
    },
    TC_SDK_PARAMS_URL: '/commonbff/supplier/liveness/sdk/params/tc',
    MEGVII_SDK_PARAMS_URL: '/commonbff/supplier/liveness/sdk/params/megvii',
    FAIL_DIALOG: {
      FAIL_CONTENT: '人脸识别失败，别紧张，多试几次吧', // 识别失败提示
      CONFIRM_TEXT: '重新识别',
      CANCEL_TEXT: '放弃申请',
    },
    FAIL_CODE: {
      SERVER_ERROR: 0, // 成功
      PERMISSION_FAIL: 1, // 授权失败
      DETECT_FAIL: 2, // 人脸识别失败
      USER_CANCEL: 3, // 用户取消
      UPLOAD_FAIL: 4, // upload时根据key取不到识别图片
      UPLOAD_RESULT_FAILE: 5, // 上传失败
      INIT_SUPPLIER_FAILE: 6, // 初始化供应商失败
    },
    SUBMIT_CODE: {
      SIGN_OUT: 1041958, // 注销用户
    },
    FACE_LOG_STATUS: {
      INIT_FAIL: {
        result: 'INIT',
        desc: '轻资产提额人脸初始化失败',
      },
    },
    FACE_STEP: {
      // 人脸识别步骤
      VERIFY: 'Verify', // 识别
      UPLOAD: 'Upload', // 上传
    },
  };
  const getSupplier = (sdk) => {
    const { SUPPLIER } = FACE_RECOGNITION;
    const stepDataPlan = {
      [SUPPLIER.ST.key]: () => ({
        cameraMode: '$face_st_camera_mode',
        livenessData: '$face_st_liveness_data',
        queryImages: '$face_st_query_images',
      }),
      [SUPPLIER.TC.key]: () => ({
        liveRate: '$face_tc_live_rate',
        similarity: '$face_tc_similarity',
        userImageString: '$face_tc_user_image_string',
      }),
      [SUPPLIER.MEGVII.key]: () => ({
        livenessData: '$face_megvii_liveness_data',
        livenessFile: '$face_megvii_liveness_file',
      }),
    };
    return stepDataPlan[sdk] ? stepDataPlan[sdk]() : {};
  };

  const [showModal, setShowModal] = useState(false);
  const [modalConfig, setModalConfig] = useState({});

  const setConfig = (o = {}) => {
    const _c = {
      position: 'center',
      visible: showModal,
      content: o.message || '人脸识别失败，别紧张，多试几次吧',
      btnList: [
        {
          type: 'default',
          text: '取消',
          onClick: () => {
            setShowModal(false);
          },
        },
        {
          type: 'primary',
          text: '重新识别',
          onClick: () => {
            setShowModal(false);
            onFace();
          },
        },
      ],
    };
    setModalConfig(_c);
  };

  useEffect(() => {
    if (device.weWebview) {
      // 在微信小程序webview环境下设置导航栏title
      // 微信小程序会读取document.title作为导航栏标题
      document.title = '人脸识别';
    }
    track({
      behaviorName: `⻚⾯曝光`,
      eventKey: EVENT_KEY.PAGE_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
    getData();
    ShuheAPI.getClientConfig(
      { configKey: 'permission_dialog_config', dataType: 'Map' },
      (e) => {
        const guideToSettingMessage =
          e.data.cameraPermission.guideToSettingMessageComplianceCommon;
        setPermission(
          ...permission,
          ...{
            guideToSettingMessage,
            dialogStyle: 'blue',
          },
        );
      },
    );
  }, []);

  useEffect(() => {
    if (Number(faceSeconds) === 0 && !onType) {
      onFace();
    }
  }, [faceSeconds]);

  const onBackClick = () => {
    ShuheAPI.interceptPageClose(true);
    track({
      behaviorName: `退出_点击`,
      eventKey: EVENT_KEY.PAGE_EXIT_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    ShuheAPI.interceptPageClose(false);
    back();
  };

  const handleProtocolClick = (e) => {
    e.preventDefault();
    // 协议点击触发埋点
    if (e?.target?.tagName === 'A') {
      track({
        behaviorName: `协议阅读点击`,
        eventKey: EVENT_KEY.AGREEMENT_CLICK,
        eventType: EVENT_TYPE.CLICK,
      });
      jump(e?.target?.href);
    }
  };

  return (
    <>
      {!device.weWebview && (
        <NavigationBar
          showBackIcon
          title={'人脸识别'}
          onBackClick={onBackClick}
        />
      )}
      <div className="dcp-face f-14">
        <p className="f-12 top-msg col-666">
          {fData.legalAffairsTips || '请举起手机，正对屏幕，进行人脸识别。'}
        </p>
        <img src={faceBg} />
        <div className="face-bottom f-12">
          {fData.countDownInfo &&
            fData.countDownInfo.needCountdown &&
            faceSeconds > 0 &&
            !onType && (
              <p className="t-c mb-15">
                <i className="col-blue">{faceSeconds}</i>秒后自动开始识别
              </p>
            )}

          {/* <p className="f-12 mb-15">
            <label
              onClick={() => {
                setAgreementStatus(!agreementStatus);
              }}
            >
              <i className={`xy-tag ${agreementStatus ? 'on' : ''}`}></i>我已阅读并同意
            </label>
            <b className="underline">个人信息保护政策</b>和 <b className="underline">用户服务协议</b>
          </p> */}
          {protocolConfig?.show && (
            <div
              className="face-protocol"
              dangerouslySetInnerHTML={{ __html: protocolConfig?.content }}
              onClick={handleProtocolClick}
            />
          )}
          <Button size="large" type="gradient" onClick={onClickFace}>
            刷脸认证
          </Button>
        </div>
      </div>
      {showModal && <MessageBox {...{ ...modalConfig, visible: showModal }} />}
    </>
  );
};

export default DcpFace;
