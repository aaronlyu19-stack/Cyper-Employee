package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 绑卡记录
 *
 * @author 黄士民
 * @date 2025/1/18 18:44
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "bind_card_record")
public class BindCardRecord {

    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 绑卡请求流水号
     * 绑卡时渠道传，渠道未传自己生成
     * 借款时对应渠道借款流水号
     * 还款时对应渠道还款流水号
     */
    @Column(name = "request_serial")
    private String requestSerial;

    /**
     * 渠道
     */
    @Column(name = "channel")
    private String channel;

    /**
     * 渠道用户id
     */
    @Column(name = "cuid")
    private String cuid;

    /**
     * 还呗用户id
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 四要素-身份证号
     */
    @Column(name = "id_no")
    private String idNo;

    /**
     * 四要素-手机号
     */
    @Column(name = "mobile")
    private String mobile;

    /**
     * 四要素-姓名
     */
    @Column(name = "name")
    private String name;

    /**
     * 四要素-银行卡号
     */
    @Column(name = "bank_card_no")
    private String bankCardNo;

    /**
     * 卡ID
     * 无预绑卡时短信验证通过之后才有值
     * 有预绑卡时短信发送之前即有值
     */
    @Column(name = "card_id")
    private String cardId;

    /**
     * 绑卡场景
     * BIND_CARD：绑卡（正常发码验码）
     * BIND_CARD_SYNC：支付协议同步（不发码）
     * LEND：借款
     * REPAY：还款
     */
    @Column(name = "bind_card_scene")
    private BindCardScene bindCardScene;

    /**
     * 银行卡类型
     * DEBIT:借记卡
     * CREDIT:信用卡
     */
    @Column(name = "card_type")
    private CardTypeEnum cardType;

    /**
     * 绑卡申请状态
     * S：成功
     * F：失败
     */
    @Column(name = "bind_status")
    private BindCardStatus bindCardStatus;

    /**
     * 签约状态
     * Y：已签约
     * N：未签约
     */
    @Column(name = "sign_status")
    private SignStatus signStatus;

    /**
     * 签约资方
     */
    @Column(name = "asset_bank")
    private String assetBank;


    /**
     * 业务类型
     * API_ASSET（API重资产）
     * API_LIGHT（API轻资产）
     */
    @Column(name = "business_type")
    private ApiBusinessTypeEnum businessType;


    /**
     * 绑卡处理流水号
     * paymentengine返回，验证使用
     */
    @Column(name = "trans_serial")
    private String transSerial;

    /**
     * 短信发送方
     * VCODE：vocde发码
     * PAYMENT：支付通道发码
     */
    @Column(name = "sms_sender")
    private SmsSender smsSender;

    /**
     * 渠道借款流水号
     */
    @Column(name = "Channel_lend_serial")
    private String channelLendSerial;

    /**
     * 绑卡确认渠道还款订单号
     */
    @Column(name = "channel_repay_serial")
    private String channelRepaySerial;

    /**
     * 绑卡响应码
     */
    @Column(name = "code")
    private ResponseEnum code;

    /**
     * 绑卡响应信息
     */
    @Column(name = "message")
    private String message;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}
