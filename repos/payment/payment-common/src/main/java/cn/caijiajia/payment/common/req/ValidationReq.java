package cn.caijiajia.payment.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author LiLinZhi
 * @date 2017-11-22 下午7:53
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ValidationReq {

    /**
     * uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 业务编码，取值请咨询业务同事
     */
    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    /**
     * 银行卡号
     */
    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    /**
     * 卡类型
     * <p>
     * CREDIT, DEBIT
     */
    @NotBlank(message = "cardType 不能为空")
    private String cardType;

    /**
     * 身份证号
     */
    @NotBlank(message = "certificateNo 不能为空")
    private String certificateNo;

    private String certificateType;

    /**
     * 真实姓名
     */
    @NotBlank(message = "name 不能为空")
    private String name;

    /**
     * 手机号
     */
    private String mobile;

    private String verfCode;

    /**
     * 请求标识，用于选取特定的支付渠道
     * AUDIT：风控特殊需求，需要进行信用卡四要素验证，但是成本较高，故仅风控选择此种验卡渠道。
     */
    private String requestFlag;

}
