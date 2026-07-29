package cn.caijiajia.channelcoreapi.domain.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * lendengine 借款确认结果
 *
 * @author liuchenglong
 * @date 2025-02-25 19:56
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LeLendConfirmResultBO {

    /**
     * 资方
     */
    private String assetBank;
    /**
     * 资金包
     */
    private String assetProductId;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 借款结果类型，取值：COMMON, AUDITING, NONE
     */
    private String lendResultType;
    /**
     * 借款卡Id
     */
    private String lendCardId;
    /**
     * 审核状态
     */
    private String loanAuditStatus;
    /**
     * 风控审核拒绝原因
     */
    private String refuseReason;

    /**
     * 响应码
     */
    private Integer respCode;
    /**
     * 响应描述
     */
    private String respMsg;

    public boolean isSuccess() {
        return 200 == this.respCode;
    }

}
