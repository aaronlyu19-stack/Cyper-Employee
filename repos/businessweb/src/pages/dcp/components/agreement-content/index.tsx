import { useEffect, useState, useRef } from 'react';
import ShuheAPI from '@shuhejs/shuheapi';
import { jump } from '@/utils/index';
import styles from './index.less';

interface staticAgreementListProps {
  agreementName: string;
  agreementUrl: string;
}

interface AgreementContentProps {
  title?: string;
  content?: string;
  btnTxt: string;
  agreementUrl?: string;
  buttonRestriction?: string;
  needCountDown: boolean;
  countDownSeconds?: number;
  preStaticDesc?: string;
  staticAgreementList?: staticAgreementListProps[];
  visible: boolean;
  showClose: boolean;
  onConfirm?: () => void;
  onClose: () => void;
  onExposureTrack?: () => void;
  onAgreementItemClickTrack?: () => void;
}

let countDownTimer;

export default function (props: AgreementContentProps) {
  const {
    title,
    content,
    btnTxt,
    agreementUrl,
    buttonRestriction,
    needCountDown,
    countDownSeconds = 0,
    preStaticDesc,
    staticAgreementList = [{}],
    visible,
    showClose,
    onConfirm,
    onClose,
    onExposureTrack,
    onAgreementItemClickTrack,
  } = props;

  const [disable, setDisable] = useState(true);
  const [countDown, setCountDown] = useState(0);

  const agreementWrapperRef = useRef<HTMLDivElement>(null);

  const [xieyiUrl, setXieyiUrl] = useState(agreementUrl);
  const [page, setPage] = useState(0);

  useEffect(() => {
    if (!visible) {
      setCountDown(countDownSeconds);
      clearTimeout(countDownTimer);
      setDisable(true);

      const agreementWrapper = agreementWrapperRef.current;
      if (agreementWrapper) agreementWrapper.scrollTop = 0;
      return;
    }
    onExposureTrack && onExposureTrack();

    // needCountDown=false，拖动到底部才能阅读
    // needCountDown=true，看readingTime是否大于0
    if (needCountDown === true) {
      if (countDownSeconds <= 0) {
        // 等于0，直接可提交
        setDisable(false);
      } else {
        //倒计时
        setCountDown(countDownSeconds);
        readingCountdown(countDownSeconds);
      }
    }

    setTimeout(() => {
      // 等content渲染完，再判断是否出了滚动条
      if (needCountDown === false) {
        agreementDomListener();
      }
    }, 0);
  }, [visible]);

  const onIframeLoad = (e: any) => {
    try {
      const ifr = e.target;
      let windowDoc = ifr?.contentWindow?.document;
      let contentDoc = ifr?.contentDocument;

      let iDoc = windowDoc || (contentDoc as Document);
      const height = iDoc?.body?.scrollHeight;
      if (height > 0) {
        console.log('height', height);
        ifr.style.height = `${height}px`;
      } else {
        console.log('I don not know why the height is 0, so can not update iframe height');
      }
      agreementDomListener();
    } catch (err) {
      console.log('onIframeLoad 进入catch流程，按钮置为可点击');
      setDisable(false);
    }
  };

  const readingCountdown = (curCountDown: number) => {
    if (curCountDown <= 0) {
      setDisable(false);
      console.log('倒计时时间到，按钮置为可点击');
      return;
    }

    // 倒计时结束后可点击
    countDownTimer = setTimeout(() => {
      clearTimeout(countDownTimer);
      const latestCountdown = curCountDown - 1;
      setCountDown(latestCountdown);
      readingCountdown(latestCountdown);
    }, 1000);
  };

  const agreementDomListener = () => {
    if (needCountDown === true) return;

    const agreementWrapper = agreementWrapperRef.current;
    const scrollHeight = agreementWrapper?.scrollHeight || 0; // 文档 总长（高）度 scrollHeight
    const clientHeight = agreementWrapper?.clientHeight || 0; // 盒子高度：可视区的高度
    // console.log('scrollHeight <= clientHeight', scrollHeight, clientHeight);
    // 内容长度短于wrapper 的高度时，无需添加滚动事件，且disable 为false
    if (scrollHeight <= clientHeight) {
      setDisable(false);
      console.log('无滚动条，按钮置为可点击');
      return;
    }

    const handleScroll = (e: any) => {
      // 变量scrollTop是滚动条滚动时，距离盒子顶部的距离
      var scrollTop = e.target.scrollTop;
      // 变量windowHeight是可视区的高度
      var windowHeight = e.target.clientHeight;
      // 变量scrollHeight是滚动条的总高度
      var scrollHeight = e.target.scrollHeight;
      // 滚动条到底部的条件
      // console.log(
      //   'scrollTop, windowHeight',
      //   scrollTop,
      //   windowHeight,
      //   scrollTop + windowHeight,
      // );
      if (scrollTop + windowHeight >= scrollHeight - 1) {
        const agreementWrapper = agreementWrapperRef.current;
        setDisable(false);
        console.log('滑到到底部，按钮置为可点击');
        agreementWrapper?.removeEventListener('scroll', handleScroll);
      }
    };
    agreementWrapper?.addEventListener('scroll', handleScroll);
  };

  const renderAgreementContent = () => {
    if (xieyiUrl) {
      const joinUrl = getJoinAgreementUrl(xieyiUrl);
      return (
        <div className={styles.iframeContent} ref={agreementWrapperRef}>
          <iframe id="iframe-content" frameBorder="0" onLoad={onIframeLoad} src={joinUrl}></iframe>
        </div>
      );
    }
    return content ? (
      <div className={styles.iptContent} ref={agreementWrapperRef} dangerouslySetInnerHTML={{ __html: content }}>
        {/* {content} */}
      </div>
    ) : null;
  };

  const handleConfirm = () => {
    if (disable) {
      return;
    }
    onConfirm && onConfirm();
  };
  const nextPage = () => {
    setPage(page + 1);
  };
  useEffect(() => {
    setXieyiUrl(staticAgreementList[page].protocolUrl);
  }, [page]);

  const jumpToAgreement = (agreementUrl) => {
    onAgreementItemClickTrack && onAgreementItemClickTrack();
    jump(agreementUrl);
  };

  return (
    <div className={styles.wrapper}>
      {showClose && <div className={styles.closeIcon} onClick={onClose} />}
      <div className={styles.header}>{staticAgreementList[page].title || title}</div>
      {renderAgreementContent()}
      {staticAgreementList.length > 1 && staticAgreementList.length != page + 1 && (
        <div className={styles.aggreement}>
          {/* <span className={styles.desc}>{preStaticDesc}</span> */}
          {/* {staticAgreementList.map((item, index) => (
              <span key={index}>
                <span className={styles.protocal} onClick={() => jumpToAgreement(item.protocolUrl)}>
                  {item.title}
                </span>
                {index === staticAgreementList.length - 1 ? '' : <span className={styles.desc}>和</span>}
              </span>
            ))} */}
          {<span onClick={nextPage}>下一页</span>}
        </div>
      )}
      <div className={styles.footer}>
        <button onClick={handleConfirm} disabled={disable}>
          {needCountDown === false && disable ? '请滑动至底部，阅读协议后提交' : btnTxt}
          {!!countDown && <span>({`${countDown}`})</span>}
        </button>
      </div>
    </div>
  );
}

/**
 * @description: 如果是虚拟域名，转换成客户端可拦截的域，以获得跨域内容。同时拼接相应公参
 * @param {string} url
 * @return {string}
 */
const getJoinAgreementUrl = (aUrl: string): string => {
  function convertUrl(url: string) {
    const hostname = window.location.hostname;
    const virtualExp = /^[0-9]{8}\.[A-Za-z0-9]+\.lattebank.com/;

    const isVirtual = virtualExp.test(hostname);
    if (!isVirtual) {
      return url;
    }
    // eslint-disable-next-line no-undef
    const origin = new URL(url).origin;
    const pathname = url.split(origin)[1];
    return `${window.location.origin}/client_relative${pathname}`;
  }
  const newUrl = convertUrl(aUrl);
  const joinParamsUrl = ShuheAPI.joinObjToUrl(ShuheAPI.commonObj, newUrl);
  return joinParamsUrl;
};
