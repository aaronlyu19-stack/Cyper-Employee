package cn.caijiajia.loancore.component.processor.logincome.refunded;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanComponentType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.LoanComponentChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermComponentChangeBO;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 实退款事件LoanChangeBO构建Processor
 *
 * @author wangzhicheng
 **/
@Component
public class RefundedLoanChangeProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        context.setLoanChangeBO(buildLoanChangeBO(context));
        return ExecuteStatus.CONTINUE;
    }

    private LoanChangeBO buildLoanChangeBO(LogIncomeContext context) {
        LoanDO loanDO = context.getPreLoanDO();
        LoanLogDTO loanLog = context.getLoanLog();

        LoanChangeBO loanChangeBO = new LoanChangeBO();
        loanChangeBO.setBillNo(loanLog.getBillNo());
        loanChangeBO.setAssetId(loanLog.getAssetId());
        loanChangeBO.setChannel(loanLog.getChannel());
        loanChangeBO.setProductCd(loanLog.getProductCd());
        loanChangeBO.setPreCutDayExceedStatus(loanLog.getPreCutdayExceedStatus());
        loanChangeBO.setPostCutDayExceedStatus(loanLog.getPostCutdayExceedStatus());
        loanChangeBO.setLoanComponentChangeBOS(Collections.singletonList(buildLoanComponentChangeBO(loanDO, loanLog)));
        loanChangeBO.setTermChangeBOS(buildTermChangeBOList(context));
        return loanChangeBO;
    }

    /**
     * 构建分期维度已返现金额变更列表
     *
     * @param context 上下文
     * @return 分期变更列表
     */
    private List<TermChangeBO> buildTermChangeBOList(LogIncomeContext context) {
        List<TermLogDTO> termLogDTOS = context.getTermLog();
        List<TermExtDO> preTermExtDOList = context.getPreTermExtDOList();
        if (CollectionUtils.isEmpty(termLogDTOS)) {
            return Collections.emptyList();
        }
        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(preTermExtDOList, TermExtDO::getTermId);
        return termLogDTOS.stream()
                .map(termLog -> buildTermChangeBO(termLog, termExtDOMap.get(termLog.getTermId())))
                .collect(Collectors.toList());
    }

    /**
     * 构建单期已返现金额变更
     *
     * @param termLog      分期变更流水（后值来源）
     * @param preTermExtDO 当前分期扩展信息（前值来源）
     * @return 分期变更明细
     */
    private TermChangeBO buildTermChangeBO(TermLogDTO termLog, TermExtDO preTermExtDO) {
        List<TermComponentChangeBO> termComponentChangeBOS = new ArrayList<>();
        termComponentChangeBOS.add(buildRebatedComponentChange(TermComponentType.INTEREST,
                preTermExtDO, termLog.getPostRebatedInt()));

        return TermChangeBO.builder()
                .termNo(termLog.getTermNo())
                .termId(termLog.getTermId())
                .termComponentChangeBOS(termComponentChangeBOS)
                .build();
    }

    /**
     * 构建已返现成分变更
     *
     * @param componentType 成分类型
     * @param preTermExtDO  前值来源（当前分期扩展信息）
     * @param postVal       后值（来自termLog）
     * @return 分期成分变更明细
     */
    private TermComponentChangeBO buildRebatedComponentChange(TermComponentType componentType,
                                                              TermExtDO preTermExtDO,
                                                              Integer postVal) {
        Integer preVal = Optional.ofNullable(
                LoanAmtReflectionUtil.<Integer>getTermAmt(preTermExtDO, componentType, ComponentAmountType.REBATED)
        ).orElse(0);
        return TermComponentChangeBO.builder()
                .termComponentType(componentType)
                .componentAmountType(ComponentAmountType.REBATED)
                .amountBO(AmountBO.builder()
                        .preVal(preVal)
                        .postVal(Optional.ofNullable(postVal).orElse(0))
                        .build())
                .build();
    }

    /**
     * 实退款事件LoanComponentChangeBO构建
     *
     * @param loanDO 借据
     * @param postLoanLog 借据日志
     * @return LoanComponentChangeBO
     */
    private LoanComponentChangeBO buildLoanComponentChangeBO(LoanDO loanDO, LoanLogDTO postLoanLog){
        LoanComponentChangeBO loanComponentChangeBO = new LoanComponentChangeBO();
        loanComponentChangeBO.setComponentType(LoanComponentType.REFUNDED);
        loanComponentChangeBO.setAmountBO(
                AmountBO.builder()
                        .preVal(Optional.ofNullable(loanDO.getTotRefundAmt()).orElse(0))
                        .postVal(postLoanLog.getRefundedAmount().intValue())
                        .build()
        );
        return loanComponentChangeBO;
    }
}
