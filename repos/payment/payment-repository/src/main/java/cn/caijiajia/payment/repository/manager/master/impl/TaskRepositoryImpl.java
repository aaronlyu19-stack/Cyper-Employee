package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.common.enums.TaskStatusEnum;
import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import cn.caijiajia.payment.domain.dto.account.TaskDo;
import cn.caijiajia.payment.repository.dto.Task;
import cn.caijiajia.payment.repository.dto.TaskExample;
import cn.caijiajia.payment.repository.manager.master.ITaskRepository;
import cn.caijiajia.payment.repository.master.TaskMapper;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Repository
public class TaskRepositoryImpl implements ITaskRepository {

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public int insert(TaskDo taskDo) {
        Args.notNull(taskDo, "taskDo");
        Args.notBlank(taskDo.getTaskNo(), "taskDo.getTaskNo");
        Args.notNull(taskDo.getTaskType(), "taskDo.getTaskType");

        Task task = mapToTask(taskDo);
        task.setId(null);

        return taskMapper.insertSelective(task);
    }

    @Override
    public int updateByPrimaryKeySelective(TaskDo taskDo) {
        Args.notNull(taskDo, "taskDo");
        Args.notNull(taskDo.getId(), "taskDo.getId");
        taskDo.setTaskNo(null);
        taskDo.setTaskType(null);

        Task task = mapToTask(taskDo);

        return taskMapper.updateByPrimaryKeySelective(task);
    }

    @Override
    public TaskDo getByUKTaskTypeNo(TaskTypeEnum taskType, String taskNo) {
        Args.notNull(taskType, "taskType");
        Args.notBlank(taskNo, "taskNo");

        TaskExample example = new TaskExample();
        example.createCriteria()
                .andTaskNoEqualTo(taskNo)
                .andTaskTypeEqualTo(taskType.getCode());

        List<Task> taskList = taskMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(taskList)) {
            return null;
        }

        Task task = taskList.get(0);
        return mapToTaskDo(task);
    }

    @Override
    public List<TaskDo> listByTaskTypeStatus(TaskTypeEnum taskTypeEnum, List<TaskStatusEnum> taskStatusList, String sort, String order) {
        Args.notNull(taskTypeEnum, "taskTypeEnum");
        Args.notEmpty(taskStatusList, "taskStatusList");
        if (StringUtils.isBlank(sort) || StringUtils.isBlank(order)){
            order = "asc";
            sort = "created_at";
        }

        List<String> taskStatusStrList = taskStatusList.stream().map(TaskStatusEnum::getCode).collect(Collectors.toList());
        TaskExample example = new TaskExample();
        example.setOrderByClause(sort + " " + order);
        example.createCriteria()
                .andTaskTypeEqualTo(taskTypeEnum.getCode())
                .andTaskStatusIn(taskStatusStrList);

        List<Task> taskList = taskMapper.selectByExample(example);

        List<TaskDo> taskDoList = Lists.newArrayList();
        if (!CollectionUtils.isEmpty(taskList)) {
            taskDoList = taskList.stream()
                    .map(this::mapToTaskDo)
                    .collect(Collectors.toList());
        }
        return taskDoList;
    }

    private TaskDo mapToTaskDo(Task task) {
        TaskDo taskDo = modelMapper.map(task, TaskDo.class);
        if (!StringUtils.isBlank(task.getExtJson())) {
            taskDo.setExtJson(JSONObject.parseObject(task.getExtJson(), TaskDo.ExtJson.class));
        }
        return taskDo;
    }

    private Task mapToTask(TaskDo taskDo) {
        Task task = modelMapper.map(taskDo, Task.class);
        task.setTaskStatus(taskDo.getTaskStatus().getCode());
        if (!Objects.isNull(taskDo.getExtJson())) {
            task.setExtJson(JSONObject.toJSONString(taskDo.getExtJson()));
        }
        return task;
    }

}
