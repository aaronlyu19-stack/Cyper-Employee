import type { FC } from 'react';

import styles from './index.module.less';

interface InstitutionCardProps {
  /** 机构信息数据 */
  data?: {
    /** 受让方名称 */
    soldTo?: string;
    /** 出让时间 */
    soldTime?: string;
    /** 联系电话（可选） */
    contactPhone?: string;
    /** 机构提示信息（可选） */
    institutionTip?: string;
  } | null;
  /** 拨打电话回调函数 */
  onCallPhone: (phone: string) => void;
}

/**
 * 机构信息卡片组件
 * 展示受让方信息、出让时间、联系电话等
 */
const InstitutionCard: FC<InstitutionCardProps> = ({ data, onCallPhone }) => {
  if (!data) return null;

  const { soldTo, contactPhone, institutionTip } = data;

  return (
    <div className={styles.card}>
      <div className={styles.top}>
        <div className={styles.left}>
          <span className={styles.label}>{soldTo || '-'}</span>
          {contactPhone && (
            <span className={styles.phone}>联系电话:{contactPhone}</span>
          )}
        </div>
        {contactPhone && (
          <div
            className={styles.right}
            onClick={() => onCallPhone(contactPhone)}
          >
            <div className={styles.callPhoneIcon} />
          </div>
        )}
      </div>
      {institutionTip && <div className={styles.tip}>{institutionTip}</div>}
    </div>
  );
};

export default InstitutionCard;
