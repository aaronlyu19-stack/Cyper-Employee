package cn.caijiajia.channelcore.difference.skzx.processor.job;

import lombok.Data;

/**
 * @author wuxiaoxing
 * @date 2023/6/7 14:36
 */
@Data
public class SkzxLendResultPushParam {
    private String status;
    private String startDay;
    private String endDay;
    private String pushDay;
    private String orderNo;
}
