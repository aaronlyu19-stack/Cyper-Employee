import closeIconUrl from '../../img/closeIcon.svg';
import styles from './index.less';

interface IModalHeaderProps {
  /** 标题文本 */
  title?: string;
  /** 是否显示关闭图标 */
  showCloseIcon: boolean;
  /** 关闭按钮点击回调 */
  onClose: () => void;
}

/**
 * 弹窗头部组件
 * 负责展示标题和关闭按钮
 */
export const ModalHeader = ({
  title,
  showCloseIcon,
  onClose,
}: IModalHeaderProps) => {
  return (
    <div className={styles.header}>
      <div className={styles.headerBack} />
      <div className={styles.headerTitle}>
        {title && <span dangerouslySetInnerHTML={{ __html: title }} />}
      </div>
      <div className={styles.headerClose}>
        {showCloseIcon && (
          <img src={closeIconUrl} alt="close" onClick={onClose} />
        )}
      </div>
    </div>
  );
};
