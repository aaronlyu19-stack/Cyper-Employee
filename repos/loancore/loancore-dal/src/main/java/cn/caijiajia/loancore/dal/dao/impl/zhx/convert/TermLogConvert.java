package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.TermLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermLogPo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * termLog相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface TermLogConvert {

    TermLogConvert INSTANCE = Mappers.getMapper(TermLogConvert.class);

    /**
     * termLogPo 转 TermLogDO
     *
     * @param termLogPo 数据库对象
     * @return 领域对象
     */
    TermLogDO convertTermLogDomain(ClsTermLogPo termLogPo);

    /**
     * termLogPo 转 TermLogDO
     *
     * @param termLogPoList 数据库对象
     * @return 领域对象
     */
    List<TermLogDO> convertTermLogDomainList(List<ClsTermLogPo> termLogPoList);

    /**
     * termLogDO 转 ClsTermLogPo
     *
     * @param termLogDO termLog领域对象
     * @return termLog数据库对象
     */
    ClsTermLogPo convertTermLog(TermLogDO termLogDO);

    /**
     * termLogDO 转 ClsTermLogPo
     *
     * @param termLogList termLog领域对象
     * @return termLog数据库对象
     */
    List<ClsTermLogPo> convertTermLogList(List<TermLogDO> termLogList);

    /**
     * 合并termLogPO
     *
     * @param source 源对象
     * @param target 目标对象
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "termId", ignore = true),
            @Mapping(target = "uid", ignore = true),
            @Mapping(target = "adjustId", ignore = true),
            @Mapping(target = "logId", ignore = true),
            @Mapping(target = "logUnionId", ignore = true),
    })
    void mergeTermLogPO(ClsTermLogPo source, @MappingTarget ClsTermLogPo target);
}
