package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 检查是否需要绑卡请求
 *
 * @author 黄士民
 * @date 2025/1/18 15:37
 */
@Getter
@Setter
@Accessors(chain = true)
public class CheckBindCardReq extends BaseReq {


    private static final long serialVersionUID = -3478905199994081105L;
    /**
     * 授信流水号
     * cuid/channelCreditSerial有一个不能为空
     */
    private String channelCreditSerial;

    /**
     * 姓名
     */
    private String userName;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 银行卡号
     */
    @NotBlank(message = "银行卡号不能为空")
    private String bankCardNo;

    /**
     * 身份证号
     */
    private String identificationNo;

    /**
     * 绑卡场景
     * 还款绑卡时传
     */
    private BindCardScene bindScene;

    /**
     * 渠道借款流水号
     */
    private String channelLendSerial;
    /**
     * 还呗借款流水号
     */
    private String lendSerial;

    /**
     * 渠道借款试算流水号
     * 借款场景
     */
    private String channelLendTrialSerial;

    /**
     * 绑卡流水号
     */
    private String channelBindCardSerial;

    /**
     * 卡类型
     */
    private CardTypeEnum cardType;
}
