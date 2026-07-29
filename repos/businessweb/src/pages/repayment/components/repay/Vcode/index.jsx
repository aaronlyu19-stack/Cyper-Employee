import './style.less';

import ShuheAPI from '@shuhejs/shuheapi';
import { splitVcode } from '@shuhejs/utils';
import PropTypes from 'prop-types';
import React, {
  forwardRef,
  useEffect,
  useImperativeHandle,
  useRef,
  useState,
} from 'react';

import ComponentTrack from '@/lib/component-track/componentTrack';
import { debounce } from '@/utils/repaymentUtils';

import { NEW_CONFIRM_EVENT, REPAY_CONFIRM_POINT } from '../../../buriedPoint';
import { CLEAR_ICON } from '../../../img';
import { bizTrack } from '../../../util';

function debounceWithReturn(func, wait) {
  let timeout;
  const resolveQueue = [];
  return () => {
    const context = this;
    const args = arguments;
    if (timeout) clearTimeout(timeout);
    const thisPromise = new Promise((resolve, reject) => {
      timeout = setTimeout(async () => {
        try {
          const result = await func.apply(context, args);
          console.log('debug-code5x-resolve', result, args);
          resolve(result);
        } catch (error) {
          console.log('debounceWithreturn-err', error);
          resolve(null);
        }
      }, wait);
    });
    resolveQueue.push(thisPromise);
    return Promise.race(resolveQueue);
  };
}

const { onComponentTrack } = ComponentTrack;
const prefixCls = 'repayment-confirm-vcode-new';
let timeInterval;
const totalCountdown = 60;

