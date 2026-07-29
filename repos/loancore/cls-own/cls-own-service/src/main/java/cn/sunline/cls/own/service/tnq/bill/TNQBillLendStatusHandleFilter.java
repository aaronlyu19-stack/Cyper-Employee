package cn.sunline.cls.own.service.tnq.bill;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.sunline.cls.base.facility.converter.LendStatusConverter;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;


/**
 * 借据查询接口
 * Part1 校验数据
 *
 * @author chenpengyu 13526652680
 * 2017年4月18日 下午8:07:13
 */
public class TNQBillLendStatusHandleFilter extends AbstractProcessFilter<ClsTxnContext<TNQBillReq, TNQBillResp>> {
    public Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public ExecuteStatus process(ClsTxnContext<TNQBillReq, TNQBillResp> context) {

        TNQBillReq req = context.getReqInfo();
        TNQBillResp resp = context.getRespInfo();
        List<String> lendStatus = req.getLendStatus();
        List<String> statuses = req.getStatuses();

        // 过滤核心订单状态
        if (needFilterStatus(lendStatus, resp)) {
            List<LoanInfoNewItem> loanList = resp.getLoanList();
            List<LoanInfoNewItem> loanInfoNewItems = loanList.stream()
                    // 过滤订单状态
                    .filter(loan -> statuses.contains(loan.getLoanStatus()) ||
                            lendStatus.contains(LendStatusConverter.loanCoreLoanStatus2orderStatus(loan.getLoanStatus(), loan.getBusinessType(), loan.getOrderRespDesc(), loan.getProcessTagType())))
                    .collect(Collectors.toList());
            resp.setLoanList(loanInfoNewItems);
        }

        // 转换核心状态
        if (resp != null && CollectionUtils.isNotEmpty(resp.getLoanList())) {
            List<LoanInfoNewItem> loanList = resp.getLoanList();
            for (LoanInfoNewItem loan : loanList) {
                loan.setLendStatus(LendStatusConverter.loanCoreLoanStatus2orderStatus(loan.getLoanStatus(), loan.getBusinessType(), loan.getOrderRespDesc(), loan.getProcessTagType()));
            }
        }

        return ExecuteStatus.CONTINUE;
    }

    /**
     * 核销状态需要单独通过标签过滤
     *
     * @param lendStatus
     * @param resp
     * @return
     */
    private boolean needFilterStatus(List<String> lendStatus, TNQBillResp resp) {
        return CollectionUtils.isNotEmpty(lendStatus) && lendStatus.contains(StageOrderStatus.WRITE_OFF.name()) && resp != null && CollectionUtils.isNotEmpty(resp.getLoanList());
    }

}
