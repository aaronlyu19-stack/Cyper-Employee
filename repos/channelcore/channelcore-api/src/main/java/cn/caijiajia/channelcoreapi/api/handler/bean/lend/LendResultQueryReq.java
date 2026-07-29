package cn.caijiajia.channelcoreapi.api.handler.bean.lend;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 借款结果查询请求参数
 *
 * @author liuchenglong
 * @date 2025-02-14 16:34
 */
@Getter
@Setter
@Accessors(chain = true)
public class LendResultQueryReq extends BaseReq {

    private static final long serialVersionUID = -3335141465732190705L;
    /**
     * 渠道借款流水号
     */
    private String channelLendSerial;

    /**
     * 渠道订单号
     */
    private String channelLoanId;
    
    /**
     * 只查询本地借款记录
     */
    private boolean querLocalLendRecord = false;

    /**
     * 渠道权益订单号
     */
    private String channelEquityOrderNo;
    
}
