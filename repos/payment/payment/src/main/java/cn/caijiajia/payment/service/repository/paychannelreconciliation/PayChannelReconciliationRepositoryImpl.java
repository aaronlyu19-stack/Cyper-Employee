package cn.caijiajia.payment.service.repository.paychannelreconciliation;

import cn.caijiajia.payment.repository.datahub.TCasFPayChannelReconciliationMapper;
import cn.caijiajia.payment.repository.dto.datahub.TCasFPayChannelReconciliation;
import cn.caijiajia.payment.repository.dto.datahub.TCasFPayChannelReconciliationExample;
import cn.caijiajia.payment.service.repository.paychannelreconciliation.bo.DataLoadBo;
import cn.caijiajia.payment.service.repository.paychannelreconciliation.bo.PayChannelReconciliation;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2019-08-13 15:20
 */
@Service
public class PayChannelReconciliationRepositoryImpl implements IPayChannelReconciliationRepository {
    @Autowired
    private TCasFPayChannelReconciliationMapper payChannelReconciliationMapper;
    @Autowired
    private ModelMapper modelMapper;

    @Override
    public DataLoadBo getPayChannelReconciliation(Long etlId, int limit, Date dealTime) {
        TCasFPayChannelReconciliationExample tCasFPayChannelReconciliationExample = new TCasFPayChannelReconciliationExample();
        tCasFPayChannelReconciliationExample.createCriteria()
                .andEtlIdGreaterThan(etlId)
                .andDeaTimGreaterThanOrEqualTo(dealTime);
        tCasFPayChannelReconciliationExample.setOrderByClause("etl_id asc limit " + limit);
        List <TCasFPayChannelReconciliation> list = payChannelReconciliationMapper.selectByExample(tCasFPayChannelReconciliationExample);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        TCasFPayChannelReconciliation tCasFPayChannelReconciliation = list.get(list.size()-1);
        return DataLoadBo.builder()
                .payChannelReconciliationList(ConvertUtils.convert(list, payChannelReconciliation -> modelMapper.map(payChannelReconciliation, PayChannelReconciliation.class)))
                .lastId(tCasFPayChannelReconciliation.getEtlId())
                .dateInsertTime(tCasFPayChannelReconciliation.getEtlCrtTim())
                .dealTime(tCasFPayChannelReconciliation.getDeaTim())
                .build();
    }

    @Override
    public PayChannelReconciliation getByEtlId(Long etlId) {
        TCasFPayChannelReconciliation tCasFPayChannelReconciliation = payChannelReconciliationMapper.selectByPrimaryKey(etlId);
        if (Objects.isNull(tCasFPayChannelReconciliation)) {
            return null;
        }
        return modelMapper.map(tCasFPayChannelReconciliation, PayChannelReconciliation.class);
    }
}
