package cn.caijiajia.lendengine.common.constant;

import com.google.common.collect.ImmutableList;
import lombok.Getter;

import java.util.List;

/**
 * dp标签枚举
 *
 * @author 付晓飞
 * @date 2023/3/1 8:03 下午
 */
@Getter
public enum FeatureHubLabelEnum {

    /**
     * uid 维度标签枚举
     */
    LATEST_DRAW_TIME_BY_BLBTCHHL(FeatureHubIdTypeEnum.UID, "clc_usr_latest_draw_time_by_blbtchhl", "重资产复借"),
    SJS_XWD_ZSY_ZZC(FeatureHubIdTypeEnum.UID, "clc_usr_grp_sjs_xwd_zsy_zzc", "重资产首借"),
    LIGHT_FUND_AGREEMENT_PAY(FeatureHubIdTypeEnum.UID, "rt_usr_agree_pay_light_fund", "已经做过轻资产协议支付的资方列表"),

    /**
     * 资产维度标签枚举
     */
    RT_AST_L10M_PUSH_ORDER_CNT(FeatureHubIdTypeEnum.AST_ID, "r_magicquery_r_rt_ast_l10m_push_order_cnt_API", "最近10分钟资金包推送订单数"),
    RT_AST_L30M_PUSH_ORDER_CNT(FeatureHubIdTypeEnum.AST_ID, "r_magicquery_r_rt_ast_l30m_push_order_cnt_API", "最近30分钟资金包推送订单数"),
    RT_AST_L60M_PUSH_ORDER_CNT(FeatureHubIdTypeEnum.AST_ID, "r_magicquery_r_rt_ast_l60m_push_order_cnt_API", "最近60分钟资金包推送订单数"),
    RT_AST_L10M_PUSH_ORDER_AMOUNT_SUM(FeatureHubIdTypeEnum.AST_ID, "r_magicquery_r_rt_ast_l10m_push_order_amount_sum_API", "最近10分钟资金包推送金额"),
    RT_AST_L30M_PUSH_ORDER_AMOUNT_SUM(FeatureHubIdTypeEnum.AST_ID, "r_magicquery_r_rt_ast_l30m_push_order_amount_sum_API", "最近30分钟资金包推送金额"),
    RT_AST_L60M_PUSH_ORDER_AMOUNT_SUM(FeatureHubIdTypeEnum.AST_ID, "r_magicquery_r_rt_ast_l60m_push_order_amount_sum_API", "最近60分钟资金包推送金额"),
    RT_AST_10M_ORDER_PASS_RATE(FeatureHubIdTypeEnum.AST_ID, "r_magicquery_r_rt_ast_10m_order_pass_rate_API", "最近10分钟资金包推送金额"),
    RT_AST_30M_ORDER_PASS_RATE(FeatureHubIdTypeEnum.AST_ID, "rt_ast_30m_order_pass_rate", "最近30分钟资金包订单通过率"),
    RT_AST_60M_ORDER_PASS_RATE(FeatureHubIdTypeEnum.AST_ID, "r_magicquery_r_rt_ast_60m_order_pass_rate_API", "最近60分钟资金包订单通过率"),
    RT_AST_SUM_LEND_AMOUNT_1D(FeatureHubIdTypeEnum.AST_ID, "r_magicquery_r_rt_ast_sum_lend_amount_1d_API", "截止到当前by资金包重资产在途金额"),
    RT_AST_SUM_LEND_AMOUNT_1H(FeatureHubIdTypeEnum.AST_ID, "rt_ast_sum_lend_amount_1h", "最近60分钟资金包在途金额"),
    ;

    /**
     * 路由标签
     */
    public final static List<FeatureHubLabelEnum> LEND_ROUTE_WAY_LABEL_ENUMS = ImmutableList.of(RT_AST_L10M_PUSH_ORDER_CNT,
            RT_AST_L30M_PUSH_ORDER_CNT,
            RT_AST_L60M_PUSH_ORDER_CNT,
            RT_AST_L10M_PUSH_ORDER_AMOUNT_SUM,
            RT_AST_L30M_PUSH_ORDER_AMOUNT_SUM,
            RT_AST_L60M_PUSH_ORDER_AMOUNT_SUM,
            RT_AST_10M_ORDER_PASS_RATE,
            RT_AST_30M_ORDER_PASS_RATE,
            RT_AST_60M_ORDER_PASS_RATE,
            RT_AST_SUM_LEND_AMOUNT_1D,
            RT_AST_SUM_LEND_AMOUNT_1H);

    FeatureHubLabelEnum(FeatureHubIdTypeEnum idType, String code, String decs) {
        this.idType = idType;
        this.code = code;
        this.decs = decs;
    }

    /**
     * 标签code
     */
    private final FeatureHubIdTypeEnum idType;

    /**
     * 标签code
     */
    private final String code;

    /**
     * 描述
     */
    private final String decs;

}
