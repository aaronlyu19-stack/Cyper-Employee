package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.paygw.BasePayGwRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 账户更新
 *
 * @author: wuqingwu
 * @create: 2025/08/27 15:13
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateAccountRequest extends BasePayGwRequest {

    /**
     * 请求流水号 商户编号（8位）+交易发起系统交易日期时间（14位）+交易发起方系统流水号（10位）
     */
    private String outBizSerial;

    /**
     * 商户号
     */
    private String merchantId;

    /**
     * 渠道账户号
     */
    private String channelAccountNo;

    /**
     * 渠道会员号
     */
    private String channelMemberNo;

    /**
     * 账户名称
     */
    private String accountName;



    // 原对公账户银行卡号
    private String oldCardNo;

    // 对公账户名称
    private String corporateAccountName;

    // 对公账户银行卡号
    private String corporateAccountCardNo;

    // 开户行名称
    private String bankName;

    // 开户行行号
    private String bankBranchCode;

}

