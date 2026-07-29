package cn.caijiajia.customercenter.migration.registory;

import cn.caijiajia.customercenter.migration.customer.po.DataCompareResult;
import cn.caijiajia.customercenter.migration.enums.CompareResultEnum;
import cn.caijiajia.customercenter.migration.mapper.DataCompareResultMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 数据比对结果持久化操作
 *
 * @author 付晓飞
 * @date 2024/8/17 上午11:34
 */
@Repository
public class DataCompareResultRepo extends BaseRepository<DataCompareResult, DataCompareResultMapper> {

    /**
     * 获取待比对数据
     *
     * @param dataType   数据类型
     * @param dataNumber 数据数量
     * @return 待比对数据
     */
    public List<DataCompareResult> fetchToCompare(String dataType, int dataNumber) {
        Condition<DataCompareResult> condition = new Condition<>(DataCompareResult.class);
        // 比对不通过数据
        condition.and().andEqual(DataCompareResult::getCompareResult, CompareResultEnum.REJECTED.name());
        condition.and().andLessThan(DataCompareResult::getRetryTimes, 3);
        // 如果有带入数据类型，加入查询条件
        Optional.ofNullable(dataType).ifPresent(table -> condition.and().andEqual(DataCompareResult::getDataType, dataType + "_COMPARE"));
        Hints<DataCompareResult> hints = new Hints<>();
        hints.limit(dataNumber);
        return findAllByConditionHints(condition, hints);
    }


    public void updateCompareStatus(List<DataCompareResult> tasks, String compareResult) {
        DataCompareResult updateTask = new DataCompareResult();
        Optional.ofNullable(compareResult).ifPresent(updateTask::setCompareResult);
        updateTask.setUpdatedAt(new Date());
        List<Long> idList = tasks.stream().map(DataCompareResult::getId).collect(Collectors.toList());
        Condition<DataCompareResult> condition = new Condition<>(DataCompareResult.class);
        condition.and().andIn(DataCompareResult::getId, idList);
        update(updateTask, condition);
    }

    /**
     * 根据id查询需要手动处理的增量任务
     *
     * @param idList id集合
     * @return
     */
    public List<DataCompareResult> findTaskByIdList(List<Long> idList) {
        Condition<DataCompareResult> incrementCondition = new Condition<>(DataCompareResult.class);
        incrementCondition.and().andIn(DataCompareResult::getId, idList);
        return findAllByCondition(incrementCondition);
    }


    /**
     * 查询需要修复比对的数据
     *
     * @param dataType             数据类型
     * @param dataCompareResultIds 指定查询的主键id
     * @param dataNumber           如果没有指定主键id，则查询指定数量的数据
     * @return 需要修复比对的数据
     */
    public List<DataCompareResult> fetchToRepairAndCompare(String dataType, List<Integer> dataCompareResultIds, Integer dataNumber,Integer retryTimes) {
        Condition<DataCompareResult> condition = new Condition<>(DataCompareResult.class);
        // 比对不通过数据
        if(CollectionUtils.isEmpty(dataCompareResultIds)){
            condition.and().andEqual(DataCompareResult::getCompareResult, CompareResultEnum.REJECTED.name());
            condition.and().andLessThan(DataCompareResult::getRetryTimes, retryTimes);
        }
        // 如果有带入数据类型，加入查询条件
        Optional.ofNullable(dataType).ifPresent(table -> condition.and().andEqual(DataCompareResult::getDataType, dataType + "_COMPARE"));
        if (CollectionUtils.isNotEmpty(dataCompareResultIds)) {
            condition.and().andIn(DataCompareResult::getId, dataCompareResultIds);
            return findAllByCondition(condition);
        } else {
            Hints<DataCompareResult> hints = new Hints<>();
            hints.limit(dataNumber);
            return findAllByConditionHints(condition, hints);
        }
    }
}
