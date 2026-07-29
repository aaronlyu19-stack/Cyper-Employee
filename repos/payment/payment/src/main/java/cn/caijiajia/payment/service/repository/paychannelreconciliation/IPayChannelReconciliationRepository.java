package cn.caijiajia.payment.service.repository.paychannelreconciliation;

import cn.caijiajia.payment.service.repository.paychannelreconciliation.bo.DataLoadBo;
import cn.caijiajia.payment.service.repository.paychannelreconciliation.bo.PayChannelReconciliation;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2019-08-13 15:18
 */
public interface IPayChannelReconciliationRepository  {
    DataLoadBo getPayChannelReconciliation(Long etlId, int limit, Date dealTime);

    PayChannelReconciliation getByEtlId(Long etlId);
}
