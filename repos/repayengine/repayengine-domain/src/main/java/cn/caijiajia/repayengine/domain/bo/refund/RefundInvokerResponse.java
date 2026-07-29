package cn.caijiajia.repayengine.domain.bo.refund;


import cn.caijiajia.repayengine.common.enums.RefundStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Builder
@Getter
@Setter
public class RefundInvokerResponse {

    /**
     * 退款状态
     */
    private RefundStatus refundStatus;
    /**
     * 退款结果描述信息
     */
    private String refundDesc;
    /**
     * 返现成功时间
     */
    private Date refundTime;
}
