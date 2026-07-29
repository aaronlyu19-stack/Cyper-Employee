package cn.caijiajia.channelcore.difference.yqg.constants;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 洋钱罐方法
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/19
 */
@Getter
@AllArgsConstructor
public enum YqgMethods {

    /**
     * 用户准入
     */
    ACCESS("/yqg/api/v1/user/check", RouteKey.ACCESS),
    /**
     * 授信申请
     */
    CREDIT_APPLY("/yqg/api/v2/credit/apply", RouteKey.CREDIT_APPLY),
    /**
     * 授信结果查询
     */
    QUERY_CREDIT("/yqg/api/v2/credit/result", RouteKey.QUERY_CREDIT),
    /**
     * 授信结果查询
     */
    CREDIT_LIMIT("/yqg/api/v2/credit/limit", RouteKey.CREDIT_LIMIT),
    /**
     * 支持的银行列表查询
     */
    QUERY_BANK("/yqg/api/v2/bank/support", RouteKey.QUERY_BANK),
    /**
     * 获取用户已绑银行卡列表
     */
    QUERY_CARD("/yqg/api/v2/bank/cardList", RouteKey.QUERY_CARD),
    /**
     * 绑卡发送短信验证码
     */
    BIND_CARD("/yqg/api/v2/bank/bind", RouteKey.BIND_CARD),
    /**
     * 短信验证码校验
     */
    SIGNING_CARD("/yqg/api/v2/code/verify", RouteKey.SIGNING_CARD),
    /**
     * 同步短信验证码校验
     */
    SIGNING_CARD_SYNC("/yqg/api/v2/code/verify", RouteKey.SIGNING_CARD_SYNC),
    /**
     * 短信验证码校验
     */
    SCENE_AGREE("/yqg/api/v2/contract", RouteKey.SCENE_AGREE),
    /**
     * 借款试算
     */
    LOAN_TRIAL("/yqg/api/v2/loan/trial", RouteKey.LEND_TRIAL),

    /**
     * 借款提交
     */
    LOAN_CONFIRM("/yqg/api/v2/loan/confirm", RouteKey.LEND_SUBMIT),

    /**
     * 借款查询
     */
    LEND_QUERY("/yqg/api/v1/order/getOrderStatus", RouteKey.LEND_QUERY),
    /**
     * 还款计划
     */
    REPAY_PLAN("/yqg/api/v1/repayment/getRepayPlan", RouteKey.REPAY_PLAN),
    /**
     * 还款试算
     */
    REPAY_TRIAL("/yqg/api/v1/repayment/getRepayDetail", RouteKey.REPAY_TRIAL),
    /**
     * 还款提交
     */
    REPAY_SUBMIT("/yqg/api/v2/repay", RouteKey.REPAY_SUBMIT),
    /**
     * 还款查询
     */
    REPAY_RESULT("/yqg/api/v2/repay/result", RouteKey.REPAY_QUERY),
    /**
     * 放款成功订单列表查询
     */
    LEND_LIST_QUERY("/yqg/api/v2/loan/successList", RouteKey.LEND_LIST_QUERY),
    /**
     * 权益查询
     */
    RIGHT_QUERY("/yqg/api/v2/loan/right/detail", RouteKey.LEND_QUERY_V2),
;

    private final String method;
    private final String routeKey;
}
