package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.bo.recreate.RecreateConfigBo;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.order.rebuild.ReCreateOrderHoldStatusEnum;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2020/03/11 10:17
 */

@Slf4j
@Service
public class LoanTryHoldOnProcess extends  RecreatePipelineProcess {
    @Autowired
    private Configs configs;

    @Autowired
    private LoanTryOrderProcess loanTryOrderProcess;

    @Autowired
    private CheckAccountBalanceProcess checkAccountBalanceProcess;

    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter, RecreateTicket recreateTicket, RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder loanTryHoldOnProcess start");
        //配置决定是重试try，还是调整额度
        RecreateConfigBo recreateConfigBo = configs.getRecreateConfigBo();
        if(recreateConfigBo !=null && !MapUtils.isEmpty(recreateConfigBo.getFailRetryOrders())){
            String holdOnKey = snapshot.getDockingOrderNo() +"_" + processParameter.getOrder();
            if(ReCreateOrderHoldStatusEnum.RETRY.name().equals(recreateConfigBo.getFailRetryOrders().get(holdOnKey))){
                return nextProcess(loanTryOrderProcess, snapshot.getOrderSnapshotNo());
            }
            else if(ReCreateOrderHoldStatusEnum.CHECK.name().equals(recreateConfigBo.getFailRetryOrders().get(holdOnKey))){
                //调账，重试
                return nextProcess(checkAccountBalanceProcess, snapshot.getOrderSnapshotNo());
            }
        }
        return pauseCurrent(processParameter);
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket, RecreateOrderSnapshot snapshot, Exception ex) {
        log.info("recreateOrder loanTryHoldOnProcess异常:", ex);
        return pauseCurrent(processParameter);
    }
}
