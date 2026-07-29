package cn.caijiajia.lendengine.bo;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 准入策略执行监控日志
 *
 * @author 付晓飞
 * @date 2022/12/9 5:07 下午
 */
@Setter
@Getter
public class AdSparklingExecuteMonitorLog {

    /**
     * traceId
     */
    private String traceId;

    /**
     * uid
     */
    private String uid;

    /**
     * 流水号
     */
    private String bizSerial;

    /**
     * 准入输入资方数量
     */
    private int adInputFundSize;

    /**
     * 准入输出资方数量
     */
    private int adOutputFundSize;

    /**
     * 准入输入资方
     */
    private List<String> adInputFunds;

    /**
     * 准入输出资方数量
     */
    private List<String> adOutputFunds;

    /**
     * 请求时间
     */
    private Date requestTime;

    /**
     * 耗时(ms)
     */
    private long consumingMillisecond;

}
