package cn.caijiajia.payment.domain.bo.account;

import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreatAccountDataSyncTaskInput {

    /**
     * 账户信息
     */
    private AccountInfoBo accountInfoBo;

    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 任务类型
     */
    private TaskTypeEnum taskTypeEnum;

    /**
     * 任务执行次数限制
     */
    private int taskExeCountLimit = 5;

    /**
     * 重新同步数据
     * true:重新同步数据
     */
    private boolean reSyncDataFlag = false;

    /**
     * 创建账户数据同步任务输入
     *
     * @param accountInfoBo 账户信息
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param taskTypeEnum 任务类型
     * @param reSyncDataFlag 重新同步数据
     * @return 创建账户数据同步任务输入
     */
    public static CreatAccountDataSyncTaskInput creatAccountDataSyncTaskInput(AccountInfoBo accountInfoBo, Date startTime, Date endTime, TaskTypeEnum taskTypeEnum, boolean reSyncDataFlag) {
        return CreatAccountDataSyncTaskInput.builder()
               .accountInfoBo(accountInfoBo)
               .startTime(startTime)
               .endTime(endTime)
               .taskTypeEnum(taskTypeEnum)
                .reSyncDataFlag(reSyncDataFlag)
               .build();
    }

}
