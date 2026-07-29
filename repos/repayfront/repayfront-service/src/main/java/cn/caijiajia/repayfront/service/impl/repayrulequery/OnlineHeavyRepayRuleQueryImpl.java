package cn.caijiajia.repayfront.service.impl.repayrulequery;

import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleOnlineElementObject;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.configuration.IAccountingConfigGather;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.mapping.RepayRuleMapper;
import cn.caijiajia.repayfront.service.IRepayRuleQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 线上重资产还款规则查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/24
 */
@Service
public class OnlineHeavyRepayRuleQueryImpl implements IRepayRuleQueryService {

    @Autowired
    private IAccountingConfigGather accountingConfigGather;

    @Override
    public Boolean isRepayRuleExist(RepayWay repayWay, String assetsAttribute) {
        return (repayWay == null || RepayWay.isManualRepay(repayWay)) && AssetAttributeEnum.HEAVY_ASSET.getCode().equals(assetsAttribute);
    }

    @Override
    public RepayRuleBo getRepayRule(String assetBank, String assetId, RepayWay repayWay, String productCd, String channelGroup) {
        final RepayRuleOnlineElementObject repayRuleOnline = accountingConfigGather.getRepayRuleOnline(assetId, productCd, channelGroup, repayWay);
        if (repayRuleOnline != null) {
            return RepayRuleMapper.INSTANCE.convertRepayRule(repayRuleOnline);
        }
        return null;
    }
}
