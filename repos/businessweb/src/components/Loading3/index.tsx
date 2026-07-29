import styles from './style.less';

interface LoadingV3Props {
  text?: string;
  className?: string;
}

export const LoadingV3 = ({ text = '加载中…', className }: LoadingV3Props) => {
  const getLoadingClass = () => {
    const cls = [styles.loadingV3];
    if (className) {
      cls.push(className);
    }
    return cls.join(' ');
  };
  return (
    <div className={getLoadingClass()}>
      <div className={styles.icon} />
      <div className={styles.text}>{text}</div>
    </div>
  );
};
