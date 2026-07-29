package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import lombok.Data;
import org.joda.time.DateTime;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 授信结果同步job参数
 * @author wuxiaoxing
 * @date 2024/11/15 9:52
 */
@Data
public class CreditResultSyncParams {

    /**
     * 进件号
     */
    private List<String> lawIds;

    /**
     * 开始时间间隔
     */
    private Integer startTimeInterval;

    /**
     * 结束时间间隔
     */
    private Integer endTimeInterval;

    /**
     * 单次处理条数
     */
    private Integer limits = 100;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 获取开始时间
     * @return
     */
    public Date getStartTime() {
        return Objects.isNull(getStartTimeInterval()) ? null : new DateTime(new Date()).minusMinutes(getStartTimeInterval()).toDate();
    }

    /**
     *
     * @return
     */
    public Date getEndTime(){
        return Objects.isNull(getEndTimeInterval())? null :new DateTime(new Date()).minusMinutes(getEndTimeInterval()).toDate();
    }

}

