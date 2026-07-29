package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * bizflow标准业务流
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/28
 */
@Getter
@AllArgsConstructor
public enum RouteKeyBizFlowConfig {

    /**
     * 撞库
     */
    ACCESS("access"),
    /**
     * 授信
     */
    CREDIT_APPLY("creditApply"),
    /**
     * 绑卡
     */
    BIND_CARD("bindCard"),
    /**
     * 绑卡签约
     */
    SIGNING_CARD("signingCard"),
    /**
     * 借款试算
     */
    LEND_TRIAL("lendTrial"),
    /**
     * 借款提交
     */
    LEND_SUBMIT("lendSubmit"),
    /**
     * 借款试算
     */
    REPAY_TRIAL("repayTrial"),
    /**
     * 借款提交
     */
    REPAY_SUBMIT("repaySubmit"),
    ;

    private String routeKey;

    public static String getRouteKeyBizFlow(String key) {
        final boolean match = Arrays.stream(RouteKeyBizFlowConfig.values())
                .anyMatch(it -> it.getRouteKey().equals(key));
        return match ? key + CommonConsts.BIZ_FLOW_HANDLER : key;
    }
}
