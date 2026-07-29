package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createPausedProcessResult;
import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;

/**
 * Created by huangshimin on 2020-02-24.
 */
@Slf4j
@Service
@SupportBank(BankEnum.HAMIBANK)
public class HamiBankRepayPrepareService extends AbstractRepayPrepareService {


    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        String orderNo = repayTransBo.getRepayReq().getOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        Integer minStageNo = Collections.min(repayTransBo.getStageNoList());
        //获取结清订单前所有的分期，如果有一期资方状态是lending，就暂停。
        List<StagePlan> preStagePlans = stagePlanService.selectPlansLessThanStageNo(orderNo, minStageNo);
        if (CollectionUtils.isNotEmpty(preStagePlans)) {
            boolean haveOverOrder = preStagePlans.stream().anyMatch(plan -> {
                if (StagePlanStatusEnum.LENDING.name().equals(plan.getFundStatus())) {
                    return true;
                }
                return false;
            });

            if (haveOverOrder) {
                return createPausedProcessResult("存在资方未入账期次，暂停");
            }
        }

        repayTransBo.getDataJson().put("repayCardNo", order.getLendCardNo());
        return createSuccessProcessResult();
    }
}
