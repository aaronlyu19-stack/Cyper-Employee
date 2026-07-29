import Button from '@/components/Button';
import { getUrlQueries, useTrack } from '@/utils/index';
import ShuheAPI from '@shuhejs/shuheapi';
import device from '@shuhejs/device';
import { useEffect, useMemo, useRef, useState } from 'react';

import CardForm, { IInputForm } from './components/CardForm';
import ConfirmContent from './components/ConfirmContent';
import { default as Dialog, ICommonModalProps } from './components/Dialog';
import Header from './components/Header';
import NavBar from './components/NavBar';
import Spacing from './components/Spacing';
import Title from './components/Title';

import { ID_RECOGNITION } from './constant/idInfo';
import PAGE_CONFIG from './constant/pageConfig';

import Api from './services';

import {
  formatCardInfoJson,
  formatConfirmContentList,
} from './lib/id-recognition';

import styles from './index.less';

import { EVENT_TYPE } from '@/constant';

import { nextStep, onDevelopTrack, onThrottle } from '../lib';
import { EVENT_KEY, onTrack } from './lib/track';

export interface childRefCurrent {
  onValidate: () => void;
  onFocus: () => void;
  preRecognition?: (number) => void;
}

interface Idatasource {
  promptDesc?: string;
  currentSupplier?: string;
  retryCount?: number;
  supplierMapping?: object;
  supplierTypeOrder?: Array<string>;
  idCardOverdueUniqueId?: string;
}

