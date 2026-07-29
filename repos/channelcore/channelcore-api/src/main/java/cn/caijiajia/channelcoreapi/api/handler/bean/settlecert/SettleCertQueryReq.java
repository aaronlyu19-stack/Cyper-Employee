package cn.caijiajia.channelcoreapi.api.handler.bean.settlecert;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 结清证明查询请求
 *
 * @author liuchenglong
 * @date 2025-09-01 11:31
 */
@Getter
@Setter
@Accessors(chain = true)
public class SettleCertQueryReq extends BaseReq {
    private static final long serialVersionUID = -7580149279475990118L;

    /**
     * 申请流水号
     */
    private String applySerial;

    /**
     * 借款流水号
     */
    private String channelLendSerial;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

}
