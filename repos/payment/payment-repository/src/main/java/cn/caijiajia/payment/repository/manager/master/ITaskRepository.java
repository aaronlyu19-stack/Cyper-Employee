package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.enums.TaskStatusEnum;
import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import cn.caijiajia.payment.domain.dto.account.TaskDo;

import java.util.List;

public interface ITaskRepository {

    int insert(TaskDo taskDo);

    int updateByPrimaryKeySelective(TaskDo taskDo);

    TaskDo getByUKTaskTypeNo(TaskTypeEnum taskTypeEnum, String taskNo);


    List<TaskDo> listByTaskTypeStatus(TaskTypeEnum taskTypeEnum, List<TaskStatusEnum> taskStatusList, String sort, String order);

}
