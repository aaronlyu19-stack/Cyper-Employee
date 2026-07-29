import styles from './index.less';

interface IModalContentProps {
  /** 营销图片URL */
  imageUrl?: string;
}

/**
 * 弹窗内容组件
 * 负责展示营销图片
 */
export const ModalContent = ({ imageUrl }: IModalContentProps) => {
  if (!imageUrl) {
    return null;
  }

  return (
    <div className={styles.content}>
      <img className={styles.contentImage} src={imageUrl} alt="marketing" />
    </div>
  );
};
