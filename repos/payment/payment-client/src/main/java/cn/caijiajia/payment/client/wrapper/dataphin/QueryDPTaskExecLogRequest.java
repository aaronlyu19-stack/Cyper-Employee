package cn.caijiajia.payment.client.wrapper.dataphin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryDPTaskExecLogRequest {

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 任务id
     */
    private String taskId;

    /**
     * 日志偏移量
     */
    private Integer logOffset;

}