function Identification() {
  const track = useTrack('还享花-开户-身份验证页_H5');
  const { p_u, p_s, sh_bizParams } =
    ShuheAPI.allParams() || getUrlQueries(location.href) || {};
  const { bank, openAcctChannel, openAccountId, payChannel } =
    sh_bizParams || getUrlQueries(location.href) || {};
  const { permission, idCardFront, idCardBack } = PAGE_CONFIG;

  const [dataSource, setDataSource] = useState<Idatasource | null>(null);
  const [topMsg, setTopMsg] = useState(null);

  const [dialogData, setDialogData] = useState<ICommonModalProps>({
    visible: false,
  });

  const [submitVal, setSubmitVal] = useState<IInputForm>({});

  const cardFormEl = useRef<childRefCurrent>();
  const [footerFixed, setFooterFixed] = useState(true);

  const focusein = () => {
    console.log('focusein');
    setFooterFixed(false);
  };
  const focuseout = () => {
    console.log('focuseout');
    setFooterFixed(true);
  };

  // useKeyboardListener(focusein, focuseout);

  const loadData = () => {
    Api.fetchSupplierConfig()
      .then(({ data }) => {
        setDataSource(data);
      })
      .catch((err) => {
        onDevelopTrack({
          eventName: 'fetchSupplierConfig err',
          eventParams: {
            response: err,
          },
        });
      });
  };

  useEffect(() => {
    if (device.weWebview) {
      // 在微信小程序webview环境下设置导航栏title
      // 微信小程序会读取document.title作为导航栏标题
      document.title = '身份证验证';
    }
    track({
      behaviorName: `⻚⾯曝光`,
      eventKey: EVENT_KEY.PAGE_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
    loadData();

    const _conf: any = ShuheAPI.getClientConfig();
    if (_conf && _conf?.enjoyPayOpenAccountIDVerify) {
      setTopMsg(_conf?.enjoyPayOpenAccountIDVerify);
    }
    // setPullDown(false);
  }, []);

  const preSubmit = async () => {
    onTrack({
      eventKey: EVENT_KEY.SUBMIT_CLICK,
      eventName: '提交',
    });

    const { isShow } = PAGE_CONFIG.confirmDialog;
    if (!isShow) {
      //  预留配置项，决定是否显示 确认弹窗
      handleSubmit(submitVal);
      return;
    }

    const contentList = formatConfirmContentList(submitVal);
    showConfirmDialog(contentList);
  };

  const throttleSubmit = onThrottle(preSubmit);

  const handleSubmit = async (data) => {
    const cardInfoJson = formatCardInfoJson(data);
    const requestParams = {
      data: {
        ...data,
        cardInfoJson,
        bank: bank,
        openAcctChannel: openAcctChannel,
        openAccountId: openAccountId,
        payChannel: payChannel,
        uid: p_u,
        sessionId: p_s,
      },
    };

    if (device?.weWebview) {
      Api.postIdentification(requestParams)
        .then((res: any) => {
          const _r = res.data;
          if (res) {
            track({
              behaviorName: `提交_成功`,
              eventKey: EVENT_KEY.SUBMIT_RESULT,
              eventType: EVENT_TYPE.RESULT,
            });
            if (_r) {
              nextStep(_r.nextStep, _r);
            }
          } else {
            track({
              behaviorName: `提交_失败`,
              eventParams: { message: _r.message },
              eventKey: EVENT_KEY.SUBMIT_RESULT,
              eventType: EVENT_TYPE.RESULT,
            });
            if (res && res.message) {
              showErrDialog(res.message);
            }
          }
        })
        .catch((err: any) => {
          track({
            behaviorName: `提交_失败`,
            eventParams: { message: err.message },
            eventKey: EVENT_KEY.SUBMIT_RESULT,
            eventType: EVENT_TYPE.RESULT,
          });
          if (err && err.message) {
            showErrDialog(err.message);
          }
        });

      return;
    }

    ShuheAPI.callAliModule(
      'LocalSourceIdHttpRequest',
      {
        url: '/creditpay/dataCreditPay/account/saveIdInfo',
        params: requestParams,
        options: {
          showLoading: true,
        },
        method: 'POST',
      },
      (res: any) => {
        const _r = res.data;
        if (res && res.success) {
          track({
            behaviorName: `提交_成功`,
            eventKey: EVENT_KEY.SUBMIT_RESULT,
            eventType: EVENT_TYPE.RESULT,
          });
          // onTrack({ eventKey: EVENT_KEY.SUBMIT_RESULT, eventName: '提交_成功', eventTypeObj: EVENT_TYPE.RESULT });
          if (_r) {
            nextStep(_r.nextStep, _r);
          }
        } else {
          track({
            behaviorName: `提交_失败`,
            eventParams: { message: _r.message },
            eventKey: EVENT_KEY.SUBMIT_RESULT,
            eventType: EVENT_TYPE.RESULT,
          });
          // onTrack({ eventKey: EVENT_KEY.SUBMIT_RESULT, eventName: '提交_失败', eventParams: { message: _r.message }, eventTypeObj: EVENT_TYPE.RESULT });
          if (res && _r.message) {
            showErrDialog(_r.message);
          }
        }
      },
    );
  };

  const showErrDialog = (content) => {
    const onOkTxt = '重新识别';
    const onCancelTxt = '取消';
    setDialogData({
      visible: true,
      content,
      onOkTxt,
      onCancelTxt,
      onOk: () => {
        onTrack({
          eventKey: EVENT_KEY.INFO_ERR_MODAL_OK_CLICK,
          eventName: `${content}_${onOkTxt}`,
        });
        closeDialog();
        const { preRecognition } = cardFormEl?.current || {};
        preRecognition && preRecognition(ID_RECOGNITION.ID_SIDE.front);
      },
      onCancel: () => {
        onTrack({
          eventKey: EVENT_KEY.INFO_ERR_MODAL_CANCEL_CLICK,
          eventName: `${content}_${onCancelTxt}`,
        });
        closeDialog();
      },
    });
  };

  const showConfirmDialog = (list) => {
    onTrack({
      eventKey: EVENT_KEY.CONFIRM_MODAL_EXPOSURE,
      eventName: '信息确认弹窗',
      eventTypeObj: EVENT_TYPE.EXPLOSURE,
    });

    const { titleContent, secondaryButtonText, mainButtonText } =
      PAGE_CONFIG.confirmDialog;

    setDialogData({
      visible: true,
      title: titleContent,
      content: <ConfirmContent list={list} />,
      onCancelTxt: secondaryButtonText,
      onOkTxt: mainButtonText,
      onOk: onThrottle(function () {
        onTrack({
          eventKey: EVENT_KEY.CONFIRM_MODAL_OK_CLICK,
          eventName: `信息确认弹窗_${mainButtonText}`,
        });

        closeDialog();
        handleSubmit(submitVal);
      }),
      onCancel: () => {
        onTrack({
          eventKey: EVENT_KEY.CONFIRM_MODAL_CANCEL_CLICK,
          eventName: `信息确认弹窗_${secondaryButtonText}`,
        });

        closeDialog();
        cardFormEl.current?.onFocus();
      },
    });
  };

  const closeDialog = () => {
    setDialogData((prevSate) => ({
      ...prevSate,
      visible: false,
    }));
  };

  const onChange = (resp) => {
    setSubmitVal(resp);
  };

  const abtnDisabledVal = useMemo(() => {
    const {
      name,
      identificationNo,
      issueGroupOrigin,
      cardValidDate,
      issueGroup,
    } = submitVal;
    const arr = [
      name,
      identificationNo,
      issueGroupOrigin,
      cardValidDate,
      issueGroup,
    ];
    return arr.some((itm) => !itm);
  }, [submitVal]);

  const aFooterCls = useMemo(() => {
    return footerFixed ? styles.footerFixed : styles.footer;
  }, [footerFixed]);

  return (
    <>
      {!device.weWebview && <NavBar />}
      <div className={styles.main}>
        <Header
          content={
            topMsg ||
            '为了确保账户为本人申请，需上传身份证照片。资料将被加密传输给银行，不会外泄。拍摄时请确保身份证边框完整、字迹清晰'
          }
        />
        <Spacing />
        <CardForm
          ref={cardFormEl}
          ocrParams={dataSource}
          permission={permission}
          idCardFront={idCardFront}
          idCardBack={idCardBack}
          onChange={onChange}
        />
        <Spacing />
        <Title title="示例" description="拍摄遇到问题" />
        <div className={styles.example} />
      </div>
      <div className={styles.footerFixed}>
        <Button
          size="large"
          type="gradient"
          onClick={throttleSubmit}
          disabled={abtnDisabledVal}
        >
          下一步
        </Button>
      </div>
      <Dialog {...dialogData} />
    </>
  );
}

export default Identification;
