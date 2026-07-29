package cn.caijiajia.fundcore.service.fundcore.settle;

import cn.caijiajia.bankgateway.common.bo.FundCanSettleReq;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleResp;
import cn.caijiajia.fundcore.domain.BatchJobStatus;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.BatchJobStatusService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FuqiHxbSettleAmountService extends FuqiSettleAmountService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private BatchJobStatusService batchJobStatusService;


    @Override
    protected void getFundCanSettleAmount0(FundCanSettleResp fundCanSettleResp, FundCanSettleReq fundCanSettleReq, ClaimsFlag claimsFlag) {
        String orderNo = fundCanSettleReq.getOrderNo();
        List<StagePlan> stagePlanByStageOrderNo = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        for (StagePlan stagePlan : stagePlanByStageOrderNo) {
            if (Boolean.TRUE.equals(stagePlan.getIsMargin())) {
                claimsFlag.claims = true;
                break;
            }
        }
        List<BatchJobStatus> batchJobStatuses = batchJobStatusService.selectBatchLogByTypeAndStatusAndDate("over", DateTime.now().plusDays(-1).toDate(), "DONE", "id");

        if (CollectionUtils.isEmpty(batchJobStatuses)) {
            fundCanSettleResp.setTodaySynced(false);
        }
        // 理赔状态下不需要分账，返回totalAmount
        if (claimsFlag.claims) {
            List<FundCanSettleResp.StageAccountDetail> stageAccountDetails = fundCanSettleResp.getStageAccountDetails();
            for (FundCanSettleResp.StageAccountDetail stageAccountDetail : stageAccountDetails) {
                stageAccountDetail.setCanSettlement(false);
                stageAccountDetail.setTotalAmount(0);
            }
        }
    }
}
