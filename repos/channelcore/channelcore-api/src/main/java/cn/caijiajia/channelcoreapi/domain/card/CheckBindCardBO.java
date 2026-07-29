package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 兼容绑卡对象
 *
 * @author 黄士民
 * @date 2025/2/14 18:04
 */
@Getter
@Setter
@ToString
public class CheckBindCardBO extends BaseBO {

    /**
     * 渠道
     */
    private String channel;
    /**
     * 渠道用户id
     */
    private String cuid;

    /**
     * 用户id
     */
    private String uid;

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
     * 渠道借款试算流水号
     * 借款场景
     */
    private String channelLendTrialSerial;

    /**
     * 渠道借款流水号
     * 还款场景
     */
    private String channelLendSerial;
    /**
     * 还呗借款流水号
     */
    private String lendSerial;

    /**
     * 校验绑卡状态
     * Y: 需要绑卡
     * N: 不需要绑卡
     */
    private Indicator checkBindStatus;

    /**
     * 绑卡流水号
     */
    private String channelBindCardSerial;

    /**
     * 卡类型
     */
    private CardTypeEnum cardType;

}
