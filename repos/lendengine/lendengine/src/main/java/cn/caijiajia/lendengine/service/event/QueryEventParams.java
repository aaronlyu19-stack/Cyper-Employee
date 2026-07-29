package cn.caijiajia.lendengine.service.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryEventParams {

    /**
     * 查询截止日期
     */
    Date deadlineHandleDate;

    /**
     * 上一次查询eventID
     */
    Long lastEventId;

    /**
     * 查询笔数
     */
    int count;

    /**
     * 最大失败次数
     */
    int maxEventHandleTimesOnFailed;

    /**
     * eventType
     */
    List<String> eventType;

    /**
     * 状态
     */
    List<String> statuses;

}
