package cn.caijiajia.loancore.loancorebatch.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.cutday.AcctingBO;
import cn.caijiajia.loancore.component.bo.cutday.OutAccountBO;
import cn.caijiajia.loancore.component.bo.cutday.PenaltyBO;
import cn.caijiajia.loancore.component.bo.cutday.ShiftOverDueStageBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * 日切对象转换
 * @author zfl
 * @date 2025/5/31 18:31
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface CutDayContextConvert {

     CutDayContextConvert INSTANCE = Mappers.getMapper(CutDayContextConvert.class);


     /**
      * convertOutAccountBo
      *
      * @param cutDayContext cutDayContext
      * @param loanEventMappingConfig loanEventMappingConfig
      * @return OutAccountBO
      */
     OutAccountBO convertOutAccountBo(CutDayContext cutDayContext, LoanEventMappingConfig loanEventMappingConfig);

     /**
      * convertAcctingBO
      *
      * @param cutDayContext cutDayContext
      * @param loanEventMappingConfig loanEventMappingConfig
      * @return AcctingBO
      */
     @Mapping(target = "termExtDOList", expression = "java(cutDayContext == null ? null : cutDayContext.getTermExtDOList())")
     AcctingBO convertAcctingBO(CutDayContext cutDayContext, LoanEventMappingConfig loanEventMappingConfig);

     /**
      * convertPenaltyBO
      *
      * @param cutDayContext cutDayContext
      * @return PenaltyBO
      */
     @Mapping(target = "penaltyConfig", expression = "java(cutDayContext.getCutDayConfig().getPenaltyConfig())")
     PenaltyBO convertPenaltyBO(CutDayContext cutDayContext);

     /**
      * convertShiftOverDueStageBO
      *
      * @param cutDayContext cutDayContext
      * @return ShiftOverDueStageBO
      */
     ShiftOverDueStageBO convertShiftOverDueStageBO(CutDayContext cutDayContext);


}
