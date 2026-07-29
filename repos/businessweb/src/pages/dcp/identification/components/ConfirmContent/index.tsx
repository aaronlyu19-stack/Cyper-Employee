import styles from './index.less';

export interface IConfirmContentProps {
  list: Array<{ label: string; value: string }>;
}

export default function (props: IConfirmContentProps) {
  const { list } = props;

  return (
    <div className={styles.container}>
      {list.map((itm, idx) => (
        <div key={idx} className={styles.row}>
          <div className={styles.label}>{itm.label}</div>
          <div className={styles.value}>{itm.value}</div>
        </div>
      ))}
    </div>
  );
}
