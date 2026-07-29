package cn.caijiajia.hbloandeal.bo.vcode;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.user.common.constant.Meta;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 场景参数：
 * <br/>BIND_DEBIT_CARD: cardNo, mobile
 * <br/>SIGN_DEBIT_CARD: cardId, mobile
 * <br/>SWITCH_DEBIT_CARD: cardId, assetBank, assetProductId, defaultCard
 * <br/>LEND: cardId, assetBank, assetProductId, bizType
 * <br/>REPAY: cardId, assetBank, assetProductId, bizType
 *
 * @author liMingLiang
 * @date 2018/11/9
 */
@Setter
@Getter
public class VCodeSendInput {

    /**
     * 验证码发送场景
     * 包括新绑卡、切换卡、借款、还款、补签协议支付等场景
     */
    private VCodeSceneCode scene;

    @ApiModelProperty("验证码发送子场景,在scene下继续细分，用以给产品用做数据分析，统计策略等，由服务端分配，前端固定传入")
    private String subScene;

    /**
     * 储蓄卡ID
     */
    private String cardId;

    /**
     * 储蓄卡号
     */
    private String cardNo;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 放款方
     */
    private String assetBank;

    /**
     * 放款方产品
     */
    private String assetProductId;

    /**
     * 是否设置为默认卡
     */
    private boolean defaultCard;

    /**
     * 业务类型
     */
    private BizTypeCode bizType;

    /**
     * 验证码类型
     */
    private Meta.SmsType smsType;

    /**
     * 身份证号<br/>
     * 未认证用户绑卡时，客户端会传该字段
     */
    private String idNo;

    /**
     * 用户真实姓名<br/>
     * 未认证用户绑卡时，客户端会传该字段
     */
    private String userName;

    private String productType;

    private String loanLifeToken;

    private String uid;

    private Map<String, Object> vCodeExtraData;

    /**
     * 绑卡场景
     */
    private String process;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("借/还款环节操作金额")
    private Integer amount;

    private Boolean hasUsedEquity;

}
