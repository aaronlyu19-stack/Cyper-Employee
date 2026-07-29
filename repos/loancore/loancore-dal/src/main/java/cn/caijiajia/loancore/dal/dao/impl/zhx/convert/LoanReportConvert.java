package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanReportDo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanReportPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zfl
 * @date 2025/4/10 19:14
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanReportConvert {

    LoanReportConvert INSTANCE = Mappers.getMapper(LoanReportConvert.class);

    LoanReportDo convertLoanReportDo(LoanReportPo po);

    List<LoanReportDo> convertLoanReportDo(List<LoanReportPo> pos);

    LoanReportPo convertLoanReportPo(LoanReportDo reportDo);

    List<LoanReportPo> convertLoanReportPo(List<LoanReportDo> reportDo);

}
