package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import cn.caijiajia.channelcoreapi.constants.card.SmsSender;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


/**
 * <pre>
 * 绑卡业务对象(整个业务流程的bo)
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class BindCardBO extends BaseBO {

    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
    private String channel;
    /**
     * 渠道用户id
     */
    private String cuid;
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
     * 是不是查询客户中心补充卡数据
     */
    private Indicator queryCustomer;
    /**
     * 是不是查询卡信息补充卡数据
     */
    private Indicator queryCard;
    /**
     * 绑卡场景
     */
    @NotNull(message = "绑卡场景不能为空")
    private BindCardScene bindScene;
    /**
     * 绑定资方
     */
    private String assetBank;
    /**
     * 绑定资方
     */
    private String assetId;
    /**
     * API_ASSET（API重资产）
     * API_LIGHT（API轻资产）
     */
    private ApiBusinessTypeEnum businessType;
    /**
     * 提交接口：借款场景可传，如果未传则查uid最近一条借款试算记录
     */
    private String channelLendTrialSerial;
    /**
     * 提交接口：还款场景 渠道借款流水号
     */
    private String channelLendSerial;
    /**
     * 客户uid
     */
    private String uid;
    /**
     * 卡类型
     */
    private CardTypeEnum cardType;
    /**
     * 协议号
     */
    private String contractNo;
    /**
     * 签约支付通道
     */
    private String payChannel;
    /**
     * 所属商户号
     */
    private String merchId;
    /**
     * 是否协议号共享
     */
    private Indicator cardDataSync;
    /**
     * 状态 参考 TransStatus
     */
    private String transStatus;
    /**
     * 短信发送方
     */
    private SmsSender smsSender;

    // === 返回字段 ===
    /**
     * 绑卡状态
     */
    private BindCardStatus bindStatus;
    /**
     * 绑卡短信流水号
     */
    private String transSerial;

}
