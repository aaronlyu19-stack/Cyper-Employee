package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 同步代扣协议
 *
 * @author 黄士民
 * @date 2025/2/11 20:02
 */
@Getter
@Setter
@Accessors(chain = true)
public class SyncCardAgreementNoReq extends BaseReq {

    private static final long serialVersionUID = 1613388097617909994L;
    /**
     * 绑卡流水号
     */
    @NotBlank(message = "绑卡流水号不能为空")
    private String channelBindCardSerial;

    /**
     * 授信流水号
     */
    private String channelCreditSerial;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空")
    private String userName;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 银行卡
     */
    @NotBlank(message = "银行卡不能为空")
    private String bankCardNo;

    /**
     * 身份证号
     */
    private String identificationNo;

    /**
     * 银行编码
     */
    private String bankNo;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 卡类型
     */
    private CardTypeEnum cardType;

    /**
     * 代扣协议号
     */
    @NotBlank(message = "协议号不能为空")
    private String contractNo;

    /**
     * 签约支付渠道
     */
    @NotBlank(message = "支付渠道")
    private String payChannel;

    /**
     * 所属商户号
     */
    private String merchId;
}
