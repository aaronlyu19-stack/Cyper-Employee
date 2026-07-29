package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.dto.*;
import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanLogSyncTaskEntity;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * LoanLogSyncTask相关参数映射
 * </pre>
 * Created by Claude Code on 2025/12/16.
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class,
        imports = {LoanLogDTO.class, TermLogDTO.class, TermExtLogDTO.class})
public interface LoanLogSyncTaskMapper {

    LoanLogSyncTaskMapper INSTANCE = Mappers.getMapper(LoanLogSyncTaskMapper.class);

    /**
     * 借据日志同步任务领域对象转实体对象
     *
     * @param loanLogSyncTaskDO 借据日志同步任务领域对象
     * @return 实体对象
     */
    @Mapping(target = "loanLog", expression = "java(convertToString(loanLogSyncTaskDO.getLoanLog()))")
    @Mapping(target = "termLog", expression = "java(convertToString(loanLogSyncTaskDO.getTermLog()))")
    @Mapping(target = "termExtLog", expression = "java(convertToString(loanLogSyncTaskDO.getTermExtLog()))")
    LoanLogSyncTaskEntity convertToEntity(LoanLogSyncTaskDO loanLogSyncTaskDO);

    /**
     * 借据日志同步任务领域对象转实体对象-集合
     *
     * @param loanLogSyncTaskDOList 借据日志同步任务领域对象-集合
     * @return 实体对象-集合
     */
    List<LoanLogSyncTaskEntity> convertToEntity(List<LoanLogSyncTaskDO> loanLogSyncTaskDOList);

    /**
     * 借据日志同步任务实体对象转领域对象
     *
     * @param loanLogSyncTaskEntity 借据日志同步任务实体对象
     * @return 借据日志同步任务领域对象
     */
    @Mapping(target = "loanLog", expression = "java(convertToObject(loanLogSyncTaskEntity.getLoanLog(), LoanLogDTO.class))")
    @Mapping(target = "termLog", expression = "java(convertToList(loanLogSyncTaskEntity.getTermLog(), TermLogDTO.class))")
    @Mapping(target = "termExtLog", expression = "java(convertToList(loanLogSyncTaskEntity.getTermExtLog(), TermExtLogDTO.class))")
    LoanLogSyncTaskDO convertToDomain(LoanLogSyncTaskEntity loanLogSyncTaskEntity);

    /**
     * 借据日志同步任务实体对象转领域对象-集合
     *
     * @param loanLogSyncTaskEntityList 借据日志同步任务实体对象-集合
     * @return 借据日志同步任务领域对象-集合
     */
    List<LoanLogSyncTaskDO> convertToDomain(List<LoanLogSyncTaskEntity> loanLogSyncTaskEntityList);

    /**
     * 将对象转换为JSON字符串
     *
     * @param obj 对象
     * @return JSON字符串
     */
    @Named("convertToString")
    default String convertToString(Object obj) {
        if (obj == null) {
            return null;
        }
        return JSON.toJSONString(obj);
    }

    /**
     * 将JSON字符串转换为指定类型的对象
     *
     * @param json JSON字符串
     * @param clazz 目标类型
     * @param <T> 泛型类型
     * @return 指定类型的对象
     */
    @Named("convertToObject")
    default <T> T convertToObject(String json, Class<T> clazz) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        return JSON.parseObject(json, clazz);
    }

    /**
     * 将JSON字符串转换为指定类型的列表
     *
     * @param json JSON字符串
     * @param clazz 列表元素类型
     * @param <T> 泛型类型
     * @return 指定类型的列表
     */
    @Named("convertToList")
    default <T> List<T> convertToList(String json, Class<T> clazz) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        return JSON.parseArray(json, clazz);
    }
}
