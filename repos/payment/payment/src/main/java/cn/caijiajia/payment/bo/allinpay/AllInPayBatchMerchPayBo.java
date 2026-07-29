package cn.caijiajia.payment.bo.allinpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "BODY")
public class AllInPayBatchMerchPayBo {

    @XmlElement(name = "TRANS_SUM", required = true)
    private TransSum transSum;

    @XmlElement(name = "TRANS_DETAILS", required = true)
    private TransDetailBo transDetailBo;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType
    @XmlRootElement(name = "TRANS_SUM")
    public static class TransSum {

        /**
         * 业务代码
         */
        @XmlElement(name = "BUSINESS_CODE", required = true)
        private String businessCode;

        /**
         * 商户代码
         */
        @XmlElement(name = "MERCHANT_ID", required = true)
        private String merchantId;
        /**
         * 提交时间
         */
        @XmlElement(name = "SUBMIT_TIME", required = true)
        private String submitTime;
        /**
         * 总记录数
         */
        @XmlElement(name = "TOTAL_ITEM", required = true)
        private Integer totalItem;
        /**
         * 总金额
         */
        @XmlElement(name = "TOTAL_SUM", required = true)
        private Long totalSum;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType
    @XmlRootElement(name = "TRANS_DETAILS")
    public static class TransDetailBo {

        @XmlElement(name = "TRANS_DETAIL", required = true)
        public TransDetail transDetail;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType
    @XmlRootElement(name = "TRANS_DETAIL")
    public static class TransDetail {

        /**
         * 记录序号
         */
        @XmlElement(name = "SN", required = true)
        public String sn;

        /**
         * 用户编号
         */
        @XmlElement(name = "E_USER_CODE", required = true)
        public String userCode;

        /**
         * 银行代码
         */
        @XmlElement(name = "BANK_CODE", required = true)
        public String bankCode;

        /**
         * 账号
         */
        @XmlElement(name = "ACCOUNT_NO", required = true)
        public String accountNo;

        /**
         * 账号名
         */
        @XmlElement(name = "ACCOUNT_NAME", required = true)
        public String accountName;

        /**
         * 账号属性，0私人，1公司。不填时，默认为私人0。
         */
        @XmlElement(name = "ACCOUNT_PROP", required = true)
        public Integer accountProp;

        /**
         * 金额
         * 整数，单位分
         */
        @XmlElement(name = "AMOUNT", required = true)
        public Long amount;

        /**
         * 证件号
         */
        @XmlElement(name = "ID")
        public String id;

        /**
         * 交易附言
         */
        @XmlElement(name = "SUMMARY", required = true)
        public String summary;

        /**
         * 支付行号
         */
        @XmlElement(name = "UNION_BANK")
        public String unionBank;
    }
}
