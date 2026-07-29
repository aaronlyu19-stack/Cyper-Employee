package cn.caijiajia.payment.client.wrapper.dataphin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CloseDPTaskRequest {

    /**
     * 项目id
     */
    private Long projectId;

    /**
     * 任务id
     */
    private String taskId;
}
