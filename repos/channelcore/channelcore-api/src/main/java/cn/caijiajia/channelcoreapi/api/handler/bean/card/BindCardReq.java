package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author 黄士民
 * @date 2025/1/18 15:37
 */
@Getter
@Setter
@Accessors(chain = true)
public class BindCardReq extends BaseReq {

    private static final long serialVersionUID = -6435500029452318927L;
    /**
     * 绑卡流水号
     */
    @NotBlank(message = "绑卡流水号不能为空")
    private String channelBindCardSerial;

    /**
     * 授信流水号
     * cuid/channelCreditSerial有一个不能为空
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
    @NotBlank(message = "手机号不能为空")
    private String mobile;

    /**
     * 银行卡号
     */
    @NotBlank(message = "银行卡号不能为空")
    private String bankCardNo;

    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    private String identificationNo;

    /**
     * 银行编号
     */
    private String bankNo;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 绑卡场景
     */
    private BindCardScene bindScene;

    /**
     * 渠道借款试算流水号
     * 借款场景可传，如果未传则查uid最近一条借款试算记录
     */
    private String channelLendTrialSerial;

    /**
     * 提交接口：还款场景 渠道借款流水号
     */
    private String channelLendSerial;

    /**
     * 卡类型
     */
    private CardTypeEnum cardType;

    /**
     * 根据渠道借款流水号查询用户信息
     */
    private Indicator findUserByChannelLendSerial = Indicator.N;
}
