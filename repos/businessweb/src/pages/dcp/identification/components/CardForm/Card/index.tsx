import { cardClickTrack } from '@/pages/dcp/identification/lib/track';

import styles from './index.less';

export enum CardStatus {
  INIT,
  RESCAN,
}
export interface ICardData {
  status: CardStatus;
  img: string;
}

export interface IHeaderProps {
  data: ICardData;
  onScan: (side: number) => void;
  side: number;
}

export default function (props: IHeaderProps) {
  const { data, onScan, side } = props;
  const { status = CardStatus.INIT, img } = data;

  const clickCard = () => {
    cardClickTrack(side, status);
    onScan(side);
  };

  return (
    <div className={styles.container} onClick={clickCard}>
      <div className={styles.img} style={{ backgroundImage: `url(${img})` }} />
      {status === CardStatus.RESCAN && (
        <div className={styles.reScan}>
          <div className={styles.scanIcon} />
          <div className={styles.tips}>重新上传</div>
        </div>
      )}
    </div>
  );
}
