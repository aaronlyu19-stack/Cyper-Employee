package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 交易信息
 * 非 FullParam 结尾字段为上游系统传入原始信息
 * FullParam 结尾字段为 payment 填充参数
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransInfoBo {

    /**
     * 区分主动代扣 还是 批扣
     */
    private AsyncFlag asyncFlag;

    private String bizSerial;

    private String bizCode;

    private Integer amount;

    // todo: 分账后续统一使用此字段
    /**
     * 多方分账，分账商户号和金额为必传字段
     * <p>
     * 分账金额,非必填，按分账配置的顺序传，
     * * 如配置了有A、B两个账户，代扣金额为100，A账户分账40，B账户分账30，则对应的顺序[40,30]，剩余的金额到主账户
     */
    private List<MulShareInfo> mulShareInfoList;

    /**
     * 交易渠道来源
     */
    private String transactionChannelSource;

    /**
     * payment_trans 交易编号
     */
    private String paymentTransOrderNoFullParam;

    /**
     * 和支付渠道交互流水号，流程过程中组装的参数
     */
    private String merchSerialFullParam;

    /**
     * 需要代签时需要构建此参数
     */
    private String signMerchSerialFullParam;

    /**
     * 支付渠道实际分账信息
     */
    private List<MulShareInfo> payChannelMulShareInfoList;

    /**
     * 交易创建时间，trans_log.created_at
     */
    private Date createdAt;

    private Date thirdPartyPayTime;

    /**
     * 外部指定要使用的渠道
     */
    private ThirdPartyChannel designatedChannelEnum;

    /**
     * 外部指定渠道列表
     */
    private List<cn.caijiajia.payment.common.constant.ThirdPartyChannel> designatedChannelList;

    private JSONObject extend;

    /**
     * 还款生命周期,埋点使用,业务场景：神灯借款环节动态流程视图
     */
    private String lifeToken;

    /**
     * 还款场景，主动，人工，批扣
     */
    private String repayScene;

    /**
     * 当前渠道协议支付对应签约id
     */
    private String signContractOrderNoFullParam;

    /**
     * 交易主体来源
     */
    private EntityTypeEnum entityTypeEnum;

    /**
     * 订单号 用于苏商微信支付
     */
    private String orderNo;
}
