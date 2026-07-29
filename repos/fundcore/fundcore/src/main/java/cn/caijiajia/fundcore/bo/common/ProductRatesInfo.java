package cn.caijiajia.fundcore.bo.common;

import lombok.*;

/**
 * @Auhtor wuhongwei
 * @Date 2021/11/8
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRatesInfo {
    /**
     * 年利率
     */
    private String yearRate;
    /**
     * 还款方式
     */
    private String repayMethod;
    /**
     * 是否可提前还款
     */
    private String earlyRepay;
    /**
     * 期数
     */
    private String termNum;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    private static class FeeRatedetail{
        private String Executionfee;
        private String beforExecutionfee;
    }
}
