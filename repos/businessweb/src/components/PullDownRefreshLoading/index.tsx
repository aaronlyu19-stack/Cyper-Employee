import styles from './index.less';
import loadingAnimation from './loading.gif';

export function PullDownRefreshLoading() {
  return (
    <div className={styles.pullDownRefreshLoading}>
      <img className={styles.loadingGif} src={loadingAnimation} alt="loading" />
    </div>
  );
}
