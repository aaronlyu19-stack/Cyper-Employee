import { Input, ModeModal } from '@/components';
import { EVENT_TYPE } from '@/constant';
import { showToast } from '@/utils/index';
import wechat from '@/utils/wechat';
import ShuheAPI from '@shuhejs/shuheapi';
import device from '@shuhejs/device';
import {
  forwardRef,
  useCallback,
  useEffect,
  useImperativeHandle,
  useMemo,
  useRef,
  useState,
} from 'react';

import { default as Dialog, ICommonModalProps } from '../Dialog/index';
import Card from './Card';

import backDefaultImg from './imgs/back.png';
import frontDefaultImg from './imgs/front.png';

import {
  EVENT_KEY,
  focusTrack,
  getModeTxtByKey,
  modeClickTrack,
  onTrack,
  scanResultTrack,
} from '@/pages/dcp/identification/lib';
import { onThrottle } from '../../../lib';
import {
  getPermissionByMode,
  getSupplier,
  increaseCountByMode,
  onIdDetectValidate,
} from '../../lib/card-form';
import {
  removeReduantProperty,
  setRetryTimeByModes,
  setSupplierWithMode,
  startIDRecognition,
} from '../../lib/id-recognition';

import { ID_RECOGNITION, IMAGE_DATA_PREFIX } from '../../constant';

import { request } from '@/utils/request';
import { childRefCurrent } from '../../identification-page';
import { CardStatus, ICardData } from './Card';

import styles from './index.less';

export interface IModeItem {
  mode: string;
  text: string;
}

export const FORM_FIELDS = {
  name: {
    label: '姓名',
    field: 'name',
  },
  issueGroup: {
    label: '发证机关',
    field: 'issueGroup',
  },
  identificationNo: {
    label: '身份证号码',
    field: 'identificationNo',
  },
  cardValidDate: {
    label: '有效期',
    field: 'cardValidDate',
  },
};

export interface ICardFormProps {
  // modeOptions: Array<IModeItem>;
  ocrParams: any;
  permission: any;
  data?: any;
  idCardBack?: any;
  idCardFront?: any;
  onChange: (any) => void;
}

export interface IInputForm {
  name?: string;
  identificationNo?: string;
  issueGroup?: string;
  cardValidDate?: string;
  idBackPhotoCutting?: string;
  idFrontPhotoCutting?: string;
  address?: string;
  nation?: string;
  sex?: string;
  frontImageType?: string | number;
  backImageType?: string | number;
  nameOrigin?: string;
  issueGroupOrigin?: string;
  idBackPhoto?: string;
  idFrontPhoto?: string;
  birthday?: string;
}
interface ICardFormInnerData {
  retryTimesWithMode?: any;
  mode?: string;
  currentSupplier?: string;
  currentSide: number;
  keepSupplierMode?: boolean;
}

