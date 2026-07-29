package cn.caijiajia.repayfront.configuration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 结清债转标签key包括结果的映射关系
 * * ①标签 featureKey（查询参数） 由三部分组成,由"_"分隔。
 * 第一部分为标签类型：
 * 即时标签(clc)、原生标签（syn）、实时标签（rt）、离线标签（off），
 * 第二部分为标签主题：
 * stg_ord（订单）、usr（用户）、dev（设备）、act（账户）、stg_pln（分期计划）、
 * law（案件）、rpt（报告）、ast（资金计划）、ip（IP地址）、bnk_stg_pln（资方分期计划）、
 * adv_pln（广告计划）、adv_mtr（广告素材）、adv_act（广告账户）、crd（银行卡）
 * 第三部分为自定义名称
 * * ②标签主题idType（查询参数）：
 * STG_ORD_NO（订单）、UID（用户）、DEV_ID（设备）、ACT_NO（账户）、STG_PLN_NO（分期计划）、LAW_ID（案件）、
 * DATA_ID,TABLE_NAME,ARRAY_INDEX（报告）、
 * AST_ID（资金计划）、IP（IP地址）、BNK_STG_PLN_NO（资方分期计划）、
 * ADV_PLN_ID（广告计划）、ADV_MTR_ID（广告素材）、ADV_ACT_ID（广告账户）、CRD_ID（银行卡）
 *
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/5/27
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClaimPayoffKeyResultMapping {
    /**
     * 当前即时标签是否启用
     */
    private boolean enable;

    /**
     * 资方列表
     */
    private List<String> bankList;
    /**
     * 标签key
     */
    private String featureKey;
    /**
     * 标签主题
     */
    private String idType;

    /**
     * 标签结果映射
     */
    private Map<String,Boolean> resultMapping;
}
