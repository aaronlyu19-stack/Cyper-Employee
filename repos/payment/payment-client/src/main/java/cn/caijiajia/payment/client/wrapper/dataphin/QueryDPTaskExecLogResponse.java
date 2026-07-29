package cn.caijiajia.payment.client.wrapper.dataphin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryDPTaskExecLogResponse {

    /**
     * 任务id
     */
    private String taskId;

    /**
     * 任务的执行状态
     */
    private String taskStatus;

    /**
     * 是否有下一条数据
     */
    private boolean hasNextLog;

    /**
     * 下一条日志的偏移量
     */
    private Integer nextLogOffset;

    /**
     * 日志内容
     */
    private String logContent;
}
