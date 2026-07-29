import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect } from 'react';

import styles from './index.less';

export const SafePublicityCom = (props) => {
  const { safePublicityResource, emptySpace, track } = props;
  const { postLoanImageUrl, postLoanRedirectUrl } = safePublicityResource || {};
  useEffect(() => {
    !!postLoanImageUrl &&
      track?.({
        eventKey: '12a26e5c-0c66-46e0-b286-bd26eac5342f',
        eventType: '$show',
        behaviorName: '贷后资源位_元素曝光',
        url: postLoanImageUrl,
        eventParams: {
          url: postLoanImageUrl,
        },
      });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [postLoanImageUrl]);

  if (postLoanImageUrl) {
    return (
      <div
        className={styles.SafePublicityCom}
        onClick={() => {
          track?.({
            eventKey: '8c1688b6-53e7-4c04-a7b4-4e8cac110e04',
            eventType: '$click',
            behaviorName: '贷后资源位_元素点击',
            url: postLoanRedirectUrl,
            eventParams: {
              url: postLoanRedirectUrl,
            },
          });
          postLoanRedirectUrl && ShuheAPI.openUrl(postLoanRedirectUrl);
        }}
      >
        <img className={styles.SafePublicityComImg} src={postLoanImageUrl} />
      </div>
    );
  } else {
    return <>{emptySpace}</>;
  }
};
