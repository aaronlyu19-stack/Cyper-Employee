package cn.caijiajia.channelcore.entity.webvo.defaults.Lend;

import lombok.Data;
import org.joda.time.DateTime;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 17:21
 */
@Data
public class ResultHandleJobParams {
    private List<String> orderNos;
    private Integer startTimeInterval;
    private Integer endTimeInterval;
    private Integer limits = 100;
    private String channel;
    private String status;

    public Date getStartTime() {
        return Objects.isNull(getStartTimeInterval()) ? null : new DateTime(new Date()).minusMinutes(getStartTimeInterval()).toDate();
    }

    public Date getEndTime(){
        return Objects.isNull(getEndTimeInterval())? null :new DateTime(new Date()).minusMinutes(getEndTimeInterval()).toDate();
    }
}
