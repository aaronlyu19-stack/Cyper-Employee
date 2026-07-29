package cn.caijiajia.hbloandeal.service.lend;

import cn.caijiajia.hbloandeal.bo.LendStepMsg;
import cn.caijiajia.hbloandeal.domain.PendingLendRequest;
import cn.caijiajia.hbloandeal.lend.req.ConfirmLendReq;
import cn.caijiajia.hbloandeal.lend.req.PreLendReq;
import cn.caijiajia.hbloandeal.lend.req.TrialSchemeReq;
import cn.caijiajia.hbloandeal.lend.resp.ConfirmLendResp;
import cn.caijiajia.hbloandeal.lend.resp.PreLendResp;
import cn.caijiajia.hbloandeal.lend.resp.TrialSchemeResp;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import cn.caijiajia.hbloandeal.producer.LendStepMsgProducer;
import cn.caijiajia.lendengine.common.resp.LendApplyConfirmResp;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.LendStepEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author wangtingting
 */
@Service
@Slf4j
public class SendLendStepMsgService {

    @Autowired
    private TaskExecutor taskExecutor;

    @Autowired
    private LendStepMsgProducer lendStepMsgProducer;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;



    /**
     * 预借款第四步推送小时报
     * */
    public void sendConfirmPreLoanStepMsg(PendingLendRequest pendingLendRequest, LendApplyConfirmResp lendApplyConfirmResp) {
        taskExecutor.execute(() -> {
            try {
                StageOrderResp stageOrderResp = (StageOrderResp) loanOrderFeignClient.getStageOrder(lendApplyConfirmResp.getOrderNo());

                //发送消息
                lendStepMsgProducer.sendLendStepMsg(LendStepMsg.builder()
                        .step(LendStepEnum.loan_step_end)
                        .bank(lendApplyConfirmResp.getAssetBank())
                        .assetId(lendApplyConfirmResp.getAssetProductId())
                        .orderNo(lendApplyConfirmResp.getOrderNo())
                        .amount(pendingLendRequest.getActualPrincipal())
                        .businessType(stageOrderResp.getBusinessType())
                        .uid(pendingLendRequest.getUid())
                        .time(new Date())
                        .build());
            } catch (Exception e) {
                log.warn("获取订单信息失败，发送小时报失败！");
            }
        });
    }

}
