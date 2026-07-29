package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 借款结果业务对象
 *
 * @author liuchenglong
 * @date 2025-02-28 15:07
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendResultBO {

    /**
     * 响应码
     */
    private Integer respCode;
    /**
     * 响应描述
     */
    private String respMsg;

    /**
     * 借款流水号
     */
    private String lendSerial;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单期数
     */
    private String stage;

    /**
     * 借款结果状态
     */
    private LendStatus lendStatus;

    /**
     * 借款审核状态
     */
    private AuditStatus auditStatus;

    /**
     * 借款金额
     */
    private Integer lendAmount;

    /**
     * 放款方
     */
    private String assetBank;
    /**
     * 放款产品
     */
    private String assetProductId;

    /**
     * 放款时间
     */
    private Long lentTime;
}
