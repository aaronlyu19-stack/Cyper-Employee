package cn.caijiajia.loancore.component.service.loancode;

import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class LoanCodeServiceUtil {
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanCheckManager loanCheckManager;

    /**
     * 根据TC CODE更新订单信息
     *
     * @param loanCodeDOList    tc
     * @param loanCodeConfigMap tc配置
     * @param businessDate      业务时间
     * @param loanDOMap         订单
     * @param termDOMap         分期
     * @param rechargeRepayTime 回灌还款时间
     */
    public void updateLoanDataByLoanCode(List<LoanCodeDO> loanCodeDOList,
                                         Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                         LocalDate businessDate,
                                         Map<String, LoanDO> loanDOMap,
                                         Map<String, List<TermDO>> termDOMap,
                                         Date rechargeRepayTime) {
        List<LoanCodeDO> filterLoanCodes = loanCodeDOList.stream()
                .filter(loanCodeDO -> loanCodeDO.getBillNo() != null)
                .collect(Collectors.toList());
        Map<String, List<LoanCodeDO>> loanCodeByBill = filterLoanCodes.stream()
                .collect(Collectors.groupingBy(LoanCodeDO::getBillNo));
        filterLoanCodes.stream().map(LoanCodeDO::getBillNo).distinct().forEach(billNo -> {
            LoanDO loanDO = loanDOMap.get(billNo);
            List<TermDO> clsTermList = termDOMap.get(billNo);
            loanDO.setLastRepayDate(businessDate);
            LoanWithCode loanWithCode = LoanWithCode.builder()
                    .loanCodeDOS(loanCodeByBill.get(billNo))
                    .loanCodeConfigMap(loanCodeConfigMap)
                    .clsLoan(loanDO)
                    .clsTermList(clsTermList).build();
            loanCodeOperationService.updateLoanByLoanCode(loanWithCode);
            // 统计分期状态
            clsTermList.forEach(term -> termManager.statTerm(term, businessDate, rechargeRepayTime));
            // 统计订单
            loanManager.statLoan(loanDO, clsTermList);
            // 分期金额自平衡校验
            loanCheckManager.checkTermAmtList(clsTermList);
        });
    }

    /**
     * 构建订单变更信息
     *
     * @param preLoanBO       上期订单
     * @param loanBO          本期订单
     * @param preTermList     上期分期列表
     * @param postTermBoList  本期分期列表
     * @return 订单变更信息
     */
    public static LoanChangeBO buildLoanChangeBO(LoanBO preLoanBO, LoanBO loanBO, List<TermBO> preTermList, List<TermBO> postTermBoList) {
        // 构建分期变更映射（按termId匹配）
        Map<String, TermBO> preTermMap = preTermList.stream()
                .collect(Collectors.toMap(TermBO::getTermId, term -> term));

        // 构建每个分期的变更信息
        List<TermChangeBO> termChangeBOList = postTermBoList.stream()
                .map(postTermBo -> {
                    TermBO preTerm = preTermMap.get(postTermBo.getTermId());
                    if (preTerm == null) {
                        // 如果找不到上期分期，使用当前分期作为对比基准（新增分期场景）
                        preTerm = postTermBo;
                    }
                    return buildTermChangeBO(preTerm, postTermBo);
                })
                .collect(Collectors.toList());

        // 构建借据变更对象
        return LoanChangeBO.builder()
                .termChangeBOS(termChangeBOList)
                .billNo(loanBO.getBillNo())
                .mainBillNo(loanBO.getMainBillNo())
                .assetId(loanBO.getAssetId())
                .productCd(loanBO.getProductCd())
                .channel(loanBO.getChannel())
                .termNo(postTermBoList.isEmpty() ? null : postTermBoList.get(0).getTermNo())
                .preCutDayExceedStatus(preLoanBO.getCutOverDueStage())
                .postCutDayExceedStatus(loanBO.getCutOverDueStage())
                .build();
    }

    /**
     * 构建单个分期的变更信息
     *
     * @param preTerm    上期分期
     * @param postTermBo 本期分期
     * @return 分期变更信息
     */
    private static TermChangeBO buildTermChangeBO(TermBO preTerm, TermBO postTermBo) {
        // 构建期变更信息
        List<TermComponentChangeBO> termComponentChangeBOS = LoanAmtReflectionUtil.buildNewTermChangeBO(preTerm, postTermBo);

        return TermChangeBO.builder()
                .termNo(postTermBo.getTermNo())
                .billNo(postTermBo.getBillNo())
                .termId(postTermBo.getTermId())
                .termComponentChangeBOS(termComponentChangeBOS)
                .preOutAccountStatus(preTerm.getOutAccount())
                .postOutAccountStatus(postTermBo.getOutAccount())
                .preCompensatedStatus(preTerm.getCompensated())
                .postCompensatedStatus(postTermBo.getCompensated())
                .preBuybackStatus(preTerm.getBuyback())
                .postBuybackStatus(postTermBo.getBuyback())
                .preOwnedOrg(preTerm.getOwnedOrg())
                .postOwnedOrg(postTermBo.getOwnedOrg())
                .preDueLabel(preTerm.getDueLabel())
                .postDueLabel(postTermBo.getDueLabel())
                .preActualLabel(preTerm.getActualLabel())
                .postActualLabel(postTermBo.getActualLabel())
                .build();
    }

}
