package cn.caijiajia.payment.domain.dto.account;

import cn.caijiajia.payment.common.enums.TaskStatusEnum;
import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Objects;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDo {

    private Long id;

    private String taskNo;

    private TaskTypeEnum taskType;

    private TaskStatusEnum taskStatus;

    private String taskName;

    private String taskDesc;

    private Date taskStartTime;

    private Date taskEndTime;

    private Long taskTotalCount;

    private String ext;

    private String ext2;

    private ExtJson extJson;

    private String createdBy;

    private String updatedBy;

    public TaskDo.ExtJson fetchExtend() {
        if (Objects.isNull(extJson)) {
            extJson = new TaskDo.ExtJson();
        }
        return extJson;
    }

    @Data
    public static class ExtJson {

        /**
         * 数据源
         */
        private String dataSource;

        /**
         * oss 桶名
         */
        private String bucketName;

        /**
         * 文件路径
         */
        private String filePath;

        /**
         * 交易日
         */
        private Date bizDate;

        /**
         * 账号id
         */
        private String accountId;

        /**
         * 执行次数
         */
        private int exeCount = 0;

    }

    /**
     * 账户数据同步类 taskNo 生成规则
     * accountId_merchDate(yyyy-MM-dd)
     *
     * @return
     */
    public static String buildAccountDataSyncTaskNo(String accountId, String transDateYMD) {
        return accountId + "_" + transDateYMD;
    }

    public static TaskDo createInitTask(String taskNo, TaskTypeEnum taskTypeEnum) {
        TaskDo taskDoRecord = new TaskDo();
        taskDoRecord.setTaskNo(taskNo);
        taskDoRecord.setTaskType(taskTypeEnum);
        taskDoRecord.setTaskStatus(TaskStatusEnum.INIT);
        taskDoRecord.setTaskName(taskTypeEnum.getDesc());
        taskDoRecord.setTaskDesc(taskTypeEnum.getDesc());
        return taskDoRecord;
    }
}
