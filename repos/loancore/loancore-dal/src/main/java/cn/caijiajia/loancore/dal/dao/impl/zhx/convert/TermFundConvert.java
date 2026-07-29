package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermFundPo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * termFund相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface TermFundConvert {

    TermFundConvert INSTANCE = Mappers.getMapper(TermFundConvert.class);

    /**
     * termFundPo 转 TermFundDO
     *
     * @param termFundPo 数据库对象
     * @return 领域对象
     */
    @Mapping(target = "payFlag", source = "deductFlag")
    @Mapping(target = "fund", source = "bank")
    @Mapping(target = "paidPrin", source = "actualPrin")
    @Mapping(target = "paidInt", source = "actualInt")
    @Mapping(target = "paidPen", source = "actualPen")
    TermFundDO convertTermFundDomain(ClsTermFundPo termFundPo);

    /**
     * termFundPo 转 TermFundDO
     *
     * @param termFundPoList 数据库对象
     * @return 领域对象
     */
    List<TermFundDO> convertTermFundDomainList(List<ClsTermFundPo> termFundPoList);


    /**
     * termFundDO 转 ClsTermFundPo
     *
     * @param termFundDO termFund领域对象
     * @return termFund数据库对象
     */
    @Mapping(target = "deductFlag", source = "payFlag")
    @Mapping(target = "bank", source = "fund")
    @Mapping(target = "actualPrin", source = "paidPrin")
    @Mapping(target = "actualInt", source = "paidInt")
    @Mapping(target = "actualPen", source = "paidPen")
    ClsTermFundPo convertTermFund(TermFundDO termFundDO);

    /**
     * termFundDO 转 ClsTermFundPo
     *
     * @param termFundList termFund领域对象
     * @return termFund数据库对象
     */
    List<ClsTermFundPo> convertTermFundList(List<TermFundDO> termFundList);
}
