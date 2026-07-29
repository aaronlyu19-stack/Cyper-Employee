package cn.caijiajia.payment.client.wrapper.dataphin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryDPTaskResultRequest {

    /**
     * 項目ID
     */
    private Long projectId;

    /**
     * 任务ID
     */
    private String taskId;

}
