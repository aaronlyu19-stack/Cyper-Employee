package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.req.CertificateSyncTaskCreateReq;
import cn.caijiajia.loancore.common.resp.CertificateQueryResp;
import cn.caijiajia.loancore.dal.dao.domain.CertificateRecordDO;
import cn.caijiajia.loancore.dal.dao.domain.CertificateSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CertificateRecordPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CertificateSyncTaskPo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 凭证记录对象转换器
 * <p>
 * 职责：负责凭证记录相关对象之间的转换，包括：
 * <ul>
 *     <li>领域对象 → 响应对象：用于查询凭证时返回给调用方</li>
 *     <li>持久化对象 ↔ 领域对象：用于数据库操作</li>
 *     <li>同步任务对象 → 凭证记录对象：用于将同步任务转换为凭证记录</li>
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
public interface CertificateConvert {

    /**
     * 转换器实例
     */
    CertificateConvert INSTANCE = Mappers.getMapper(CertificateConvert.class);

    /**
     * 将凭证记录领域对象转换为查询响应对象
     * <p>
     * 用于凭证查询接口返回数据时的对象转换
     *
     * @param certificateRecordDO 凭证记录领域对象
     * @return 凭证查询响应对象
     */
    CertificateQueryResp.Certificate convert(CertificateRecordDO certificateRecordDO);

    /**
     * 批量将凭证记录领域对象转换为查询响应对象列表
     *
     * @param certificateRecordDOList 凭证记录领域对象列表
     * @return 凭证查询响应对象列表
     */
    List<CertificateQueryResp.Certificate> convert(List<CertificateRecordDO> certificateRecordDOList);

    /**
     * 将凭证记录领域对象转换为持久化对象
     * <p>
     * 用于将业务层的 DO 转换为持久层的 PO 以进行数据库操作
     *
     * @param certificateRecordDO 凭证记录领域对象
     * @return 凭证记录持久化对象
     */
    CertificateRecordPo convertPO(CertificateRecordDO certificateRecordDO);

    /**
     * 批量将凭证记录领域对象转换为持久化对象列表
     *
     * @param certificateRecordDOList 凭证记录领域对象列表
     * @return 凭证记录持久化对象列表
     */
    List<CertificateRecordPo> convertPO(List<CertificateRecordDO> certificateRecordDOList);

    /**
     * 将凭证记录持久化对象转换为领域对象
     * <p>
     * 用于从数据库查询后将 PO 转换为业务层使用的 DO
     *
     * @param certificateRecordPo 凭证记录持久化对象
     * @return 凭证记录领域对象
     */
    CertificateRecordDO convertDO(CertificateRecordPo certificateRecordPo);

    /**
     * 批量将凭证记录持久化对象转换为领域对象列表
     *
     * @param certificateRecordPos 凭证记录持久化对象列表
     * @return 凭证记录领域对象列表
     */
    List<CertificateRecordDO> convertDO(List<CertificateRecordPo> certificateRecordPos);

    /**
     * 将凭证同步任务领域对象转换为凭证记录领域对象
     * <p>
     * 转换规则：
     * <ul>
     *     <li>忽略 id 字段：由数据库自动生成</li>
     *     <li>忽略 jpaVersion 字段：由 JPA 自动管理</li>
     *     <li>复制其他同名字段：如借据号、凭证信息等</li>
     * </ul>
     * <p>
     * 使用场景：凭证同步任务执行成功后，将任务数据转换为正式的凭证记录并持久化
     *
     * @param certificateSyncTaskDO 凭证同步任务领域对象
     * @return 凭证记录领域对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "jpaVersion", ignore = true)
    CertificateRecordDO convertDO(CertificateSyncTaskDO certificateSyncTaskDO);

}
