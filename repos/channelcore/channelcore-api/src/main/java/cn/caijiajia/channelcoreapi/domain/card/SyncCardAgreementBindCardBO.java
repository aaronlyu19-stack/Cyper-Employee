package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 同步绑卡代扣协议业务BO
 *
 * @author 黄士民
 * @date 2025/2/18 21:32
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SyncCardAgreementBindCardBO {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道用户id
     */
    private String cuid;

    /**
     * 还呗uid
     */
    private String uid;

    /**
     * 绑卡流水号
     */
    private String channelBindCardSerial;

    /**
     * 授信流水号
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
     * 银行卡
     */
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
     * 绑卡场景
     */
    private BindCardScene bindCardScene;

    /**
     * 代扣协议号
     */
    private String contractNo;

    /**
     * 签约支付渠道
     */
    private String payChannel;

    /**
     * 所属商户号
     */
    private String merchId;

    /**
     * 还呗响应码
     */
    private Integer hbCode;

    /**
     * 返回描述
     */
    private String message;

    /**
     * 绑卡响应码
     */
    private int bindResultCode;

    /**
     * 绑卡响应信息
     */
    private String bindResultMsg;

    /**
     * 绑卡状态
     */
    private BindCardStatus bindStatus;

    /**
     * 签约状态
     */
    private SignStatus signStatus;

    /**
     * 银行卡ID
     */
    private String cardId;
}
