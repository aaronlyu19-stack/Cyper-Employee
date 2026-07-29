package cn.sunline.cls.own.service.delegator;

import cn.caijiajia.accountingconfig.workshop.AccountBillClient;
import cn.caijiajia.accountingconfig.workshop.constant.Constants;
import cn.caijiajia.accountingconfig.workshop.constant.ModuleTypeEnum;
import cn.caijiajia.accountingconfig.workshop.req.DimensionConfigInfoReq;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CommonRuleElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.ConfigBoElementObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 读取账务配置委托类
 *
 * @author wangtaotao
 */
@Service
public class AccountingConfigDelegator {

    @Autowired
    private AccountBillClient accountBillClient;

    /**
     * 读取账务车间配置协商还款宽限期配置
     *
     * @return
     */
    public Integer getNegotiateGracePeriod() {
        final CommonRuleElementObject commonRuleElementObject = this.queryCommonRule();
        return Optional.ofNullable(commonRuleElementObject).map(CommonRuleElementObject::getNegotiateGracePeriod).orElse(null);
    }

    /**
     * 获取公共配置
     *
     * @return
     */
    public CommonRuleElementObject queryCommonRule() {
        DimensionConfigInfoReq queryReq = DimensionConfigInfoReq.builder().assetId(Constants.DEFAULT_DIMENSION_VAL).channelGroup(Constants.DEFAULT_DIMENSION_VAL).productCd(Constants.DEFAULT_DIMENSION_VAL).moduleKey(ModuleTypeEnum.COMMON_RULE_CONFIG).build();
        ConfigBoElementObject configBo = accountBillClient.queryDimensionConfigInfoNew(queryReq);
        if (configBo != null && configBo.getCommonRule() != null) {
            return configBo.getCommonRule();
        }
        return null;
    }
}