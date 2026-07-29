
package cn.caijiajia.channelcore.service.bo.lend;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ContactInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.enums.Indicator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * @author zhangrong
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendParams {
    /** 还呗用户ID **/
    private String uid;
    /** 渠道用户ID **/
    private String cuid;
    /** 借款金额 **/
    private Integer principal;
    /** 借款期数 **/
    private Integer stage;
    /** 借款手机号 **/
    private String mobile;
    /** 还款卡 **/
    private String repayCardId;
    /** 放款卡 **/
    private String lendCardId;
    /** 交易账户类型 **/
    private String businessType;
    /** API渠道 **/
    private String channel;
    /** 借款用途 **/
    private String lendPurpose;
    /** 放款资方 **/
    private String bank;
    /** 放款资金包 **/
    private String assetId;
    /** 第三方借款请求流水号 **/
    private String serial;
    /** 还呗订单号 **/
    private String orderNo;
    /** 借款姓名 **/
    private String name;
    /** 借款时间 **/
    private Date lendAt;
    /** 借款内部序列号（每次提交都会生成UUID） **/
    private String innerSerial;
    /** 借款业务序列号
     * * 当用户提交借款确认会重新生成
     *  **/
    private String bizSerial;
    /** 扩展字段 **/
    private String extInfo;
    /** 借款扩展信息map **/
    private Map<String,Object> extendInfo;
    /** 借款业务BO **/
    private LendSubmitInBo lendReq;
    /** 渠道源请求Json **/
    private String originRequest;
    /** 优惠券ID **/
    private String couponId;
    /** 资方放款模式(断直连) **/
    private String fundLendMode;
    /**
     * 用户基本信息
     */
    private UserBaseInfoReq userBaseInfoBO;

    /**
     * 通话记录信息
     */
    private ContactInfoReq contactInfoBO;

    /**
     * 定位信息
     */
    private LBSInfoReq lbsInfoBO;

    /**
     * 身份证信息
     */
    private IdentificationInfoReq identificationInfoBO;

    private String loanLifeToken;

    /**
     * 权益流水
     */
    private String equityToken;

    /**
     * 权益产品code
     */
    private String productCode;

    /**
     * 权益code
     */
    private String equityCode;

    /**
     * 权益token
     */
    private String lendToken;

    /**
     * 渠道权益订单号
     */
    private String channelEquityOrderNo;

    /**
     * 是否可以走权益
     */
    private Indicator chooseEquityLend;

    /**
     * 借款路由流水号
     */
    private String routeBizSerial;
}