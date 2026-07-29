package cn.caijiajia.fundcore.service.accountsfix;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.WriteOffAccountsReq;
import cn.caijiajia.bankgateway.common.resp.accountsfix.BaseAccountsFixResp;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.constant.CommonRespCode;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.CommTransRespCode;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Range;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @desc ：冲销 账务修复
 * @auth ：majc
 * @date ：2024/3/4
 **/
@Slf4j
@Component
public class WriteOffAccountsProcessor {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;


    @Transactional(rollbackFor = Exception.class)
    public BaseAccountsFixResp process(WriteOffAccountsReq req) {
        TransLog transLog = transLogService.selectTransLogByBizSerial(req.getBizSerial());
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
        List<String> errMsg = checkData(transLog, req);
        if (CollectionUtils.isNotEmpty(errMsg)) {
            return new BaseAccountsFixResp(CommonRespCode.PARAM_ERROR.getCode(), Joiner.on(";").join(errMsg));
        }
        try {
            Range<Integer> range = Range.closed(transLog.getBeginStage(), transLog.getEndStage());
            List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getStageOrderNo(), stageOrder.getFund());
            for (RepayPlanItemBo bo : repayPlanItemBos) {
                if (range.contains(bo.getStageNo())) {
                    writeOff(bo);
                }
            }
            updateStageOrder(stageOrder);
            updateTransLog(req, transLog);

        } catch (Exception e) {
            log.warn("WriteOffAccountsProcessor,异常:{}", JSONObject.toJSONString(req), e);
            throw e;
        }
        return new BaseAccountsFixResp();

    }

    private void updateTransLog(WriteOffAccountsReq req, TransLog transLog) {
        transLogService.updateTransLogFail(transLog.getBizSerial(), req.getReason(), CommTransRespCode.ACCOUNTS_ADJUST_ERROR.getCode(), RejectPhaseEnum.REPAY_FAILED_OUT.name());

    }

    private void updateStageOrder(StageOrder stageOrder) {
        boolean change = false;
        if (stageOrder.getHbStatus().equals(StageOrderStatus.PAY_OFF.name())) {
            stageOrder.setHbStatus(StageOrderStatus.LENDING.name());
            stageOrder.setSettleUpAt(null);
            change = true;
        }
        if (stageOrder.getFundStatus().equals(StageOrderStatus.PAY_OFF.name())) {
            stageOrder.setFundStatus(StageOrderStatus.LENDING.name());
            stageOrder.setFundRepayTime(null);
            change = true;
        }
        if (change) {
            stageOrderService.updateByPrimaryKey(stageOrder);

        }
    }

    private List<String> checkData(TransLog transLog, WriteOffAccountsReq req) {
        List<String> errorMsg = new ArrayList<>();
        if (transLog == null) {
            errorMsg.add(String.format("%s,没有对应的交易记录", req.getBizSerial()));
            return errorMsg;
        }
        if (!transLog.getResult().equals(TransResultStatus.SUCCESS.name())) {
            errorMsg.add(String.format("%s,对应的交易流水非成功状态无需冲销", req.getBizSerial()));
        }
        if (!req.getStageOrderNo().equals(transLog.getStageOrderNo())) {
            errorMsg.add(String.format("%s,订单号和流水无对应关系", req.getStageOrderNo()));
        }
        return errorMsg;
    }


    private void writeOff(RepayPlanItemBo oldItemBo) {

        RepayPlanItemBo changeItemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(oldItemBo, changeItemBo);
        ClearingExtraComponentBo extraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(changeItemBo.getExtraComponent());
        extraComponentBo.setShuheAmount(null);
        extraComponentBo.setBankAmount(null);
        extraComponentBo.setActualAmount(null);
        extraComponentBo.setRepaidBankAmount(null);
        extraComponentBo.setRepaidShuHeAmount(null);
        extraComponentBo.setDeductChannel(null);
        changeItemBo.setExtraComponent(JSONObject.toJSONString(extraComponentBo));
        changeItemBo.setHbStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        changeItemBo.setHbRepaidTime(null);
        changeItemBo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        changeItemBo.setFundRepaidTime(null);
        changeItemBo.setLastActualRepaidDate(null);
        changeItemBo.setActualLabel(null);
        changeItemBo.setDueLabel(null);
        changeItemBo.setRepayMode(null);
        clearingRepayRepository.updateRepayPlanByDueAdjust2NotSelective(changeItemBo, oldItemBo);

        updateStagePlan(changeItemBo);

    }

    private void updateStagePlan(RepayPlanItemBo fixRepayPlanBo) {
        StagePlan stagePlan = stagePlanService.getStagePlanByStage(fixRepayPlanBo.getStageOrderNo(), fixRepayPlanBo.getStageNo());
        stagePlan.setActualAmount(fixRepayPlanBo.getActualRepaidTotalAmount());
        stagePlan.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == fixRepayPlanBo.getFundStatus() ? StagePlanStatusEnum.PAY_OFF.name() : StagePlanStatusEnum.LENDING.name());
        stagePlan.setHbStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == fixRepayPlanBo.getHbStatus() ? StagePlanStatusEnum.PAY_OFF.name() : StagePlanStatusEnum.LENDING.name());
        stagePlan.setHbRepaidTime(fixRepayPlanBo.getHbRepaidTime());
        stagePlan.setFundRepaidTime(fixRepayPlanBo.getFundRepaidTime());
        stagePlan.setExtraParam(null);

        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andIdEqualTo(stagePlan.getId());
        stagePlanService.updateNotSelective(stagePlan, example);
    }

}
