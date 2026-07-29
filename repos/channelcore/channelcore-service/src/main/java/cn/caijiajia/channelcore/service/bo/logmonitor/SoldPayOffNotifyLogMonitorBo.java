package cn.caijiajia.channelcore.service.bo.logmonitor;

import lombok.Data;

/**
 * 出让结清通知监控
 * @author wuxiaoxing
 * @date 2024/12/14 20:57
 */
@Data
public class SoldPayOffNotifyLogMonitorBo extends LogMonitorBaseBo {

    /**
     * 订单号
     */
    private String orderNo;
}
