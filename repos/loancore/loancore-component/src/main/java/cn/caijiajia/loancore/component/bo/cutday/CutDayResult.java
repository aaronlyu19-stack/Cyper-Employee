package cn.caijiajia.loancore.component.bo.cutday;

import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.mapper.LoanMapper;
import cn.caijiajia.loancore.dal.dao.mapper.TermMapper;
import com.google.common.collect.Lists;
import lombok.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/10/25 11:34 AM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CutDayResult {

    private List<LoanCodeDO> loanCodeDOS = Lists.newArrayList();

    private LoanLogDO loanLogDO;

    private List<TermLogDO> termLogDOS = Lists.newArrayList();
    /**
     * ~ 子分期扩展log对象
     */
    private List<TermExtLogDO> termExtLogDOList = Lists.newArrayList();

    private List<SubLoanLogDO> subLoanLogDOS = Lists.newArrayList();

    private List<SubTermLogDO> subTermLogDOS = Lists.newArrayList();

    /**
     * ~ 子借据log对象类型转换 LoanLogDO转为LoanLogDO
     * @param subCutDayResult 日切返回对象
     */
    public void setSubLoanLogDOS(List<CutDayResult> subCutDayResult) {
        // ~ 子借据log对象类型转换 LoanLogDO转为LoanLogDO
        List<LoanLogDO> subLoanLogDos = subCutDayResult.stream().map(CutDayResult::getLoanLogDO).collect(Collectors.toList());
        this.subLoanLogDOS = LoanMapper.INSTANCE.convertSubLoanLogDOList(subLoanLogDos);
    }

    /**
     * ~ 子分期log对象类型转换 由TermLogDO转为SUbTermLogDO
     * @param subCutDayResult 日切返回值
     */
    public void setSubTermLogDOS(List<CutDayResult> subCutDayResult) {
        // ~ 子分期log对象类型转换 由TermLogDO转为SUbTermLogDO
        List<TermLogDO> subTermLogDOS = subCutDayResult.stream().flatMap(cutDayResult -> cutDayResult.getTermLogDOS().stream()).collect(Collectors.toList());
        this.subTermLogDOS = TermMapper.INSTANCE.convertSubTermLogDOList(subTermLogDOS);
    }

    /**
     * ~ 添加子tc
     * @param subCutDayResult 日切返回值
     * @param termDOList 分期列表
     * @param loanDO 借据对象
     */
    public void setLoanCodeDOS(List<CutDayResult> subCutDayResult,List<TermDO> termDOList,LoanDO loanDO) {
        // ~ 生成主tc
        Map<Integer, TermDO> termDoMap = termDOList
                .stream().collect(Collectors.toMap(TermDO::getTermNo, termDO -> termDO));
        List<LoanCodeDO> subLoanCodes = subCutDayResult.stream()
                .flatMap(cutDayResult -> cutDayResult.getLoanCodeDOS()
                        .stream().peek(c-> c.setLoanType(LoanTypeEnum.JOINT_LOAN_SUB.name()))
                ).collect(Collectors.toList());
        List<LoanCodeDO> mainLoanCodes = LoanCodeUtils.generateMainLoanCodeBySubLoanCodes(subLoanCodes, termDoMap,loanDO);

        this.loanCodeDOS.addAll(subLoanCodes);
        this.loanCodeDOS.addAll(mainLoanCodes);
    }


}
