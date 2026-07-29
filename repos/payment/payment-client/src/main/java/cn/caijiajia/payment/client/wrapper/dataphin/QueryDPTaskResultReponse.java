package cn.caijiajia.payment.client.wrapper.dataphin;

import cn.caijiajia.payment.common.enums.DataphinTaskExecuteStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryDPTaskResultReponse {

    /**
     * 任务id
     */
    private String taskId;

    /**
     * 任务执行结果
     */
    private String executeResult;

    /**
     * 执行状态
     */
    private DataphinTaskExecuteStatusEnum dataphinTaskExecuteStatusEnum;

    /**
     * 错误描述
     */
    private String errorCode;

    /**
     * 错误描述
     */
    private String errorMsg;
}
