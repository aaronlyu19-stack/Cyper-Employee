package cn.caijiajia.payment.repository.dto;

import cn.caijiajia.payment.domain.dto.SingContractProtocolInfo;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;
import java.util.List;

/**
 * @author yude
 */
@Data
@Table(name = "payment_contract_info")
@Accessors(chain = true)
public class PaymentContractInfo {

    /**
     * 主键ID
     */
    @Id
    private Long id;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 用户姓名
     */
    private String name;

    /**
     *卡号
     */
    private String cardNo;

    /**
     * 卡类型
     */
    private String cardType;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 证件类型
     */
    private String certificateType;

    /**
     * 证件号码
     */
    private String certificateNo;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 商户ID
     */
    private String merchId;

    /**
     * 协议号
     */
    private String contractNo;

    /**
     * 来源
     */
    private String source;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     *  更新时间
     */
    private Date updatedAt;

    /**
      * 结束时间
     */
    private Date finishAt;

    /**
     * 失效标识
     */
    private String needResignFlag;

    /**
     * 静默签约标识
     */
    private String silentSignFlag;

    /**
     * 拓展字段
     */
    private String extend;

    @Data
    public static class Extend {
        /**
         * 外部订单号
         */
        private String orderNo;
        /**
         * 外部交互流水号
         */
        private String thirdPartyMerchSerial;
        /**
         * 外部商户号
         */
        private String channelUserId;
        /**
         * 外部返回的交易序列号, 特殊点：协议签约交易中，此字段表示连连渠道对应的用户id(user_id)
         */
        private String thirdPartySerial;

        /**
         * 支付渠道返回的银联挂载协议信息
         */
        private List<SingContractProtocolInfo> singContractProtocolInfoList;
        /**
         * 拓展信息
         */
        private String extend;
    }
}