const CardForm = forwardRef((props: ICardFormProps, ref) => {
  const { ocrParams, permission, idCardBack, idCardFront, onChange } = props;

  const {
    supplierTypeOrder = [],
    retryCount = 0,
    supplierMapping = {},
    types = [],
  } = ocrParams?.supplierConfig || {};
  const modeOptions = types;

  const nameRef = useRef<childRefCurrent>();
  const issueGroupRef = useRef<childRefCurrent>();
  const compGlobalData = useRef<ICardFormInnerData>({
    currentSide: ID_RECOGNITION.ID_SIDE.back,
  });

  useImperativeHandle(ref, () => ({
    onValidate: onValidate,
    onFocus: onFocusName,
    preRecognition: preRecognition,
  }));

  const [optionModalShow, setOptionModalShow] = useState(false);
  const [frontCard, setFrontCard] = useState<ICardData>({
    img: frontDefaultImg,
    status: CardStatus.INIT,
  });
  const [backCard, setBackCard] = useState<ICardData>({
    img: backDefaultImg,
    status: CardStatus.INIT,
  });

  const [iptFormData, setIptFormData] = useState<IInputForm>({});
  const [dialogData, setDialogData] = useState<ICommonModalProps>({
    visible: false,
  });

  useEffect(() => {
    const currentSupplier = compGlobalData.current.currentSupplier;
    const essential = removeReduantProperty(iptFormData, [
      'idBackThumbnail',
      'idFrontThumbnail',
    ]);
    onChange({
      supplier: currentSupplier,
      ...essential,
    });
  }, [iptFormData]);

  const aConfig = useMemo(() => {
    const supperWithMode = setSupplierWithMode(modeOptions, supplierTypeOrder);
    const retryTimesWithMode = setRetryTimeByModes(modeOptions, 'mode');
    compGlobalData.current.retryTimesWithMode = retryTimesWithMode;
    return {
      supperWithMode,
    };
  }, [supplierTypeOrder, modeOptions]);

  const aNewPermission = useMemo(() => {
    return compGlobalData.current.mode
      ? getPermissionByMode(compGlobalData.current.mode, permission)
      : {};
  }, [compGlobalData.current.mode]);

  const aRenderIptFormFlag = useMemo(() => {
    if (iptFormData.identificationNo || iptFormData.cardValidDate) {
      return true;
    }
    return false;
  }, [iptFormData.identificationNo, iptFormData.cardValidDate]);

  const aFormatModeOptions = useMemo(
    () => modeOptions.map((itm) => ({ label: itm.text, value: itm.mode })),
    [modeOptions],
  );

  const aToastContentBySide = useMemo(
    () => ({
      [ID_RECOGNITION.ID_SIDE.front]: idCardFront.defaultContent,
      [ID_RECOGNITION.ID_SIDE.back]: idCardBack.defaultContent,
    }),
    [idCardFront.defaultContent, idCardBack.defaultContent],
  );

  const showScanErrDialog = (content) => {
    const _desc = compGlobalData.current.currentSide == 1 ? '正' : '反';
    onTrack({
      eventKey: EVENT_KEY.INFO_ERR_MODAL_EXPOSURE,
      eventName: `${_desc}⾯拍摄失败弹窗`,
      eventTypeObj: EVENT_TYPE.EXPLOSURE,
    });

    setDialogData({
      visible: true,
      onOkTxt: ID_RECOGNITION.SCAN_ERROR_CONFIRM_BUTTON_TEXT,
      onCancelTxt: ID_RECOGNITION.SCAN_ERROR_CANCEL_BUTTON_TEXT,
      content: content || ID_RECOGNITION.SCAN_ERROR_MESSAGE,
      onCancel: closeDialog,
      onOk: () => {
        onTrack({
          eventKey: EVENT_KEY.INFO_ERR_MODAL_OK_CLICK,
          eventName: `${_desc}⾯拍摄失败弹窗_${ID_RECOGNITION.SCAN_ERROR_CONFIRM_BUTTON_TEXT}`,
        });

        closeDialog();
        const currentSide = compGlobalData.current.currentSide;
        preRecognition(currentSide);
      },
    });
  };

  const showRequiredDialog = () => {
    setDialogData({
      visible: true,
      content: ID_RECOGNITION.ID_CARD_REQUIRED,
      onOk: closeDialog,
    });
  };

  const closeDialog = () => {
    const _desc = compGlobalData.current.currentSide == 1 ? '正' : '反';
    onTrack({
      eventKey: EVENT_KEY.INFO_ERR_MODAL_CANCEL_CLICK,
      eventName: `${_desc}⾯拍摄失败弹窗_${ID_RECOGNITION.SCAN_ERROR_CANCEL_BUTTON_TEXT}`,
    });

    setDialogData((prevSate) => ({
      ...prevSate,
      visible: false,
    }));
  };

  const preRecognition = (side: number) => {
    compGlobalData.current.currentSide = side;
    const { keepSupplierMode, currentSupplier } = compGlobalData.current;
    if (keepSupplierMode) {
      handleScanResult({ currentSupplier, idCardSide: side });
      return;
    }

    if (modeOptions.length === 0) {
      return;
    }

    if (modeOptions.length === 1) {
      compGlobalData.current.mode = modeOptions[0].mode;
      onScanBySideMode();
      return;
    }

    if (device.weWebview && modeOptions.length > 1) {
      const modes = modeOptions.map((itm: object) => itm.mode);
      onScanBySideMode(modes);
      return;
    }
    // 配置多种识别方式，触发弹窗选择
    setOptionModalShow(true);
    ShuheAPI.track({
      behaviorName: `识别方式列表框_曝光`,
      eventKey: EVENT_KEY.LIST_EXPOSURE,
      eventType: EVENT_TYPE.EXPOSURE,
    });
  };

  const throttlePreRecognition = onThrottle((side) => {
    preRecognition(side);
  });

  const selectMode = (modeItm) => {
    ShuheAPI.track({
      behaviorName: `识别方式列表框_${modeItm.value}_点击`,
      eventKey: EVENT_KEY.LIST_SELECT_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    compGlobalData.current.mode = modeItm.value;
    onScanBySideMode();
  };

  const onModeClose = () => {
    ShuheAPI.track({
      behaviorName: `识别方式列表框_取消_点击`,
      eventKey: EVENT_KEY.LIST_CANCEL_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    setOptionModalShow(false);
  };

  const onInput = (e, field) => {
    setIptFormData((prevState) => ({
      ...prevState,
      [field]: e.target.value,
    }));
  };

  const clickIpt = (side, val) => {
    if (!!val) {
      showToast(ID_RECOGNITION.NON_EDITABLE_TOAST_TEXT);
      return;
    }
    const strategy = {
      [ID_RECOGNITION.ID_SIDE.front]: () => {
        showToast(ID_RECOGNITION.ID_CARD_FRONT_REQUIRED);
      },
      [ID_RECOGNITION.ID_SIDE.back]: () => {
        showToast(ID_RECOGNITION.ID_CARD_BACK_REQUIRED);
      },
    };
    strategy[side] && strategy[side]();
  };

  /**
   * 供应商切换需要重置页面
   */
  const isNeedReset = (origin, next) => {
    if (!origin) {
      return false;
    }
    if (origin === next) {
      return false;
    }
    return true;
  };

  const getCardStatusBySide = (side: number): CardStatus => {
    const stragety = {
      [ID_RECOGNITION.ID_SIDE.front]: frontCard.status,
      [ID_RECOGNITION.ID_SIDE.back]: backCard.status,
    };
    return stragety[side];
  };

  const removeEmpty = (obj) => {
    return Object.keys(obj)
      .filter((k) => {
        const value = obj[k];
        if (typeof value === 'undefined') {
          return false;
        }
        if (typeof value === 'number') {
          return true; //  如果是数值类型，有值即可
        }
        return !!value;
      })
      .reduce((acc, k) => {
        acc[k] = obj[k];
        return acc;
      }, {});
  };

  const formatAPIRecognizeData = (data, base64Image, side) => {
    const initResult = {
      // 客户编辑输入的名称
      name: '',
      // 图片识别姓名
      nameOrigin: '',
      // 性别
      sex: '',
      // 身份证号
      identificationNo: '',
      // ST SDK获取的身份证原始数据包
      cardInfoJson: '',
      // 身份证正面
      idFrontPhoto: '',
      // 身份证反面
      idBackPhoto: '',
      // 身份证正面切图, ST SDK独有
      idFrontPhotoCutting: '',
      // 身份证反面切图, ST SDK独有
      idBackPhotoCutting: '',
      // 身份证正面路径，相册使用
      idFrontPhotoPath: '',
      // 身份证反面路径，相册使用
      idBackPhotoPath: '',
      // 卡片有效期
      cardValidDate: '',
      // 民族
      nation: '',
      // 生日
      birthdayYear: '',
      birthdayMonth: '',
      birthdayDay: '',
      // 身份证地址
      address: '',
      // 客户编辑输入的发证机关
      issueGroup: '',
      // 图片识别的发证机关
      issueGroupOrigin: '',
      // 编辑类型 默认: CAN_MODIFICATION, 特殊错误确认提交: CONFIRM
      editType: 'CAN_MODIFICATION',
      supplier: '',
      photoUploadModel: '',
    };
    const validDate = data?.validDate; // "2021.01.08-2041.01.08"
    // let formatValidDate = validDate && validDate.replace(/\./ig, '');  // "20210108-20410108";
    const birthdayObj = data.birthday ? JSON.parse(data.birthday) : {};

    const strategy = {
      [ID_RECOGNITION.ID_SIDE.front]: () => {
        const result = {
          ...initResult,
          ...data,
          nameOrigin: data?.name,
          identificationNo: data?.idNumber,
          sex: data?.gender,
          idFrontThumbnail: base64Image,
          birthdayYear: birthdayObj.year,
          birthdayMonth: birthdayObj.month,
          birthdayDay: birthdayObj.day,
          idFrontPhotoPath: data?.idCardPhotoPath,
          idFrontPhoto: base64Image,
          frontImageType: frontCard.status === CardStatus.INIT ? -1 : 0, // 身份证正面来源, 默认-1,
        };
        return removeEmpty(result);
      },
      [ID_RECOGNITION.ID_SIDE.back]: () => {
        const result = {
          ...initResult,
          ...data,
          issueGroupOrigin: data?.issueGroup,
          cardValidDate: validDate,
          idBackThumbnail: base64Image,
          idBackPhoto: base64Image,
          idBackPhotoPath: data?.idCardPhotoPath,
          backImageType: backCard.status === CardStatus.INIT ? -1 : 0,
        };
        return removeEmpty(result);
      },
    };
    if (strategy[side]) {
      return strategy[side]();
    }
    return data;
  };

  /**
   * @description 微信小程序最终上传身份证接口
   * */
  const finalUploadWeApp = (base64Image) => {
    const { p_u: uid = '' } = ShuheAPI.allParams();
    const { currentSide } = compGlobalData.current;

    const apiIdCardType = currentSide === 1 ? 'FRONT' : 'BACK';
    const uploadParams = {
      uid,
      apiIdCardType,
      base64Image,
      supplier: 'MEGVII',
    };
    request('/hbapplycollector/identification/api/upload', {
      method: 'POST',
      body: uploadParams,
      options: { showLoading: true },
    })
      .then((res: any) => {
        // {"address":"安徽省蒙城县王集乡白果村耿庄36号","birthday":"{\"month\":\"4\",\"year\":\"1984\",\"day\":\"28\"}","gender":"女","idNumber":"3412***27","name":"顾燕燕","nation":"汉"}
        // {"issueGroup":"邯郸市公安局邯山分局","validDate":"2021.01.08-2041.01.08"}
        const data = res?.data || {};
        console.log('上传识别后的res', res);
        // 适配客户端识别成功的数据
        const formatRes = formatAPIRecognizeData(
          data,
          base64Image,
          currentSide,
        );
        console.log('格式化后的识别数据', formatRes);
        onScanSuccess(currentSide, formatRes);
      })
      .catch((err: any) => {
        showToast(err?.message || ID_RECOGNITION.SCAN_ERROR_MESSAGE);
        console.log('上传识别后的err', err);
      });
  };

  /**
   * @description 在微信小程序内使用接口识别身份证
   */
  const uploadIdentificationInWeApp = (mode: any) => {
    const weChatScanMap = {
      SDK: 'camera',
      ALBUM: 'album',
    };
    const scanMode = [];
    console.log('mode:', mode);
    // 小程序API识别时，供应商写死为 MEGVII，且根据当前识别【相册、拍照】确定最终的 供应商+识别方式
    if (mode === 'ALBUM') {
      compGlobalData.current.currentSupplier = 'MEGVII_ALBUM'; // 表示 旷世+相册
    } else {
      compGlobalData.current.currentSupplier = 'MEGVII'; // 表示 旷世+拍照
    }

    if (mode instanceof Array) {
      mode.forEach((itm) => {
        scanMode.push(weChatScanMap[itm]);
      });
    } else {
      let _mode;
      if (mode) {
        _mode = weChatScanMap[mode] ? weChatScanMap[mode] : 'camera';
      } else {
        _mode = 'camera';
      }
      scanMode.push(_mode);
    }
    console.log('scanMode:', scanMode);
    wechat.ready((wx: any) => {
      wx.chooseImage({
        count: 1,
        sizeType: ['compressed'], // 压缩图片尝试能否识别出来，优化接口速度
        sourceType: scanMode,
        success: chooseImageComplete,
        fail: (e: any) => {
          const content =
            '在设置-应用-微信-权限中开启相机权限，以正常使用拍照功能';
          console.log('chooseImage fail', e);
        },
      });
    });
  };

  /**
   * @description 识别图片的base64，调服务端识别接口
   * */
  const chooseImageComplete = (e: any) => {
    const { localIds = [] } = e;
    const localId = localIds[0];
    wechat.ready((wx: any) => {
      wx.getLocalImgData({
        localId,
        success: (res: any) => {
          const { localData = '' } = res; // 拿到了base64数据，处理一下
          const base64Image =
            localData && localData.replace(/^data:image\/\w+;base64,/, '');
          // 上传图片给接口
          finalUploadWeApp(base64Image);
        },
      });
    });
  };

  const onScanBySideMode = (wechatMode) => {
    const {
      mode,
      currentSide,
      currentSupplier: originSupplier,
    } = compGlobalData.current;

    // TODO 图片上传支持微信小程序
    if (device && device.weWebview) {
      const miniProgramMode = wechatMode ? wechatMode : mode;
      uploadIdentificationInWeApp(miniProgramMode);
      return;
    }
    const curSideStatus = getCardStatusBySide(currentSide);
    const modeLabel = getModeTxtByKey(mode, modeOptions);
    modeClickTrack(currentSide, curSideStatus, modeLabel);

    const currentSupplier = getSupplier(
      mode,
      retryCount,
      supplierMapping,
      aConfig.supperWithMode,
      compGlobalData.current.retryTimesWithMode,
    );
    const needReset = isNeedReset(originSupplier, currentSupplier);

    if (needReset) {
      onReset();
    }

    compGlobalData.current.currentSupplier = currentSupplier;

    handleScanResult({ currentSupplier, idCardSide: currentSide });
  };

  const handleScanResult = ({ currentSupplier, idCardSide }) => {
    startIDRecognition({
      currentSupplier,
      idCardSide,
      permission: aNewPermission,
      onSuccess: (response) => {
        const getCardStatusBySide = {
          [ID_RECOGNITION.ID_SIDE.front]: frontCard.status,
          [ID_RECOGNITION.ID_SIDE.back]: backCard.status,
        };
        scanResultTrack(idCardSide, getCardStatusBySide[idCardSide], 1);

        const { data, code } = response;
        if (code === 3) {
          //  取消识别
          return;
        }
        compGlobalData.current.keepSupplierMode = true;
        onScanSuccess(idCardSide, data);
      },
      onError: ({ code, data }) => {
        console.log('onError', data);
        if (code === 1) {
          // 授权失败不做处理
          return;
        }
        scanResultTrack(idCardSide, backCard.status, 2);
        const { retryTimesWithMode, mode } = compGlobalData.current;
        compGlobalData.current.retryTimesWithMode = increaseCountByMode(
          retryTimesWithMode,
          mode,
        );
        compGlobalData.current.keepSupplierMode = false;
        showScanErrDialog(data.message);
      },
    });
  };

  const onScanSuccess = (side, resp) => {
    const scanSuccessStrategy = {
      [ID_RECOGNITION.ID_SIDE.front]: () => onFrontSuccess(resp),
      [ID_RECOGNITION.ID_SIDE.back]: () => onBackSuccess(resp),
    };
    scanSuccessStrategy[side] && scanSuccessStrategy[side]();
  };

  const onBackSuccess = (resp) => {
    const { issueGroupOrigin, idBackThumbnail } = resp;
    setBackCard({
      img: IMAGE_DATA_PREFIX + idBackThumbnail,
      status: CardStatus.RESCAN,
    });
    setIptFormData((prevState) => ({
      ...prevState,
      ...resp,
      issueGroup: issueGroupOrigin,
    }));
  };

  const onFrontSuccess = (resp) => {
    const { nameOrigin, idFrontThumbnail } = resp;
    resp.name = resp.nameOrigin;
    setFrontCard({
      img: IMAGE_DATA_PREFIX + idFrontThumbnail,
      status: CardStatus.RESCAN,
    });
    setIptFormData((prevState) => ({
      ...prevState,
      ...resp,
      name: nameOrigin,
    }));
  };

  /**
   * @description 置空身份证信息
   * @param side 身份证正/反面
   * @param cardTips { frontTips, backTips } 身份证正/反面提示文案
   */
  const onReset = () => {
    setBackCard({
      img: backDefaultImg,
      status: CardStatus.INIT,
    });
    setFrontCard({
      img: frontDefaultImg,
      status: CardStatus.INIT,
    });
    setIptFormData({});
  };

  const onFocusName = useCallback(() => {
    nameRef.current?.onFocus();
  }, [nameRef]);

  const onValidate = useCallback(async () => {
    const unDetectSide = await onIdDetectValidate(
      iptFormData,
      ID_RECOGNITION.ID_SIDE,
    );

    if (unDetectSide.length >= 2) {
      showRequiredDialog();
      return false;
    }

    if (unDetectSide.length === 1) {
      Toast.info(aToastContentBySide[unDetectSide[0]]);
      return false;
    }

    const nameValidateRes = await nameRef.current?.onValidate();
    if (!nameValidateRes) {
      return false;
    }

    const issueGroupValidateRes = await issueGroupRef.current?.onValidate();

    if (!issueGroupValidateRes) {
      return false;
    }

    return true;
  }, [nameRef, issueGroupRef, iptFormData]);

  return (
    <div className={styles.container}>
      {/* <div className={styles.header} /> */}
      <div className={styles.rowSpaceBetween}>
        <Card
          side={ID_RECOGNITION.ID_SIDE.front}
          data={frontCard}
          onScan={throttlePreRecognition}
        />
        <Card
          side={ID_RECOGNITION.ID_SIDE.back}
          data={backCard}
          onScan={throttlePreRecognition}
        />
      </div>
      {aRenderIptFormFlag && (
        <div className={styles.formContainer}>
          <Input
            lineBottom
            required
            ref={nameRef}
            value={iptFormData[FORM_FIELDS.name.field]}
            label={FORM_FIELDS.name.label}
            onFocus={() => focusTrack(FORM_FIELDS.name.field)}
            onInput={(e) => onInput(e, FORM_FIELDS.name.field)}
            placeholder={idCardFront.defaultContent}
            disabled={frontCard.status === CardStatus.INIT}
            onClick={() =>
              clickIpt(
                ID_RECOGNITION.ID_SIDE.front,
                iptFormData[FORM_FIELDS.name.field],
              )
            }
          />
          <Input
            lineBottom
            disabled
            value={iptFormData[FORM_FIELDS.identificationNo.field]}
            label={FORM_FIELDS.identificationNo.label}
            placeholder={idCardFront.defaultContent}
            onClick={() =>
              clickIpt(
                ID_RECOGNITION.ID_SIDE.front,
                iptFormData[FORM_FIELDS.identificationNo.field],
              )
            }
          />
          <Input
            lineBottom
            ref={issueGroupRef}
            required
            value={iptFormData[FORM_FIELDS.issueGroup.field]}
            label={FORM_FIELDS.issueGroup.label}
            onFocus={() => focusTrack(FORM_FIELDS.issueGroup.field)}
            onInput={(e) => onInput(e, FORM_FIELDS.issueGroup.field)}
            placeholder={idCardBack.defaultContent}
            disabled={backCard.status === CardStatus.INIT}
            onClick={() =>
              clickIpt(
                ID_RECOGNITION.ID_SIDE.back,
                iptFormData[FORM_FIELDS.issueGroup.field],
              )
            }
          />
          <Input
            disabled
            value={iptFormData[FORM_FIELDS.cardValidDate.field]}
            label={FORM_FIELDS.cardValidDate.label}
            placeholder={idCardBack.defaultContent}
            onClick={() =>
              clickIpt(
                ID_RECOGNITION.ID_SIDE.back,
                iptFormData[FORM_FIELDS.cardValidDate.field],
              )
            }
          />
        </div>
      )}
      <ModeModal
        visible={optionModalShow}
        selectListProps={{
          list: aFormatModeOptions,
          onSelect: selectMode,
        }}
        onClose={onModeClose}
      />
      <Dialog {...dialogData} />
    </div>
  );
});

export default CardForm;
