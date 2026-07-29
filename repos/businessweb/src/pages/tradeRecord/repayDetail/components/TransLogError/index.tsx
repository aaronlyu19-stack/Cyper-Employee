import styles from './index.less';

const ICON_LOAD_ERROR =
  'https://lattehtml.lattebank.com/assets/images/0-0-1/http-error.png';

export default function TransLogError(props: { retryCallBack: Function }) {
  const retryCallBack = () => {
    if (props?.retryCallBack) {
      props.retryCallBack();
    }
  };

  return (
    <div className={styles.transLogErrorWrapper}>
      <img className={styles.transLogErrorImage} src={ICON_LOAD_ERROR} />
      <span className={styles.transLogErrorMessage}>
        网络不给力，点击重新加载
      </span>
      <span className={styles.transLogErrorRetry} onClick={retryCallBack}>
        重新加载
      </span>
    </div>
  );
}
