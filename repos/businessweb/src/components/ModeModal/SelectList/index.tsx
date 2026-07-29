import styles from './index.less';

export interface ISelectedItem {
  label: string;
  value: string;
}

export interface ISelectListProps {
  list: ISelectedItem[];
  onSelect: (selectedItem: ISelectedItem) => void;
}

export default function SelectList(props: ISelectListProps) {
  const { list, onSelect } = props;

  return (
    <>
      {list.map((item) => (
        <div className={styles.item} key={item.value} onClick={() => onSelect(item)}>
          <div>{item.label}</div>
        </div>
      ))}
    </>
  );
}
