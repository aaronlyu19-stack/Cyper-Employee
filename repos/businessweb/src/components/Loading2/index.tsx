import styles from './index.less';

interface Props {
  className?: string;
}

const Loading2 = ({ className = '' }: Props) => {
  return (
    <div className={`${styles.loading2} ${className}`}>
      <div className={styles.icon} />
    </div>
  );
};

export default Loading2;