const Vcode = forwardRef((props, ref) => {
  const {
    mobile,
    cardId,
    // needRefresh,
    sendVcode,
    onVcodeChange,
    onSubmit,
    errorMsg,
  } = props;
  const [inputValue, setInputValue] = useState('');
  const [time, setTime] = useState(totalCountdown);
  const [getVCodeTime, setGetVCodeTime] = useState(0);
  const [focusStartTime, setFocusStartTime] = useState(0);
  const [hasSend, setHasSend] = useState(false);
  const [isSending, setIsSending] = useState(false);
  const [vcodeText, setVcodeText] = useState('获取验证码');
  const inputRef = useRef();

  const refreshVcode = () => {
    console.log('debug-codeisrefresh');
    if (timeInterval) clearInterval(timeInterval);
    setIsSending(false);
    setTime(totalCountdown);
    setVcodeText(hasSend ? '重新发送' : '获取验证码');
  };

  useEffect(() => {
    refreshVcode();
    setInputValue('');
  }, [mobile]);

  // useEffect(() => {
  //   console.log('debug-code-refresh');
  //   if (needRefresh) {
  //     setTime(-1);
  //   }
  // }, [needRefresh]);

  useEffect(() => {
    onVcodeChange(inputValue);
  }, [inputValue]);

  useEffect(() => {
    console.log('debug-codeTime', time);
    if (time > 0 && time < totalCountdown) {
      setIsSending(true);
      setVcodeText(`${time}s`);
    } else {
      refreshVcode();
    }
  }, [time]);

  // 跳转去修改预留手机号
  const jumpToModify = () => {
    bizTrack(REPAY_CONFIRM_POINT.CHANGE_MOBILE);
    bizTrack(NEW_CONFIRM_EVENT.POINT_3.eventName, NEW_CONFIRM_EVENT.POINT_3);
    ShuheAPI.openUrl(
      `huanbei://mPaaS/debitCardDetailMobileMPaaS?cardId=${cardId}&fromScene=repaymentConfirm`,
    );
  };

  const onVcode = async () => {
    console.log('debug-code2-startsend');
    let vcodeRes = null;
    setHasSend(true);
    if (!isSending) {
      onComponentTrack('click_get_verify_code', { times: getVCodeTime + 1 });
      bizTrack(
        vcodeText === '获取验证码'
          ? REPAY_CONFIRM_POINT.POINT_16_1
          : REPAY_CONFIRM_POINT.POINT_16_2,
      );
      setGetVCodeTime(getVCodeTime + 1);
      console.log('debug-code3-realsend');
      const resp = await sendVcode();
      vcodeRes = resp;
      const { code, data } = resp || {};
      if (code === 0 && data) {
        // 发送成功时
        console.log('debug-code4-sendRes', vcodeRes);
        setInputValue('');
        timeInterval = setInterval(() => setTime((t) => t - 1), 1000);
        console.log('debug-codex-timer', timeInterval);
      } else {
        console.log('debug-code4xx-sendRes-err', vcodeRes);
      }
    } else {
      // 如果是正在发送中，则返回一个需要校验的结果，否则会中断流程
      vcodeRes = {
        code: 0,
        data: {
          needVerifyCode: true,
        },
      };
      console.log('debug-code3-issending', vcodeRes);
      onComponentTrack('click_get_verify_code', { times: getVCodeTime });
    }
    console.log('debug-code5-sendoutRes', vcodeRes);
    return vcodeRes;
  };

  useImperativeHandle(ref, () => ({
    // onVcode: debounce(onVcode),
    onVcode: debounceWithReturn(onVcode, 500),
    onFocusInput: onInputClick,
    setInputValue,
  }));

  const onInputChange = (e) => {
    const { value } = e.target;
    setInputValue(splitVcode(value));
  };

  const onInputClick = () => {
    inputRef.current.focus();
  };

  const onFocus = () => {
    const startTime = new Date().getTime();
    setFocusStartTime(startTime);
    onComponentTrack('focus_input_verify_code');
    bizTrack(REPAY_CONFIRM_POINT.POINT_14);
  };

  const onBlur = () => {
    const endTime = new Date().getTime();
    const timecost = endTime - focusStartTime;
    onComponentTrack('blur_input_verify_code', {
      timecost,
      bizKey: 'repayment',
    });
    bizTrack(REPAY_CONFIRM_POINT.POINT_15);
  };

  const clearInput = () => {
    setInputValue('');
  };
  return (
    <div className={`${prefixCls}`}>
      <div className={`${prefixCls}-line1`}>
        <div className={`${prefixCls}-line1-text`}>已发送验证码至 {mobile}</div>
        <div
          className={`${prefixCls}-line1-btn ${
            isSending ? 'has-send' : 'not-send'
          }`}
          onClick={() => {
            vcodeText === '重新发送' &&
              bizTrack(
                NEW_CONFIRM_EVENT.POINT_6.eventName,
                NEW_CONFIRM_EVENT.POINT_6,
              );
            debounce(onVcode)();
          }}
        >
          {vcodeText || '获取验证码'}
        </div>
      </div>
      <div className={`${prefixCls}-line2`}>
        <input
          onInput={(e) => {
            e.target.value = e.target.value.replace(/[^\d]/g, '');
            return e;
          }}
          onFocus={onFocus}
          onBlur={onBlur}
          value={inputValue}
          onChange={onInputChange}
          onClick={onInputClick}
          className={`${prefixCls}-line2-input rr-mask`}
          type="tel"
          ref={inputRef}
          maxLength={16}
          placeholder="请输入验证码"
        />
        {String(inputValue)?.length ? (
          <div
            className={`${prefixCls}-line2-clearicon`}
            onTouchStart={clearInput}
            onMouseDown={clearInput}
          >
            <img src={CLEAR_ICON} alt="" />
          </div>
        ) : (
          ''
        )}
        <div className={`${prefixCls}-line2-btn`} onClick={onSubmit}>
          提交
        </div>
      </div>
      <div className={`${prefixCls}-line3`} />
      {/* {device.isInApp && ( */}
      <div className={`${prefixCls}-line4`}>
        {errorMsg ? (
          <div className={`${prefixCls}-line4-errormsg`}>{errorMsg}</div>
        ) : (
          <div />
        )}
        <div onClick={debounce(jumpToModify)}>更换手机号</div>
      </div>
      {/* )} */}
    </div>
  );
});

Vcode.propTypes = {
  mobile: PropTypes.string,
  cardId: PropTypes.string,
  // needRefresh: PropTypes.bool,
  sendVcode: PropTypes.func,
  onVcodeChange: PropTypes.func,
};

Vcode.defaultProps = {
  mobile: '',
  cardId: '',
  // needRefresh: false,
  sendVcode: () => {},
  onVcodeChange: () => {},
};

export default Vcode;
