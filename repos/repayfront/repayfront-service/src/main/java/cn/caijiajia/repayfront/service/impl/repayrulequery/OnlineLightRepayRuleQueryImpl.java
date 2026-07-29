package cn.caijiajia.repayfront.service.impl.repayrulequery;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.client.FundWallQueryClient;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.mapping.RepayRuleMapper;
import cn.caijiajia.repayfront.service.IRepayRuleQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 线上轻资产还款规则查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/24
 */
@Slf4j
@Service
public class OnlineLightRepayRuleQueryImpl implements IRepayRuleQueryService {

    @Autowired
    private IFundConfigGather fundConfigGather;
    @Autowired
    private FundWallQueryClient fundWallQueryClient;

    @Override
    public Boolean isRepayRuleExist(RepayWay repayWay, String assetsAttribute) {
        return (repayWay == null || RepayWay.isManualRepay(repayWay)) && AssetAttributeEnum.LIGNT_ASSET.getCode().equals(assetsAttribute);
    }

    @Override
    public RepayRuleBo getRepayRule(String assetBank, String assetId, RepayWay repayWay, String productCd, String channelGroup) {
        //获取配置
        final FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigGather.queryFundConfigFundRepayRule(assetBank, assetId);
        //配置装换内部对象
        RepayRuleBo repayRuleBo = RepayRuleMapper.INSTANCE.convertRepayRule(fundConfigFundRepayRule);
        //是否已下线配置赋值
        repayRuleBo.setRepayDegradation(fundWallQueryClient.checkFundOffline(assetBank,assetId));
        return repayRuleBo;
    }
}
