import './index.less';

import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { splitVcode } from '@shuhejs/utils';
import { useEffect, useRef, useState } from 'react';

import { ModalWrapper } from '@/components';

import { copyCardNo, sendVcode } from '../../../../services';
import { cleanIcon, modalCloseIcon } from '../imgs';

const VcodeModal = (props) => {
  const prefixCls = 'vcodeModal';
  const {
    title = '',
    desc = '',
    maxLength = 16,
    minLength = 0,
    countDownTime = 60,
    sendVcodeScene = '',
    onClose,
    dataSource,
    handleGetCardNo,
    isStartCountDown,
  } = props || {};

  const [inputVal, setInputVal] = useState('');
  const [isShowIcon, setIsShowIcon] = useState(false);

  const [isCountDown, setIsCountDown] = useState(false);
  const [countDown, setCountDwn] = useState(countDownTime);
  const inputRef = useRef(null);
  const vcodeRes = useRef({});
  const timerRef = useRef(null);

  const startCountDown = (countDownInitVal) => {
    const timer = setInterval(() => {
      setCountDwn((prev) => {
        if (prev < 2) {
          clearInterval(timer);
          setIsCountDown(false);
          return countDownInitVal;
        } else {
          return prev - 1;
        }
      });
    }, 1000);

    timerRef.current = timer;
  };

  const renderModalHeader = () => {
    const modalHeaderPrefixCls = `${prefixCls}-header`;

    const handleCloseClick = () => {
      onClose && onClose();
    };

    return (
      <div className={modalHeaderPrefixCls}>
        {title && (
          <div className={`${modalHeaderPrefixCls}-title`}>{title}</div>
        )}
        <img
          className={`${modalHeaderPrefixCls}-close`}
          src={modalCloseIcon}
          onClick={handleCloseClick}
        />
      </div>
    );
  };

  const renderModalContent = () => {
    const modalContentPrefixCls = `${prefixCls}-content`;

    const handleChange = (evt) => {
      setInputVal(splitVcode(evt?.target?.value));
    };

    const handleClear = () => {
      setInputVal('');
    };

    const handleClickResendVcode = () => {
      if (!isCountDown) {
        setIsCountDown(true);
        startCountDown(countDownTime);

        const sendVcodeSuccess = (resp) => {
          const { data = {} } = resp || {};
          const { tips = '', mobile = '', seqNo = '' } = data || {};
          vcodeRes.current = {
            mobile,
            seqNo,
          };
          Toast.info(tips, '', 1000);
        };

        const sendVcodeFail = (err) => {
          Toast.info(err?.message || '系统繁忙，请重试', '', 1000);
        };

        Loading.show();
        sendVcode({
          scene: sendVcodeScene,
        })
          .then(sendVcodeSuccess, sendVcodeFail)
          .finally(Loading.hide);
      }
    };

    const handleSubmitVcode = () => {
      const copyCardNoSuccess = (resp) => {
        const { data = {} } = resp || {};
        const { cardNo } = data || {};
        handleGetCardNo && handleGetCardNo(cardNo);
      };

      const copyCardNoFail = (err) => {
        Toast.info(err?.message || '系统繁忙，请重试', '', 1000);
      };

      const sendVcodeParams = {
        ...dataSource,
        ...vcodeRes.current,
      };
      if (inputVal) {
        Loading.show();
        copyCardNo({
          vcode: String(inputVal),
          ...sendVcodeParams,
        })
          .then(copyCardNoSuccess, copyCardNoFail)
          .finally(Loading.hide);
      } else {
        Toast.info('请输入验证码', '', 1000);
      }
    };

    return (
      <div className={modalContentPrefixCls}>
        <div className={`${modalContentPrefixCls}-sendVcode`}>
          <div className={`${modalContentPrefixCls}-sendVcode__desc`}>
            {desc}
          </div>
          <div
            className={`${modalContentPrefixCls}-sendVcode__btn`}
            style={isCountDown ? { color: '#858585' } : {}}
            onClick={handleClickResendVcode}
          >{`${isCountDown ? `${countDown}s` : '重新发送'}`}</div>
        </div>
        <div className={`${modalContentPrefixCls}-inputBox`}>
          <input
            className={`${modalContentPrefixCls}-inputBox__inputArea`}
            ref={inputRef}
            value={inputVal}
            onChange={handleChange}
            maxLength={maxLength}
            minLength={minLength}
            type="tel"
          />
          {isShowIcon && (
            <img
              className={`${modalContentPrefixCls}-inputBox__cleanIcon`}
              src={cleanIcon}
              onClick={handleClear}
            />
          )}
          <div
            className={`${modalContentPrefixCls}-inputBox__btn`}
            onClick={handleSubmitVcode}
          >
            确认
          </div>
        </div>
      </div>
    );
  };

  useEffect(() => {
    if (!inputVal) {
      setIsShowIcon(false);
    } else {
      setIsShowIcon(true);
    }
  }, [inputVal]);

  useEffect(() => {
    if (isStartCountDown) {
      setIsCountDown(true);
      startCountDown(countDownTime);
    }
  }, [isStartCountDown]);

  useEffect(() => {
    if (inputRef.current) {
      // 自动聚焦键盘
      // ios自动聚焦无效
      inputRef.current?.focus?.();
    }

    return () => clearInterval(timerRef.current);
  }, []);

  return (
    <div className={prefixCls}>
      {renderModalHeader()}
      {renderModalContent()}
    </div>
  );
};

export default ModalWrapper(VcodeModal);
