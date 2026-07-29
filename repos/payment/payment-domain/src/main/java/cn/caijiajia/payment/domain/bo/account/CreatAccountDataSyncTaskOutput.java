package cn.caijiajia.payment.domain.bo.account;

import cn.caijiajia.payment.common.enums.TaskStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreatAccountDataSyncTaskOutput {

    /**
     * 任务状态
     */
    private TaskStatusEnum taskStatusEnum;

}
