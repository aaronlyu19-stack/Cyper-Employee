import styles from './index.less';

export interface IHeaderProps {
  content: string | undefined;
}

export default function (props: IHeaderProps) {
  const { content } = props;

  return <div className={styles.header}>{content}</div>;
}
