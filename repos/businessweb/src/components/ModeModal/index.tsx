import Dialog from '@/components/Dialog';

import styles from './index.less';
import SelectList, { ISelectedItem, ISelectListProps } from './SelectList';

interface IModeModalProps {
  visible: boolean;
  mask?: boolean; // 是否显示蒙层
  maskClosable?: boolean; // 点击蒙层时是否关闭 dialog
  selectListProps: ISelectListProps;
  onClose: () => void;
}

export default function ModeModal(props: IModeModalProps) {
  const {
    visible,
    onClose,
    mask = true,
    maskClosable = true,
    selectListProps,
  } = props;

  const handleOnSelect = (selectedItem: ISelectedItem) => {
    const { onSelect } = selectListProps;

    onSelect && onSelect(selectedItem);
    onClose();
  };

  const setFooterNode = () => {
    return (
      <div className={styles.modalFooter} onClick={onClose}>
        取消
      </div>
    );
  };

  return (
    <Dialog
      visible={visible}
      mask={mask}
      maskClosable={maskClosable}
      destroyOnClose
      dialogAnimation="fade"
      markAnimation="fade"
      footerNode={setFooterNode()}
      dialogClassName={styles.modalContainer}
      dialogWrapClassName={styles.modalWrap}
      // 操作
      onClose={onClose}
    >
      <SelectList {...selectListProps} onSelect={handleOnSelect} />
    </Dialog>
  );
}
