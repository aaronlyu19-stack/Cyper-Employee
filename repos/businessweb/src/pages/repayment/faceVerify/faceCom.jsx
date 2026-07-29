import './style.less';

import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useRef, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import confplus from '@/services/confplus';

import { ModalSettle } from '../components';
import { BottomButton, FacePicture } from './components';
import { FACE_SCENE_LIST } from './constant';
import { startDetect } from './face-recognition';
import {
  EVENT_TYPE,
  FACE_PAGE_NAME_CONFIG,
  FACE_POINT_EVENT_CONFIG,
  replacePlaceholder,
} from './faceBuriedPoint';
import { isLockFace, useLockFaceModal } from './hooks/useLockFaceModal';
import {
  fetchFaceDetectInfo,
  fetchFaceModalContent,
  fetchFaceResult,
  getFaceCompareFailTimes,
} from './services';
import { onTrack, postMessage, showToast } from './utils';

const prefixCls = 'repayment-face';

function App(props) {
  const { p_u: uid } = ShuheAPI.allParams();

  const { onSuccessExtra, onErrorExtra, targetSceneCode } = props;
  const CURRENT_SCENE = targetSceneCode || FACE_SCENE_LIST.REPAYMENT;
  console.log('debug-callback', [onSuccessExtra, onErrorExtra], CURRENT_SCENE);

  const FACE_PAGE_EVENT_MAP = FACE_POINT_EVENT_CONFIG[CURRENT_SCENE];
  const FACE_PAGE_NAME = FACE_PAGE_NAME_CONFIG[CURRENT_SCENE];

  const [faceModalVisible, setFaceModalVisible] = useState(false);

  const [retryModalVisible, setRetryModalVisible] = useState(false);
  const [retryModalConfig, setRetryModalConfig] = useState({
    content: '您的身份核验未通过，请确认是本人操作。有问题请咨询客服',
    buttons: [
      {
        type: 'default',
        name: '取消',
        onClick: () => {
          setRetryModalVisible(false);
        },
      },
      {
        type: 'primary',
        name: '确认',
        onClick: () => {
          setRetryModalVisible(false);
        },
      },
    ],
  });

  const [pageInfo, setPageInfo] = useState({});
  const serverFaceDetectStrategy = useRef({});

  const {
    lockFaceModalVisible,
    setLockFaceModalVisible,
    lockFaceModalConfig,
    setLockFaceModalConfig,
  } = useLockFaceModal();

  const isInMiniApp = device.weWebview || device.taroIframe;
  console.log('isInMiniApp: ', isInMiniApp);

  // 人脸识别配置，决定1、是否使用原生sdk 2、哪些场景使用原生sdk
  const [faceSdkConfig, setFaceSdkConfig] = useState({});

  // 设置标识告诉上一个页面，人脸页面返回了
  const setBackFromFacePageFlag = () => {
    // 从人脸返回打标记进行页面通信
    localStorage.setItem('back_from_repayment_face', true);
  };

  // 初始化人脸识别策略
  const initFaceDetectStrategy = () => {
    const getStrategyParams = {
      uid,
      scene: CURRENT_SCENE, // 还款人脸场景值REPAYMENT, 借款协议查看PROTOCOL_LOOK
      extraData: {},
    };
    // 微信公众号 || app内dmlife环境下告诉服务端为dmlife环境仅返回face++人脸供应商
    if (device.dmlife || (!device.weWebview && device.wechat)) {
      if (CURRENT_SCENE === FACE_SCENE_LIST.REPAYMENT) {
        // 当场景值为还款时，重新设置sceneCode
        getStrategyParams.scene = FACE_SCENE_LIST.REPAYMENT_H5; // dmlife 还款人脸场景值
      }
    }
    fetchFaceDetectInfo(getStrategyParams)
      .then((res = {}) => {
        const { data = {} } = res;
        console.log('请求人脸配置策略成功', data);
        serverFaceDetectStrategy.current = data;
      })
      .catch((err) => {
        console.log('请求人脸配置策略失败', err);

        if (isLockFace(err)) {
          setLockFaceModalVisible(true);
          setLockFaceModalConfig({
            content: err?.message,
            buttons: [
              {
                type: 'primary',
                name: '我知道了',
                onClick: () => {
                  setLockFaceModalVisible(false);
                  ShuheAPI.popWindow();
                },
              },
            ],
          });
        }
      });
  };

  // 初始化页面信息
  const initPageInfo = () => {
    const initPageParams = {
      uid,
      extraData: {},
      scene: CURRENT_SCENE,
    };
    fetchFaceModalContent(initPageParams)
      .then((res = {}) => {
        console.log('initPageInfo success: ', res);
        const { data = {} } = res;
        const { face = {} } = data;
        setPageInfo(face);
        composeModalConfig(face.detainTip);
      })
      .catch((err) => {
        console.log('initPageInfo err: ', err);
      });
  };

  // 调用导航栏
  const updateNav = () => {
    onTrack(FACE_PAGE_EVENT_MAP.PAGE_EXPLOSURE[1], {
      eventKey: FACE_PAGE_EVENT_MAP.PAGE_EXPLOSURE[0],
      eventType: EVENT_TYPE.EXPLOSURE,
      pageName: FACE_PAGE_NAME,
    });
    if (device.isInApp) {
      adaptAPI.updateNavigationBar({
        backHandler: () => {
          setBackFromFacePageFlag();
          ShuheAPI.popWindow();
        },
        navTitle: '人脸识别',
        rightBarItem: {
          label: '在线客服',
          callback: () => {
            onTrack(FACE_PAGE_EVENT_MAP.CUSTORMER_CLICK[1], {
              eventKey: FACE_PAGE_EVENT_MAP.CUSTORMER_CLICK[0],
              eventType: EVENT_TYPE.CLICK,
              pageName: FACE_PAGE_NAME,
            });
            ShuheAPI.openUrl(
              'huanbei://onlineConsult?enterPageId=repayment_index&enterId=1',
            );
          },
        },
      });
    } else {
      document.title = '人脸识别';
    }
  };

  // 重试3次以上的弹窗
  const composeModalConfig = (modalConfig) => {
    const { message, negativeInfo, positiveInfo } = modalConfig || {};
    const config = {
      content:
        message || '您的身份核验未通过，请确认是本人操作。有问题请咨询客服',
      buttons: [
        {
          type: 'default',
          name: negativeInfo?.text || '取消',
          onClick: () => {
            onTrack(
              replacePlaceholder(
                FACE_PAGE_EVENT_MAP.MODAL_BUTTON_CLICK[1],
                negativeInfo?.text || '-',
              ),
              {
                eventKey: FACE_PAGE_EVENT_MAP.MODAL_BUTTON_CLICK[0],
                eventType: EVENT_TYPE.CLICK,
                pageName: FACE_PAGE_NAME,
              },
            );
            setRetryModalVisible(false);
          },
        },
        {
          type: 'primary',
          name: positiveInfo?.text || '重新识别',
          onClick: () => {
            onTrack(
              replacePlaceholder(
                FACE_PAGE_EVENT_MAP.MODAL_BUTTON_CLICK[1],
                negativeInfo?.text || '-',
              ),
              {
                eventKey: FACE_PAGE_EVENT_MAP.MODAL_BUTTON_CLICK[0],
                eventType: EVENT_TYPE.CLICK,
                pageName: FACE_PAGE_NAME,
              },
            );
            setRetryModalVisible(false);
            if (positiveInfo?.url) {
              ShuheAPI.openUrl(positiveInfo?.url);
            } else {
              onFaceDetect();
            }
          },
        },
      ],
    };
    setRetryModalConfig(config);
  };

  // 检查人脸失败次数弹出相应弹窗
  const checkRetryTimes = (errValue) => {
    const retryTimeLimit = pageInfo.failTimesThreshold || 3;
    const { faceCompareFailTimes = 0 } = errValue || {};
    console.log('faceCompareFailTimes: ', faceCompareFailTimes);
    if (faceCompareFailTimes > retryTimeLimit) {
      // 人脸失败次数达到指定的值，更换弹窗显示内容，重置重试次数
      onTrack(
        replacePlaceholder(
          FACE_PAGE_EVENT_MAP.MODAL_EXPLOSURE[1],
          pageInfo?.detainTip?.message || '-',
        ),
        {
          eventKey: FACE_PAGE_EVENT_MAP.MODAL_EXPLOSURE[0],
          eventType: EVENT_TYPE.EXPLOSURE,
          pageName: FACE_PAGE_NAME,
        },
      );
      setRetryModalVisible(true);
    } else {
      onTrack(
        replacePlaceholder(
          FACE_PAGE_EVENT_MAP.MODAL_EXPLOSURE[1],
          '人脸识别失败，请重新识别',
        ),
        {
          eventKey: FACE_PAGE_EVENT_MAP.MODAL_EXPLOSURE[0],
          eventType: EVENT_TYPE.EXPLOSURE,
          pageName: FACE_PAGE_NAME,
        },
      );
      setFaceModalVisible(true);
    }
  };

  // 开始人脸识别
  const onFaceDetect = () => {
    const submitFaceVerifyParams = {
      scene: CURRENT_SCENE,
    };

    const { extraData = {}, supplierConfig = {} } =
      serverFaceDetectStrategy.current || {};

    const {
      detectionSequence = [],
      retryCount = 0,
      suppilerOrder: supplierOrder = [],
      permission = {},
    } = supplierConfig;

    const faceData = {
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

    const getFaceResultInH5 = (faceResultParams) => {
      console.log('getFaceResultInH5: ', faceResultParams);
      return fetchFaceResult(faceResultParams);
    };

    const { localFirstScene = [], enableProto = false } = faceSdkConfig || {};

    startDetect(
      faceData,
      submitFaceVerifyParams,
      onFaceSuccess,
      onFaceError,
      getFaceResultInH5,
      // 第六个参数wantLocal, 表示是否要求优先使用原生sdk, 默认不优先使用（按照环境使用对应的人脸方法）
      localFirstScene?.includes(CURRENT_SCENE) && enableProto, // 场景code在localFirstScene中，并且总开关enableProto开启时，使用原生sdk
    );
  };

  // 人脸成功回调
  const onFaceSuccess = () => {
    const {
      supplierConfig: { successMsg },
    } = serverFaceDetectStrategy.current || {};

    // 小程序环境中人脸回调正常，清除人脸返回标识
    if (isInMiniApp) {
      console.log('back_from_repayment_face remove');
      localStorage.removeItem('back_from_repayment_face');
    }

    if (device.wechat || device.taroIframe) {
      showToast(successMsg);
    } else {
      showToast(successMsg, { duration: 1000 });
    }
    new Promise((resolve, reject) => {
      setTimeout(() => {
        resolve();
      }, 1000);
    })
      .then((res) => {
        if (onSuccessExtra && onSuccessExtra instanceof Function) {
          onSuccessExtra();
        }
      })
      .catch((err) => {
        console.log('debug-人脸识别callback:', err);
      });
  };

  // 人脸失败回调
  const onFaceError = async (errValue, isFaceCompareFail) => {
    console.log('errValue: ', errValue, isFaceCompareFail);
    try {
      if (isFaceCompareFail) {
        const res = await getFaceCompareFailTimes();
        console.log('getFaceCompareFailTimes res: ', res);
        checkRetryTimes(res?.data);
      } else {
        checkRetryTimes(errValue);
      }
    } catch (error) {
      checkRetryTimes(error);
    }
    if (onErrorExtra && onErrorExtra instanceof Function) {
      onErrorExtra();
    }
  };

  const getFaceRes = async () => {
    try {
      const params = localStorage.getItem('face_result_params');
      console.log('getFaceRes params: ', params);
      if (params) {
        const faceResultParams = JSON.parse(params) || {};
        console.log('faceParams : ', faceResultParams);
        const res = await fetchFaceResult(faceResultParams);
        console.log('fetchFaceResult res: ', res);
        onFaceSuccess(res?.data);
      }
    } catch (error) {
      console.log('getFaceRes error: ', error);
      onFaceError(error);
    }
    localStorage.removeItem('face_result_params');
  };

  /**
   * 获取人脸SDK配置,决定是否使用原生sdk
   *
   * 从配置文件中获取人脸SDK的配置信息，并调用setFaceSdkConfig函数设置配置。
   *
   * @returns 无返回值
   */
  const getFaceSdkConfig = async () => {
    try {
      const firstUseLocalConf = await confplus.get('repayment_result_usesdk');
      console.log('debug-srepayment_result_usesdk_1: ', firstUseLocalConf);
      const { data } = firstUseLocalConf || {};
      const { enableProto = false, localFirstScene = [] } = data || {};
      setFaceSdkConfig({
        enableProto,
        localFirstScene,
      });
    } catch (error) {
      //
    }
  };

  useEffect(() => {
    updateNav();
    initPageInfo();
    initFaceDetectStrategy();

    getFaceSdkConfig();

    postMessage({
      type: 'BACK_FROM_REPAYMENT_FACE',
      payload: true,
    });

    if (!device.weWebview && device.wechat) {
      getFaceRes();
    }

    if (isInMiniApp) {
      console.log('setFlag');
      setBackFromFacePageFlag();
    }

    if (device.ios) {
      // 禁止右滑返回到首页
      ShuheAPI.setGestureBack(false);
    }
  }, []);

  return (
    <div className={prefixCls}>
      {/* 中间图片显示 */}
      <FacePicture faceTips={pageInfo?.desc} scene={CURRENT_SCENE} />
      {/* 底部按钮组件 */}
      <BottomButton
        btnClick={onFaceDetect}
        protocolText={pageInfo?.notice}
        btnText="刷脸认证"
        trackInfo={{
          eventName: FACE_PAGE_EVENT_MAP.FACE_PROTOCOL_CLICK[1],
          eventKey: FACE_PAGE_EVENT_MAP.FACE_PROTOCOL_CLICK[0],
          pageName: FACE_PAGE_NAME,
        }}
      />

      {/* 重试多次以后的提示弹窗 */}
      <ModalSettle visible={retryModalVisible} {...retryModalConfig} />

      {/* 提示弹窗 */}
      <ModalSettle
        visible={faceModalVisible}
        content="人脸识别失败，请重新识别"
        buttons={[
          {
            type: 'default',
            name: '取消',
            onClick: () => {
              onTrack(
                replacePlaceholder(
                  FACE_PAGE_EVENT_MAP.MODAL_BUTTON_CLICK[1],
                  '取消',
                ),
                {
                  eventKey: FACE_PAGE_EVENT_MAP.MODAL_BUTTON_CLICK[0],
                  eventType: EVENT_TYPE.CLICK,
                  pageName: FACE_PAGE_NAME,
                },
              );
              setFaceModalVisible(false);
            },
          },
          {
            type: 'primary',
            name: '重新识别',
            onClick: () => {
              onTrack(
                replacePlaceholder(
                  FACE_PAGE_EVENT_MAP.MODAL_BUTTON_CLICK[1],
                  '重新识别',
                ),
                {
                  eventKey: FACE_PAGE_EVENT_MAP.MODAL_BUTTON_CLICK[0],
                  eventType: EVENT_TYPE.CLICK,
                  pageName: FACE_PAGE_NAME,
                },
              );
              setFaceModalVisible(false);
              onFaceDetect();
            },
          },
        ]}
      />

      {/* 人脸锁定弹窗 */}
      <ModalSettle visible={lockFaceModalVisible} {...lockFaceModalConfig} />
    </div>
  );
}

export default App;
