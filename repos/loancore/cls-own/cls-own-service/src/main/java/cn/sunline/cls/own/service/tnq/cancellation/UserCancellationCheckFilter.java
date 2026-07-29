package cn.sunline.cls.own.service.tnq.cancellation;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.api.tnq.proto.UserCancellationCheckReq;
import cn.sunline.cls.base.service.api.tnq.proto.UserCancellationCheckResp;
import cn.sunline.cls.base.service.api.tnq.proto.UserCancellationCheckResp.ActiveLoanDetail;
import cn.sunline.cls.base.service.api.tnq.proto.UserCancellationCheckResp.RebateLoan;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.rpc.common.txn.process.RPCHandler;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * desc:用户注销校验
 *
 * @author 1+7
 * @date 2025/9/11 2:07 PM
 */
public class UserCancellationCheckFilter extends AbstractProcessFilter<ClsTxnContext<UserCancellationCheckReq, UserCancellationCheckResp>> {
    public Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 默认serviceId
     */
    private final static String DEFAULT_SERVICE = "txnCommonHandler";
    /**
     * 借据查询
     */
    private final static String TNQ_BILL = "tnqBill";

    @Autowired
    private RPCHandler rpcHandler;

    @Override
    public ExecuteStatus process(ClsTxnContext<UserCancellationCheckReq, UserCancellationCheckResp> context) {
        UserCancellationCheckReq req = context.getReqInfo();
        // 调用tnqBill查询所有借据信息
        TNQBillResp tnqBillResp = getTnqBillResp(req.getUid());
        if (tnqBillResp == null || CollectionUtils.isEmpty(tnqBillResp.getLoanList())) {
            UserCancellationCheckResp resp = new UserCancellationCheckResp();
            resp.setCancelable(true);
            context.setRespInfo(resp);
            return ExecuteStatus.CONTINUE;
        }
        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        // 在贷订单
        resp.setActiveLoanDetails(getActiveLoans(tnqBillResp.getLoanList()));
        // 返现订单
        resp.setRebateLoans(getRebateLoans(tnqBillResp.getLoanList()));
        // 是否可注销
        resp.setCancelable(canUserCancel(resp));
        // 1、 获取req
        context.setRespInfo(resp);
        return ExecuteStatus.CONTINUE;
    }

    private TNQBillResp getTnqBillResp(String uid) {
        TNQBillReq tnqBillReq = new TNQBillReq();
        tnqBillReq.setUid(uid);
        tnqBillReq.setRange("T");
        return rpcHandler.handler(DEFAULT_SERVICE, TNQ_BILL, tnqBillReq, TNQBillResp.class);
    }

    private boolean canUserCancel(UserCancellationCheckResp resp) {
        return CollectionUtils.isEmpty(resp.getActiveLoanDetails()) && CollectionUtils.isEmpty(resp.getRebateLoans());
    }

    private List<RebateLoan> getRebateLoans(List<LoanInfoNewItem> loanList) {
        return loanList
            .stream()
            .filter(loanItem -> loanItem.getRepayRefundableAmt().compareTo(BigDecimal.ZERO) > 0 || loanItem.getRebateRefundableAmt().compareTo(BigDecimal.ZERO) > 0)
                .map(loanItem -> {
                    RebateLoan rebateLoan = new RebateLoan();
                    rebateLoan.setBillNo(loanItem.getBillNo());
                    rebateLoan.setLeftRebateAmt(loanItem.getTotalRefundableAmt().min(loanItem.getRepayRefundableAmt().add(loanItem.getRebateRefundableAmt())).intValue());
                    return rebateLoan;
                }).collect(Collectors.toList());
    }

    private List<ActiveLoanDetail> getActiveLoans(List<LoanInfoNewItem> loanList) {
        // 在贷订单
        return loanList
                .stream()
                .filter(loanItem -> Indicator.Y.name().equals(loanItem.getIsLending()))
                .map(loanItem -> {
                    ActiveLoanDetail activeLoanDetail = new ActiveLoanDetail();
                    activeLoanDetail.setBillNo(loanItem.getBillNo());
                    activeLoanDetail.setAssetId(loanItem.getAssetId());
                    activeLoanDetail.setUnpaidAmount(loanItem.getUnpaidAmt() != null ? loanItem.getUnpaidAmt().intValue() : 0);
                    return activeLoanDetail;
                }).collect(Collectors.toList());
    }

}
