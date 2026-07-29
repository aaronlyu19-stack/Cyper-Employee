package cn.caijiajia.payment.domain.bo.common.bizflow;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 静默签约关键数据
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/7/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SilentSignKeyData {

    //用户姓名
    @NotBlank(message = "name 不能为空")
    private String name;

    //卡类型
    @NotBlank(message = "cardType 不能为空")
    private String cardType;

    //卡号
    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    //证件类型
    @NotBlank(message = "certificateType 不能为空")
    private String certificateType;

    //证件号
    @NotBlank(message = "certificateNo 不能为空")
    private String certificateNo;

    //手机号
    @NotBlank(message = "mobile 不能为空")
    private String mobile;

    //协议号
    private String contractNo;

    //申请单号
    @NotBlank(message = "orderNo 不能为空")
    private String orderNo;

    //商户id
    private String merchantId;

    // 银行编码
    private String bankCode;

    // 银行名称
    private String bankName;
}
