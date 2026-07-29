package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.sunline.cls.base.facility.context.RepayClsLoanInfo;
import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Req;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Resp;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 封装返回体方法
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/10
 */
public class RepayIncomeRespFilter extends AbstractProcessFilter<ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp>> {

    @Override
    public ExecuteStatus process(ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp> context) {
        RepayIncomeV2Req req = context.getReqInfo();

        List<ClsOrder> incomeOrders = context.getIncomeOrders();
        List<RepayClsLoanInfo> incomeLoanInfos = context.getIncomeLoanInfos();
        List<ClsStmt> incomeStmts = context.getIncomeStmts();

        RepayIncomeV2Resp repayIncomeV2Resp = new RepayIncomeV2Resp();
        repayIncomeV2Resp.setUid(req.getUid());
        repayIncomeV2Resp.setRepayAmount(req.getTotalAmount());
        repayIncomeV2Resp.setRepayStatus(RepayIncomeV2Resp.SUCCESS_REPAY_STATUS);
        repayIncomeV2Resp.setIncomeDate(context.getLoanInfo().getBizDate());
        int incomeAmt = incomeOrders.stream().mapToInt(clsOrder -> Optional.ofNullable(clsOrder.getDealAmt()).map(BigDecimal::intValue).orElse(0)).sum();
        repayIncomeV2Resp.setIncomeAmount(incomeAmt);

        if (CollectionUtils.isNotEmpty(incomeStmts)) {
            repayIncomeV2Resp.setSettleStmtList(incomeStmts.stream().filter(clsStmt -> RepayStatus.S.name().equals(clsStmt.getRepayStatus()))
                    .map(ClsStmt::getStmtNo).collect(Collectors.toList()));
        }
        if (CollectionUtils.isNotEmpty(incomeLoanInfos)) {
            List<ClsLoan> clsLoans = incomeLoanInfos.stream().map(RepayClsLoanInfo::getRepayClsLoan).distinct().collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(clsLoans)) {
                repayIncomeV2Resp.setSettleLoanList(clsLoans.stream().filter(clsLoan -> LoanStatus.S.equals(clsLoan.getLoanStatus()) || LoanStatus.A.equals(clsLoan.getLoanStatus()))
                        .map(ClsLoan::getBillNo).collect(Collectors.toList()));
            }
            List<ClsTerm> clsTerms = incomeLoanInfos.stream().map(RepayClsLoanInfo::getRepayClsTerms).flatMap(Collection::parallelStream).distinct().collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(clsTerms)) {
                repayIncomeV2Resp.setSettleTermList(clsTerms.stream().filter(clsTerm -> TermStatus.S.equals(clsTerm.getTermStatus()) || TermStatus.A.equals(clsTerm.getTermStatus()))
                        .map(ClsTerm::getTermId).collect(Collectors.toList()));
            }
        }

        repayIncomeV2Resp.setRespCode(RespCode.S_000.name());
        repayIncomeV2Resp.setRespDesc(RespCode.S_000.getDesc() + "[还款成功]");
        repayIncomeV2Resp.setSuccessInd(SuccessType.Y.name());
        context.setRespInfo(repayIncomeV2Resp);
        return ExecuteStatus.CONTINUE;
    }

}
