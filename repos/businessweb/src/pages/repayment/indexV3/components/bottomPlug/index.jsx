import styles from './index.less';

const BottomPlug = (props) => {
  const { isV2 = false } = props;
  return <div className={isV2 ? styles.bottomPlugV2 : styles.bottomPlug} />;
};

export default BottomPlug;
