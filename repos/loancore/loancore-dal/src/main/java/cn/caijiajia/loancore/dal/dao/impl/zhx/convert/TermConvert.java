package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermPo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * term相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface TermConvert {

    TermConvert INSTANCE = Mappers.getMapper(TermConvert.class);

    /**
     * termPo 转 TermDO
     *
     * @param termPo 数据库对象
     * @return 领域对象
     */
    @Mapping(target = "unpaidLateFee", ignore = true)
    @Mapping(target = "unpaidComp", ignore = true)
    @Mapping(target = "totPen", ignore = true)
    @Mapping(target = "totLateFee", ignore = true)
    @Mapping(target = "totInt", ignore = true)
    @Mapping(target = "totComp", ignore = true)
//    @Mapping(target = "termDealType", ignore = true) TODO
    @Mapping(target = "schdTotalLateFee", ignore = true)
    @Mapping(target = "schdTotalComp", ignore = true)
    @Mapping(target = "schdPrin", ignore = true)
    @Mapping(target = "schdInt", ignore = true)
    @Mapping(target = "schdGuaranteeFee", ignore = true)
    @Mapping(target = "schdAmt", ignore = true)
    @Mapping(target = "penRate", ignore = true)
    @Mapping(target = "paidLateFee", ignore = true)
    @Mapping(target = "paidComp", ignore = true)
    @Mapping(target = "origSchdLateFee", ignore = true)
    @Mapping(target = "origSchdComp", ignore = true)
    @Mapping(target = "origLoanAmt", ignore = true)
    @Mapping(target = "loanRegId", ignore = true)
    @Mapping(target = "loanAcctNo", ignore = true)
    @Mapping(target = "lastAcctingAt", ignore = true)
    @Mapping(target = "intRate", ignore = true)
    @Mapping(target = "dueBal", ignore = true)
    @Mapping(target = "custId", ignore = true)
    @Mapping(target = "ctdPrin", ignore = true)
    @Mapping(target = "ctdPen", ignore = true)
    @Mapping(target = "ctdLateFee", ignore = true)
    @Mapping(target = "ctdInt", ignore = true)
    @Mapping(target = "ctdGuaranteeFee", ignore = true)
    @Mapping(target = "ctdComp", ignore = true)
    @Mapping(target = "compRate", ignore = true)
    @Mapping(target = "ageCd", ignore = true)
    @Mapping(target = "adjLateFee", ignore = true)
    @Mapping(target = "adjComp", ignore = true)
    @Mapping(target = "acruInt", ignore = true)
    @Mapping(target = "acruComp", ignore = true)
    @Mapping(target = "payFlag", source = "deductFlag")
    @Mapping(target = "fund", source = "bank")
    @Mapping(target = "paidOutDate",  expression = "java(termPo.getPaidOutTime() == null ? null : cn.caijiajia.loancore.common.util.DateUtil.toLocalDate(termPo.getPaidOutTime()))")
    TermDO convertTermDomain(ClsTermPo termPo);

    /**
     * termPo 转 TermDO
     *
     * @param termPoList 数据库对象
     * @return 领域对象
     */
    List<TermDO> convertTermDomainList(List<ClsTermPo> termPoList);


    /**
     * termDO 转 ClsTermPo
     *
     * @param termDO term领域对象
     * @return term数据库对象
     */
    @Mapping(target = "bank", source = "fund")
    @Mapping(target = "deductFlag", source = "payFlag")
    ClsTermPo convertTerm(TermDO termDO);

    /**
     * termDO 转 ClsTermPo
     *
     * @param termList term领域对象
     * @return term数据库对象
     */
    List<ClsTermPo> convertTermList(List<TermDO> termList);
}
