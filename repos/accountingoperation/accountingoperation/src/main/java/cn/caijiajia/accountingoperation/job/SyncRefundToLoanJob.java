package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2020-04-23 11:01
 */
@Slf4j
@JobInfo
public class SyncRefundToLoanJob extends JobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClientProxy;

    @Override
    public JobResult execute(String externalData) {
        List <String> refundCompensateToLoanList = configs.getRefundCompensateToLoanList();
        if (CollectionUtils.isNotEmpty(refundCompensateToLoanList)) {
            List <String[]> lists = refundCompensateToLoanList.stream()
                    .map(e -> e.split(","))
                    .collect(Collectors.toList());
            lists.forEach(arr -> {
                RefundIncomeReq incomeReq = new RefundIncomeReq();
                incomeReq.setOrderNo(arr[1]);
                incomeReq.setRequestSerial(arr[0]);
                incomeReq.setRefundAmount(Integer.valueOf(arr[2]));
                incomeReq.setRequestType(RefundIncomeReq.RequestEnum.REFUNDED_COMPENSATE);
                try {
                    loanOrderFeignClientProxy.orderRefundIncome(incomeReq);
                } catch (Exception e1) {
                    throw new CjjClientException(12001, "补偿退款同步loan记账失败：" + Arrays.toString(arr));
                }
            });

        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
