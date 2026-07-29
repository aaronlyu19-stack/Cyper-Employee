package cn.caijiajia.customercenter.operation.repository;

import cn.caijiajia.customercenter.operation.mapper.UserOperationLogMapper;
import cn.caijiajia.customercenter.operation.po.UserOperationLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import cn.sunline.common.StringUtils;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 功能描述：运营段操作日志表，信安要求
 *
 * @author 刘豪
 * @date 2024/7/1 15:50
 */
@Slf4j
@Repository
public class UserOperationLogRepository extends BaseRepository<UserOperationLog, UserOperationLogMapper> {

    public List<UserOperationLog> queryUserOperationLogDistinctUid(UserOperationLog userOperationLog) {
        Condition<UserOperationLog> condition = new Condition<>(UserOperationLog.class);
        if (StringUtils.isNotBlank(userOperationLog.getOperationBy())){
            condition.and().andEqual(UserOperationLog::getOperationBy, userOperationLog.getOperationBy());
        }
        if (StringUtils.isNotBlank(userOperationLog.getDataType())){
            condition.and().andEqual(UserOperationLog::getDataType, userOperationLog.getDataType());
        }
        if (StringUtils.isNotBlank(userOperationLog.getOperationType())){
            condition.and().andEqual(UserOperationLog::getOperationType, userOperationLog.getOperationType());
        }
        if (userOperationLog.getCreatedAt()!=null){
            condition.and().andGreaterThanEqual(UserOperationLog::getCreatedAt, userOperationLog.getCreatedAt());
        }
        List<UserOperationLog> list = this.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }
        //通过uid去重
        return list.stream().collect(Collectors.collectingAndThen(
                Collectors.toMap(
                        UserOperationLog::getUid, // 指定用于去重的字段
                        Function.identity(), // 使用对象本身作为值
                        (existing, replacement) -> existing // 选择第一个遇到的元素作为结果
                ),
                mappedValues -> new ArrayList<>(mappedValues.values()) // 将map的values转换回list
        ));
    }
}
