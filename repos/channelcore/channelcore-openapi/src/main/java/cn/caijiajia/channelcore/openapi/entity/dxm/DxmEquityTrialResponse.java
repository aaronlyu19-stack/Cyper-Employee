package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author lianting
 * @date 2025/7/18 17:42
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DxmEquityTrialResponse extends DefaultResponseBody {
    private static final long serialVersionUID = -3967203667569987613L;

    /**
     * 试算结果
     */
    private List<PrimeTrialResult> primeTrialResultList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrimeTrialResult implements Serializable {
        private static final long serialVersionUID = -3034605636298611125L;
        /**
         * 权益包 ID
         */
        private String primePackageId;
        /**
         * 权益包名称
         */
        private String primePackageName;

        /**
         * 借据还款方式:
         * 21-等额本金
         * 22-等额本息
         */
        private Integer repaymentMethod;
        /**
         * 借据总期数
         */
        private Integer periods;
        /**
         * 权益包面值（单位：分）
         */
        private Long price;
        /**
         * 权益包销售价（单位：分）
         */
        private Long salePrice;
        /**
         * 权益包原价（单位：分）
         */
        private Long originalPrice;
        /**
         * 供应商名称
         */
        private String supplier;
        /**
         * 供应商联系方式
         */
        private String supplierPhone;
        /**
         * 权益包描述
         */
        private List<String> description;
        /**
         * 权益合同列表，类型为 List，
         */
        private List<Protocol> protocolList;
        /**
         * 权益包售卖方式：
         * 1-先享后付，2-先付后享
         */
        private Integer saleType;
        /**
         * 权益包付款方式：1-一笔扣款，2-分期付款
         */
        private Integer payType;

        /**
         * 权益还款计划，类型为
         * List，字段参考repayPlan；
         * saleType=1 时必传；
         */
        private List<RepayPlan> repayPlanList;
        /**
         * 权益还款计划，类型为
         * List，字段参考repayPlan；
         * saleType=1 时必传；
         */
        private List<ProductInfo> productList;


        @Getter
        @Setter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Protocol implements Serializable {
            private static final long serialVersionUID = -3034605636298611125L;

            /**
             * 权益合同名称
             */
            private String protocolName;

            /**
             * 权益合同跳转 URL
             */
            private String protocolUrl;

        }

    }
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlan implements Serializable {
        private static final long serialVersionUID = -3034605636298611125L;

        /**
         * 期数
         */
        private Integer period;
        /**
         * 扣款金额
         */
        private Long amount;
        /**
         * 应还日期，yyyy-MM-dd
         */
        private String payDate;
    }
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductInfo implements Serializable {
        private static final long serialVersionUID = -3034605636298611125L;

        /**
         * 权益产品 ID
         */
        private String primeProductId;
        /**
         * 权益产品名称
         */
        private String primeProductName;
        /**
         * 权益产品面值（单位：分）
         */
        private Long price;
        /**
         * 权益产品销售价（单位：分）
         */
        private Long salePrice;
        /**
         * 权益产品原价（单位：分）
         */
        private Long originalPrice;
        /**
         * 权益类型：
         * 1-尊享出行
         * 2-观影娱乐
         * 3-美食餐饮
         * 4-话费立减
         * 5-生活服务
         */
        private Integer type;
        /**
         * 权益产品描述
         */
        private String description;
         /**
         * 产品 logo 的
          * URL(240x240px)
         */
        private String logoUrl;
    }


}
