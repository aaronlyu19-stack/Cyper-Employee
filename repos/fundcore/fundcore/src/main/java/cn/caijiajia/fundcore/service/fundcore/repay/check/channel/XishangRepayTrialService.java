package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@SupportBank(BankEnum.XISHANG)
public class XishangRepayTrialService implements DefaultRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonRepayTrialService commonRepayTrialService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {
        List<Integer> stageNoList = commonRepayTrialReq.getStageNoList();
        Integer maxStage = stageNoList.stream().max(Integer::compareTo).get();
        Integer minStage = stageNoList.stream().min(Integer::compareTo).get();

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(commonRepayTrialReq.getOrderNo());
        if (Objects.isNull(order)) {
            throw new RuntimeException("订单号" + commonRepayTrialReq.getOrderNo() + "不存在");
        }

        boolean settle = false;
        if (maxStage.equals(order.getTotalStage())) {
            settle = true;
        }
        return repayTrial(order, minStage, settle);
    }

    public CommonRepayTrialResp repayTrial(StageOrder order, Integer stageNo, boolean isSettle) {
        JSONObject json = new JSONObject();
        if (!isSettle) {
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(order.getStageOrderNo(), Lists.newArrayList(stageNo));
            //逾期还款
            if (stagePlanService.isOverdue(stagePlans.get(0))) {
                json.put("lightOverdueRepay", Boolean.TRUE);
            }
            //提前还款
            else if (stagePlanService.isRepayAdvance(stagePlans.get(0))) {
                json.put("lightAdvanceRepay", Boolean.TRUE);
            }
            //还款日还款
            else {
                json.put("lightRepayDateRepay", Boolean.TRUE);
            }
        }

        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(order.getFund())
                .loanNo(order.getLoanReceiptNo())
                .settle(isSettle)
                .dataJson(json)
                .uid(order.getUid())
                .build();
        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            return CommonRepayTrialResp.builder()
                    .bank(order.getFund())
                    .orderNo(order.getStageOrderNo())
                    .repayAmount(repayTrialResp.getTrialAmount().intValue())
                    .build();
        }
        return null;
    }
}
