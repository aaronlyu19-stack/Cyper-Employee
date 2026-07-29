import ShuheAPI from '@shuhejs/shuheapi';
import { onTrack, EVENT_KEY } from '@/pages/dcp/identification/lib/track';

import styles from './index.less';

export interface ITitleProps {
  title: string;
  description: string;
}

export default function (props: ITitleProps) {
  const { title, description } = props;

  const handleClick = () => {
    onTrack({
      eventKey: EVENT_KEY.QUESTION_CLICK,
      eventName: description,
    });
    ShuheAPI.openUrl('https://c.lattebank.com/loanweb/z7/1060');
  };

  return (
    <div className={styles.titleWrapper}>
      <div className={styles.title}>{title}</div>
      <div className={styles.description} onClick={handleClick}>
        {description}
      </div>
    </div>
  );
}
