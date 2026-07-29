package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.req.CertificateSyncTaskCreateReq;
import cn.caijiajia.loancore.dal.dao.domain.CertificateSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CertificateSyncTaskPo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 凭证同步任务对象转换器
 * <p>
 * 职责：负责凭证同步任务相关对象之间的转换，包括：
 * <ul>
 *     <li>创建请求 → 领域对象：用于创建新的同步任务</li>
 *     <li>持久化对象 ↔ 领域对象：用于数据库操作</li>
 * </ul>
 * <p>
 * 基于 MapStruct 实现，自动生成转换实现代码，确保高性能和类型安全
 *
 * @author wangzhicheng
 * @since 2025-11-17
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CertificateSyncTaskConvert {

    /**
     * 转换器实例
     */
    CertificateSyncTaskConvert INSTANCE = Mappers.getMapper(CertificateSyncTaskConvert.class);

    /**
     * 将凭证同步任务创建请求项转换为领域对象
     * <p>
     * 转换规则：
     * <ul>
     *     <li>自动映射同名字段</li>
     *     <li>任务状态固定设置为 INIT（初始化状态）</li>
     * </ul>
     *
     * @param certificateSyncTaskItem 凭证同步任务创建请求项
     * @return 凭证同步任务领域对象，任务状态为 INIT
     */
    @Mapping(target = "taskStatus", constant = "INIT")
    CertificateSyncTaskDO convertDO(CertificateSyncTaskCreateReq.CertificateSyncTaskItem certificateSyncTaskItem);

    /**
     * 批量将凭证同步任务创建请求项转换为领域对象列表
     *
     * @param certificateSyncTaskItems 凭证同步任务创建请求项列表
     * @return 凭证同步任务领域对象列表
     */
    List<CertificateSyncTaskDO> convertItemToDO(List<CertificateSyncTaskCreateReq.CertificateSyncTaskItem> certificateSyncTaskItems);

    /**
     * 将凭证同步任务持久化对象转换为领域对象
     * <p>
     * 用于从数据库查询后将 PO 转换为业务层使用的 DO
     *
     * @param certificateSyncTaskPo 凭证同步任务持久化对象
     * @return 凭证同步任务领域对象
     */
    CertificateSyncTaskDO convertDO(CertificateSyncTaskPo certificateSyncTaskPo);

    /**
     * 批量将凭证同步任务持久化对象转换为领域对象列表
     *
     * @param certificateSyncTaskPoList 凭证同步任务持久化对象列表
     * @return 凭证同步任务领域对象列表
     */
    List<CertificateSyncTaskDO> convertDO(List<CertificateSyncTaskPo> certificateSyncTaskPoList);

    /**
     * 将凭证同步任务领域对象转换为持久化对象
     * <p>
     * 用于将业务层的 DO 转换为持久层的 PO 以进行数据库操作
     *
     * @param certificateSyncTaskDO 凭证同步任务领域对象
     * @return 凭证同步任务持久化对象
     */
    CertificateSyncTaskPo convertPO(CertificateSyncTaskDO certificateSyncTaskDO);

    /**
     * 批量将凭证同步任务领域对象转换为持久化对象列表
     *
     * @param certificateSyncTaskDOList 凭证同步任务领域对象列表
     * @return 凭证同步任务持久化对象列表
     */
    List<CertificateSyncTaskPo> convertPO(List<CertificateSyncTaskDO> certificateSyncTaskDOList);
}
