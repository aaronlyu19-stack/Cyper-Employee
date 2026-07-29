package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DxmQueryRightOrderResponse extends DefaultResponseBody {
    /**
     * 试算结果
     */
    private List<DxmQueryRightOrderResponse.PrimeOrder> primeOrderList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrimeOrder implements Serializable {
        private static final long serialVersionUID = 469095176377941110L;


        /**
         * 客户号 ID
         */
        private String customerId;

        /**
         * 机构权益订单 ID
         */
        private String instPrimeOrderId;
        /**
         * 权益包 ID
         */
        private String primePackageId;
        /**
         * 权益包名称
         */
        private String primePackageName;
        /**
         * 总金额（单位：分）
         */
        private Long amount;
        /**
         * 已付金额（单位：分）
         */
        private Long paidAmount;
        /**
         * 退款金额（单位：分）
         */
        private Long refundAmount;

        /**
         * 订单状态：2-下单完成 3-下单失败 4-已取消
         */
        private Integer status;
        /**
         * 生效状态：1-待生效、2-生效中、3-已失效
         */
        private Integer validStatus;
        /**
         * 可支付状态：0-不可支付, 1-可支付
         */
        private Integer payableStatus;
        /**
         * 可退款状态：0-不可退款, 1-可退款
         */
        private Integer refundableStatus;

        /**
         * 过期时间 yyyy-MM-dd HH:mm:ss
         */
        private String expireTime;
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
         * 权益包描述；列表长度少于
         * 20；
         */
        private List<String> description;


        /**
         * 权益还款计划，类型为
         * List，字段参考repayPlan；
         * saleType=1 时必传；
         */
        private List<DxmQueryRightOrderResponse.RepayPlan> repayPlanList;
        /**
         * 权益还款计划，类型为
         * List，字段参考repayPlan；
         * saleType=1 时必传；
         */
        private List<DxmQueryRightOrderResponse.ProductOrder> productOrderList;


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
         * 已付金额（单位：分）
         */
        private Long paidAmount;
        /**
         * 退款金额（单位：分）
         */
        private Long refundAmount;
        /**
         * 期序状态：1-待支付、2-支付中、3-已支付
         */
        private Integer status;
        /**
         * 扣款时间yyyy-MM-dd HH:mm:ss
         */
        private String payTime;
        /**
         *应还日期，yyyy-MM-dd
         */
        private String payDate;
    }
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductOrder implements Serializable {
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
         * 产品面值；例子 1：100元；例子 2：5 折
         */
        private String price;
        /**
         * 权益产品销售价（单位：分）
         */
        private Long salePrice;
        /**
         * 权益产品原价;例子 1：100元；例子 2：5 折
         */
        private String originalPrice;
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
        /**
         * 已使用次数
         */
        private Integer usedTimes;
        /**
         * 可使用总次数
         */
        private Integer totalTimes;
        /**
         * 最近一次使用时间 yyyy-MM-dd HH:mm:ss
         */
        private String lastUseTime;
        /**
         * 生效状态：1-待生效、2-生效中、3-已失效
         */
        private Integer validStatus;
        /**
         * 过期时间 yyyy-MM-dd HH:mm:ss
         */
        private String expireTime;
        /**
         * 产品行权的 URL
         * 例子：http://www.json.cn/?（用户行权时，后面拼接 5.7.9 获取的 token），如 http://www.json.cn/?token=xxxx
         */
        private String exercise;
    }



}
