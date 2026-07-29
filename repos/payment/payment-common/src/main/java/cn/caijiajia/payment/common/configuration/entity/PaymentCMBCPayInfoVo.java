package cn.caijiajia.payment.common.configuration.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentCMBCPayInfoVo {

    /**
     * 付款账号银行号
     */
    private String payBankNo;
    /**
     * 协议号
     */
    private String protocolsNo;
    /**
     * 业务类型编码
     */
    private String busType;
    /**
     * 业务种类编码
     */
    private String busClass;
    /**
     * 业务模式
     */
    private String busCod;
    /**
     * merchantId
     */
    private String merchantId;
    /**
     * 后一日打款截止时间
     */
    private String nextDayDeadline;

    //------ directPay ----------
    /**
     * 收款行行号
     */
    private String bankNo;
    /**
     * 请求接口，目前可选两个值：空 或者 directPay
     */
    private String api;

    /**
     * 查询接口
     */
    private String apiQuery;

    /**
     * 付方开户地区代码「仅直接支付使用」
     */
    private String debitBank;
    /**
     * 前置机登录名
     */
    private String lgnnam;
    /**
     * 付款账号
     */
    private String payAccountNo;
    /**
     * 收款人账号
     */
    private String accountNo;
    /**
     * 收款人户名
     */
    private String accountName;
    /**
     * 收方开户行
     */
    private String bankName;
    /**
     * 收方开户行地址
     */
    private String bankAddress;
    //------ directPay ----------

    // ----- payment支付限流 begin--------
    /**
     * 申请限流令牌key
     */
    private String applyRateLimitKey;

    /**
     * 查询限流令牌key
     */
    private String queryRateLimitKey;
    // ----- payment支付限流 end--------

}
