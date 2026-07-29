package cn.caijiajia.repayfront.service.impl.repayrulequery;

import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleElementObject;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.configuration.IAccountingConfigGather;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.mapping.RepayRuleMapper;
import cn.caijiajia.repayfront.service.IRepayRuleQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 人工&线下还款规则查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/24
 */
@Service
public class OfflineRepayRuleQueryImpl implements IRepayRuleQueryService {

    @Autowired
    private IAccountingConfigGather accountingConfigGather;

    @Override
    public Boolean isRepayRuleExist(RepayWay repayWay, String assetsAttribute) {
        return repayWay != null && (RepayWay.isAoOffline(repayWay) || RepayWay.isManualDeduct(repayWay));
    }

    @Override
    public RepayRuleBo getRepayRule(String assetBank, String assetId, RepayWay repayWay, String productCd, String channelGroup) {
        final RepayRuleElementObject repayRule = accountingConfigGather.getRepayRule(assetId, productCd, channelGroup, repayWay);
        if (repayRule != null) {
            return RepayRuleMapper.INSTANCE.convertRepayRule(repayRule, repayWay);
        }
        return null;
    }
}
