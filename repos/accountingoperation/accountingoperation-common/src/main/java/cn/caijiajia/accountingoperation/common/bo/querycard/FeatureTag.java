package cn.caijiajia.accountingoperation.common.bo.querycard;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 标签平台标签
 * @Date:Create: in 2024/4/8 11:42
 */

@Getter
@AllArgsConstructor
public enum FeatureTag {

    /**
     * 卡签约版本
     */
    OFF_CRD_SIG_AGR("off_crd_sig_agr"),
    /**
     * 卡签约时间
     */
    OFF_CRD_SIG_TIM("off_crd_sig_tim"),
    /**
     * 订单回购标识
     */
    OFF_STG_ORD_BUY_BCK_FLAG("clc_stg_ord_buy_bck_flg"),

    ;

    private String code;

    /**
     * 卡信息关联标签
     *
     * @return
     */
    public static List<String> getCardFeatures() {
        return Lists.newArrayList(OFF_CRD_SIG_AGR.getCode(), OFF_CRD_SIG_TIM.getCode());
    }

    /**
     * 订单信息关联标签
     *
     * @return
     */
    public static List<String> getOrderFeatures() {
        return Lists.newArrayList(OFF_STG_ORD_BUY_BCK_FLAG.getCode());
    }
}
