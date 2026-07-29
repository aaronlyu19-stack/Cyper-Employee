package cn.caijiajia.repayfront.mock;

import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.repayfront.configuration.Configs;
import com.google.common.collect.Maps;
import org.mockito.Mockito;

import java.util.Map;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/4/26 09:01
 **/
public class ConfigsMock {
    public static void stab(Configs configs) {
        Mockito.when(configs.getRepayRuleMap()).thenAnswer(mock -> {
            Map<String, RepayRule> repayRuleMap = Maps.newHashMap();
            RepayRule.RepayFront.WechatPay wechatPayRule = RepayRule.RepayFront.WechatPay.builder()
                    .exposed(true)
                    .supported(true)
                    .build();
            RepayRule.RepayFront.AliPay aliPayRule = RepayRule.RepayFront.AliPay.builder()
                    .exposed(true)
                    .supported(true)
                    .build();
            RepayRule repayRule = RepayRule.builder()
                    .repayFront(RepayRule.RepayFront.builder()
                            .wechatPay(wechatPayRule)
                            .aliPay(aliPayRule)
                            .build())
                    .build();
            repayRuleMap.put("XZTRUST-XZTRUST_1", repayRule);
            return repayRuleMap;
        });
        Mockito.when(configs.getFundsPartnerConfig()).thenAnswer(mock -> {
            Map<String, FundsPartner> fundsPartnerMap = Maps.newHashMap();
            return fundsPartnerMap;
        });
    }
}
