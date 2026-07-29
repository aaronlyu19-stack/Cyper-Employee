package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.req.AccountOpenReq;
import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.account.AccountBO;
import cn.caijiajia.loancore.component.bo.account.AccountConfig;
import cn.caijiajia.loancore.function.bo.input.CalcStmtDate;
import cn.caijiajia.loancore.function.bo.rule.StmtMappingRepayDayRule;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.List;

/**
 * <pre>
 * 信贷账户相关参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/31
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface AccountBoMapper {

    AccountBoMapper INSTANCE = Mappers.getMapper(AccountBoMapper.class);

    /**
     * 信贷账户开户请求,转换成信贷账户业务对象
     *
     * @param req 信贷账户开户请求
     * @return 信贷账户业务对象
     */
    AccountBO convertAccountBO(AccountOpenReq req);

    /**
     * 计算账单日还款日参数转换
     *
     * @param accountConfig 信贷账户配置
     * @param businessDate  业务时间
     * @return 计算账单日还款日参数
     */
    @Mappings({
            @Mapping(target = "openAccountDate", source = "businessDate"),
            @Mapping(target = "stmtAccountDayRule.stmtRepayDayType", source = "accountConfig.stmtRepayDayType"),
            @Mapping(target = "stmtAccountDayRule.minusDays", source = "accountConfig.minusDays"),
            @Mapping(target = "stmtRepayDayRule.stmtMappingRepayDays", source = "accountConfig.stmtMappingRepayDays", qualifiedByName = "convertStmtMappingRepayDayRuleList"),
    })
    CalcStmtDate convertCalcStmtDate(AccountConfig accountConfig, LocalDate businessDate);

    /**
     * 账期制还款映射规则
     *
     * @param stmtMappingRepayDayRule
     * @return
     */
    StmtMappingRepayDayRule convertStmtMappingRepayDayRule(StmtMappingRepayDayRule stmtMappingRepayDayRule);

    /**
     * 账期制还款映射规则
     *
     * @param stmtMappingRepayDayRuleList
     * @return
     */
    @Named("convertStmtMappingRepayDayRuleList")
    List<StmtMappingRepayDayRule> convertStmtMappingRepayDayRuleList(List<StmtMappingRepayDayRule> stmtMappingRepayDayRuleList);
}
