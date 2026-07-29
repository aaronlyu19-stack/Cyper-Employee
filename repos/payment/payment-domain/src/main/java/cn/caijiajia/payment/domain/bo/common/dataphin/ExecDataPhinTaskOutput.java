package cn.caijiajia.payment.domain.bo.common.dataphin;

import cn.caijiajia.payment.common.enums.DataphinTaskExecuteStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExecDataPhinTaskOutput {

    private String taskId;

    private String errorMsg;

    private DataphinTaskExecuteStatusEnum dataphinTaskExecuteStatusEnum;

    /**
     * 任务执行结果
     */
    private String result;

}
