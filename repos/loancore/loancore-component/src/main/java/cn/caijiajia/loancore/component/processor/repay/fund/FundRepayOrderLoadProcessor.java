package cn.caijiajia.loancore.component.processor.repay.fund;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayDeductBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermFundQueryService;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.google.common.collect.Lists;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 资金加载还款订单
 * 根据入参订单号和分期号,加载明细
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Setter
@Component
public class FundRepayOrderLoadProcessor extends BaseRepayProcessor<RepayContext> {

    @Autowired
    private FundLoanQueryService fundLoanQueryService;
    @Autowired
    private TermFundQueryService termFundQueryService;

    @Override
    protected ExecuteStatus doProcess(RepayContext context) {
        final RepayBO repayBO = context.getRepayBO();
        final String uid = repayBO.getUid();
        final String repaySerialNo = repayBO.getRepaySerialNo();
        final List<RepayLoanBO> repayLoanBOList = repayBO.getRepayLoanList();
        if (repayBO.getInputAmount() == Indicator.Y) {
            ExceptionUtils.checkArgument(repayBO.getRepayAmount() != null && repayBO.getRepayAmount().compareTo(0) > 0, String.format("指定金额:%s, 还款金额必须大于0", repaySerialNo));
        }
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(repayLoanBOList), String.format("还款流水:%s, 还款明细不能为空", repaySerialNo));
        final List<String> billNoList = repayLoanBOList.stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        final List<String> termIdList = repayLoanBOList.stream().map(RepayLoanBO::getRepayTermList).flatMap(List::stream).map(RepayTermBO::getTermId).distinct().collect(Collectors.toList());
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(billNoList) && CollectionUtils.isNotEmpty(termIdList), String.format("还款流水:%s, 订单号和分期号不能为空", repaySerialNo));
        // 加载订单和分期
        final Map<String, LoanBO> loanMap = fundLoanQueryService.loadLoanMap(uid, billNoList);
        final Map<String, List<TermBO>> termMap = termFundQueryService.loadTermMap(uid, billNoList);
        // 还款参数校验
        RepayUtilService.repayCommonCheck(loanMap, termMap, repayBO);
        // 更新还款申请分期号
        this.setRepayTermNo(repayLoanBOList, termMap);
        // 深拷贝当前分期
        final Map<String, List<TermBO>> currentTermMap = LoanQueryMapper.INSTANCE.snapshotTermMap(termMap);
        // 试算场景构建扣款单-试算场景
        this.buildTrialDeductList(repayBO, currentTermMap);
        // 设置上下文对象
        context.setLoanMap(loanMap).setTermMap(termMap).setCurrentTermMap(currentTermMap);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 构建试算扣款单
     * 未传试算金额,则默认为总未还金额 * 10
     *
     * @param repayBO
     * @param currentTermMap
     */
    private void buildTrialDeductList(RepayBO repayBO, Map<String, List<TermBO>> currentTermMap) {
        if (!Indicator.isTrue(repayBO.getTrial())) {
            return;
        }
        Integer repayAmount = repayBO.getRepayAmount();
        //试算场景，没有指定金额，则用剩余未还*10构建还款单
        if (repayBO.getInputAmount() != Indicator.Y) {
            repayAmount = currentTermMap.values().stream().flatMap(Collection::stream).map(TermBO::getUnpaidAmount).reduce(Integer::sum).orElse(IntegerUtil.ZERO);
            repayAmount = IntegerUtil.multiply(repayAmount, IntegerUtil.TEN);
        }
        repayBO.setRepayAmount(repayAmount);
        RepayDeductBO repayDeductBO = new RepayDeductBO();
        repayDeductBO.setDeductBizSerialNo(SimpleUUIDUtils.generator());
        repayDeductBO.setDeductAmount(repayAmount);
        repayDeductBO.setLeftDeductAmount(repayAmount);
        repayDeductBO.setOrder(IntegerUtil.ONE);
        repayBO.setRepayDeductList(Lists.newArrayList(repayDeductBO));
    }

    /**
     * 更新还款申请分期号
     *
     * @param repayLoanBOList
     * @param termMap
     */
    private void setRepayTermNo(List<RepayLoanBO> repayLoanBOList, Map<String, List<TermBO>> termMap) {
        final List<TermBO> termBOList = termMap.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        final Map<String, TermBO> termIdMap = ClsCollectionUtil.toMap(termBOList, TermBO::getTermId);
        repayLoanBOList.stream().map(RepayLoanBO::getRepayTermList).flatMap(List::stream)
                .forEach(repayTermBO -> repayTermBO.setTermNo(termIdMap.get(repayTermBO.getTermId()).getTermNo()));
    }

}
