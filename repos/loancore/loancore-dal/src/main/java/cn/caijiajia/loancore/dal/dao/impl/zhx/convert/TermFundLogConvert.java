package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.TermFundLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermFundLogPo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * termFundLog相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface TermFundLogConvert {

    TermFundLogConvert INSTANCE = Mappers.getMapper(TermFundLogConvert.class);

    /**
     * termFundLogPo 转 TermFundLogDO
     *
     * @param termFundLogPo 数据库对象
     * @return 领域对象
     */
    @Mapping(source = "preActualPrin", target = "prePaidPrin")
    @Mapping(source = "preActualInt", target = "prePaidInt")
    @Mapping(source = "preActualPen", target = "prePaidPen")
    @Mapping(source = "postActualPrin", target = "postPaidPrin")
    @Mapping(source = "postActualInt", target = "postPaidInt")
    @Mapping(source = "postActualPen", target = "postPaidPen")
    @Mapping(source = "actualPrinAdjust", target = "paidPrinAdjust")
    @Mapping(source = "actualIntAdjust", target = "paidIntAdjust")
    @Mapping(source = "actualPenAdjust", target = "paidPenAdjust")
    TermFundLogDO convertTermFundLogDomain(ClsTermFundLogPo termFundLogPo);

    /**
     * termFundLogPo 转 TermFundLogDO
     *
     * @param termFundLogPoList 数据库对象
     * @return 领域对象
     */
    List<TermFundLogDO> convertTermFundLogDomainList(List<ClsTermFundLogPo> termFundLogPoList);

    /**
     * termFundLogDO 转 ClsTermFundLogPo
     *
     * @param termFundLogDO termFundLog领域对象
     * @return termFundLog数据库对象
     */
    @Mapping(target = "preActualPrin", source = "prePaidPrin")
    @Mapping(target = "preActualInt", source = "prePaidInt")
    @Mapping(target = "preActualPen", source = "prePaidPen")
    @Mapping(target = "postActualPrin", source = "postPaidPrin")
    @Mapping(target = "postActualInt", source = "postPaidInt")
    @Mapping(target = "postActualPen", source = "postPaidPen")
    @Mapping(target = "actualPrinAdjust", source = "paidPrinAdjust")
    @Mapping(target = "actualIntAdjust", source = "paidIntAdjust")
    @Mapping(target = "actualPenAdjust", source = "paidPenAdjust")
    ClsTermFundLogPo convertTermFundLog(TermFundLogDO termFundLogDO);

    /**
     * termFundLogDO 转 ClsTermFundLogPo
     *
     * @param termFundLogList termFundLog领域对象
     * @return termFundLog数据库对象
     */
    List<ClsTermFundLogPo> convertTermFundLogList(List<TermFundLogDO> termFundLogList);
}
