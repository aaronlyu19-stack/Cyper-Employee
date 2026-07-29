package cn.caijiajia.hbloandeal.msg;

import cn.caijiajia.tradecommon.tradecollection.bo.BaseCollectionMsg;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.util.Date;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.common.msg
 * @date:2020/10/15
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeCorrelationDataMsg extends BaseCollectionMsg {

    /**
     * 借款订单号
     */
    private String orderNo;

    /**
     * 还款订单号
     */
    private String repaymentOrderNo;

    /**
     * 还款账期
     */
    private String billCycle;

    /**
     * 借款2.0借款流水号
     */
    private String bizSerial;

    /**
     * 采集时间
     */
    private Date createdAt;

    /**
     * 信息采集traceid
     */
    @JSONField(name="traceid")
    private String traceId;

}
