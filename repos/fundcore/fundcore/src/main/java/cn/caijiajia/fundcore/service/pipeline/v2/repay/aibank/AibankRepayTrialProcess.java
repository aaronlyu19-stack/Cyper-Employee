package cn.caijiajia.fundcore.service.pipeline.v2.repay.aibank;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.LENDING;
import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.PAY_OFF;

/**
 * 百信还款试算Process
 */

@Slf4j
@Service
public class AibankRepayTrialProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private CommonService commonService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        // 黑暗期校验
        if (commonService.isDarkness(repayTransBo.getBank())) {
            return pause("还款试算黑暗期,暂停业务");
        }

        // 重新构建还款分期
        buildStageList(repayTransBo);

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        if (CollectionUtils.isEmpty(repayTransBo.getStageNoList()) && PAY_OFF.name().equals(stageOrder.getFundStatus())) {
            return createErrorProcessResult("此订单已结清,不存在待还分期");
        }

        // 通过网关调用还款试算接口
        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);

        log.info("aibankRepayTrialResp = {}, bank={}", JSONObject.toJSONString(repayTrialResp.toString()), repayTransBo.getBank());

        return Optional.of(repayTrialResp).map(resp -> {
            if (StatusEnum.SUCCESS == resp.getStatus()) {
                // 将还款试算结果存到还款上下文
                processContext.getRequestParam().setRepayTrialResp(resp);
                return next();
            }
            return pause();
        }).orElseGet(this::pause);
    }

    /**
     * 重新构建试算及还款分期
     * @param repayTransBo
     */
    private void buildStageList(RepayTransBo repayTransBo) {

        // 获取订单所有的分期计划
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getRepayReq().getOrderNo(),  repayTransBo.getStageNoList());

        // 过滤出资方状态是lending的，所有待还分期计划
        List<StagePlan> repayStagePlans = stagePlans.stream()
                .filter(stagePlan -> stagePlan.getFundStatus().equals(LENDING.toString()))
                .sorted(Comparator.comparingLong(StagePlan::getStageNo))
                .collect(Collectors.toList());

        // 待还分期，期数
        List<Integer> willRepayStages = repayStagePlans.stream()
                .map(StagePlan::getStageNo)
                .sorted()
                .collect(Collectors.toList());
        repayTransBo.setStageNoList(willRepayStages);

        // 待还分期，明细
        List<RepayReq.StagePlanBo> repayReqStagePlans = buildStagePlanBo(repayStagePlans);
        repayTransBo.getRepayReq().setStagePlans(repayReqStagePlans);

    }

    private List<RepayReq.StagePlanBo> buildStagePlanBo(List<StagePlan> stagePlans) {

        return stagePlans.stream()
                .map(stagePlan -> RepayReq.StagePlanBo.builder()
                        .stageOrderNo(stagePlan.getStageOrderNo())
                        .stage(stagePlan.getStageNo())
                        .totalStage(stagePlan.getTotalStage())
                        .build())
                .collect(Collectors.toList());
    }
}
