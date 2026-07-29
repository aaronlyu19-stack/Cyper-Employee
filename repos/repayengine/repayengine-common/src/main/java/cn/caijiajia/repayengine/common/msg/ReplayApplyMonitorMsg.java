package cn.caijiajia.repayengine.common.msg;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 申请还款状态神策监控消息
 *
 * @author zhangxin
 * @date 2019-03-27 14:58
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
public class ReplayApplyMonitorMsg {

    /**
     * 申请还款编号
     */
    private String replayApplyNo;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 还款类型,byStagePlan，byAmount
     */
    private String repayType;

    /**
     * 处理状态
     */
    private String repayStatus;

    /**
     * 还款方式
     */
    private String repayWay;

    /**
     * 处理时间
     */
    private Date time;

    /**
     * 耗时
     */
    private Long timeInterval;


}
