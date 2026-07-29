package cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstantPaySubmitInnerReq {

    @NotBlank(message = "merchantId 不能为空")
    @JSONField(name = "oid_partner")
    private String merchantId;

    @Builder.Default
    @NotBlank(message = "apiVersion 不能为空")
    @JSONField(name = "api_version")
    private String apiVersion = "1.0";

    /**
     * 签名
     */
    @JSONField(name = "sign")
    private String sign;

    @Builder.Default
    @NotBlank(message = "signType 不能为空")
    @JSONField(name = "sign_type")
    private String signType = "RSA";

    @NotBlank(message = "bizSerial 不能为空")
    @JSONField(name = "no_order")
    private String bizSerial;

    /**
     * 发起时间
     */
    @NotNull(message = "submitTime 不能为空")
    @JSONField(name = "dt_order", format = "yyyyMMddHHmmss")
    private Date submitTime;

    /**
     * 交易金额
     * 取值范围为 1分 ~ 9999999900分
     */
    @NotBlank(message = "submitAmount 不能为空")
    @JSONField(name = "money_order")
    private String orderAmount;

    /**
     * 收款方银行账号
     */
    @NotBlank(message = "cardNo 不能为空")
    @JSONField(name = "card_no")
    private String cardNo;

    /**
     * 收款方姓名
     */
    @NotBlank(message = "accountName 不能为空")
    @JSONField(name = "acct_name")
    private String accountName;

    /**
     * 订单描述，说明付款用途
     */
    @NotBlank(message = "description 不能为空")
    @JSONField(name = "info_order")
    private String description;

    /**
     * 对公对私标志
     * 0 - 对私
     * 1 - 对公
     */
    @NotBlank(message = "tradeFlag 不能为空")
    @JSONField(name = "flag_card")
    private String tradeFlag;

    /**
     * 收款备注。 传递至银行， 一般作为订单摘要展示。特殊字符会被过滤， 单个字符过滤的正则表达式为[^a-zA-Z0-9\\u4e00-\\u9fa5-_]
     */
    @NotBlank(message = "memo 不能为空")
    @JSONField(name = "memo")
    private String memo;

    /**
     * 银行编码
     */
    @JSONField(name = "bank_code")
    private String bankCode;

    /**
     * 开户行所在省市编码
     */
    @JSONField(name = "city_code")
    private String cityCode;

    /**
     * 开户支行名称
     */
    @JSONField(name = "brabank_name")
    private String branchBankName;

    /**
     * 接收异步通知的线上地址。连连支付支付平台在商户打款成功后通知商户服务端的地址。
     */
    @Builder.Default
    @NotBlank(message = "notifyUrl 不能为空")
    @JSONField(name = "notify_url")
    private String notifyUrl = "abcd";
}
