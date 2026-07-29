package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.fundcore.batch.xwyh.XwyhSyncRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repair.RepairOrderService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.CommonConstant.FUND_CORE;

@Service
public class XwyhOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private XwyhSyncRepayService xwyhSyncRepayService;

    @Autowired
    private XwyhRepayLogService xwyhRepayLogService;

    @Autowired
    private RepairOrderService repairOrderService;

    @Autowired
    private ValidationLogService validationLogService;

    @Override
    public String getBank() {
        return BankEnum.XWYH.toString();
    }

    @Override
    public void doAfterCheckImageFail(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        UserRegisterResult userRegisterResult = UserRegisterResult.builder().retMsg("用户影像不存在").refuseSource(FUND_CORE).build();
        if (lendTransBo.getLendProcess() == null) {
            lendTransBo.setLendProcess(LendProcessParam.builder().userRegisterResult(userRegisterResult).build());
        } else {
            lendTransBo.getLendProcess().setUserRegisterResult(userRegisterResult);
        }
        creditPortraitService.updatePortrait(CreditPortraitStatusEnum.FAIL.toString(), lendTransBo, null);
    }

    @Override
    public void doAfterBindCardSuccess(ProcessContext context) {
        BindCardBo bindCardBo = (BindCardBo) context.getRequestParam();
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        if (ValidationLogStatus.SUCCESS.toString().equals(vLog.getStatus())) {
            List<ValidationLog> otherSuccessCards = validationLogService.queryOtherSuccessCard(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
            validationLogService.updateOtherCardFailed(otherSuccessCards);
        }
    }

    /**
     * 该方法用于自身取数获取userId，不可删除
     *
     * @param uid
     * @return
     */
    public String getUserIdByUid(String uid) {
        CreditPortrait creditPortrait = creditPortraitService.queryCreditPortraitByUid(uid);
        String userId = Optional.ofNullable(creditPortrait).map(CreditPortrait::getCertNo).orElse(null);
        if (StringUtils.isBlank(userId)) {
            ValidationLog validationLog = validationLogService.getValidationLog(uid, CardBindStatus.SUCCESS);
            return validationLog != null ? validationLog.getMessage() : null;
        }
        return userId;
    }

    @Override
    public void doAfterRepaySuccess(ProcessContext context, TransLog transLog) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        if (StatusEnum.SUCCESS == repayTransBo.getRepayResult().getStatus()) {
            String stageOrderNo = repayTransBo.getRepayReq().getStagePlans().get(0).getStageOrderNo();
            List<Integer> stageNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
            if (!stagePlanService.isStagePlanFundPayOff(stageOrderNo, stageNos)) {
                xwyhRepayLogService.updateStagePlanFundStatus(repayTransBo.getRepayResult(), repayTransBo);
            }
        }
    }

    @Override
    public void doAfterRepayOver(ProcessContext context) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        RepayResult result = repayTransBo.getRepayResult();
        final boolean syncRepayNotSettleUp = Optional.ofNullable(repayTransBo.getResultMap()).map(resultMap -> resultMap.containsKey("SYNC_REPAY") && !resultMap.containsKey(RepayCheckEnum.SETTLE_ADVANCE.toString())).orElse(false);
        if (result.getStatus() == StatusEnum.FAIL && syncRepayNotSettleUp) {
            // 判断是否是同步当期还款，继续创建新的业务流，继续同步
            List<RepayReq.StagePlanBo> stagePlans = repayTransBo.getRepayReq().getStagePlans();
            StagePlan stagePlan = stagePlanService.getStagePlan(stagePlans.get(0).getStageOrderNo(), stagePlans.get(0).getStage());
            if (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getHbStatus()) && StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())) {
                xwyhSyncRepayService.newPipelineTask(stagePlan);
            }
        }
        final boolean syncRepayAndSettleUp = Optional.ofNullable(repayTransBo.getResultMap()).map(resultMap -> resultMap.containsKey("SYNC_REPAY") && resultMap.containsKey(RepayCheckEnum.SETTLE_ADVANCE.toString())).orElse(false);
        if (StatusEnum.SUCCESS == result.getStatus() && syncRepayAndSettleUp) {
            String stageOrderNo = repayTransBo.getRepayReq().getStagePlans().get(0).getStageOrderNo();
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
            List<StagePlan> collect = stagePlans.stream().filter(stagePlan -> repayTransBo.getBizSerial().equals(stagePlan.getFundRepayRequestId())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect) && collect.size() > 1) {
                collect.sort(Comparator.comparing(StagePlan::getStageNo));
                Integer minStage = collect.get(0).getStageNo();
                xwyhRepayLogService.updateTransLogByPayment(repayTransBo, minStage);
            }
        }
    }

    @Override
    public void doHandleSpecificResult(ProcessContext context, IBaseResult baseResult, TransCodeEnum transCodeEnum) {
        if (transCodeEnum.USER_REGISTER == transCodeEnum) {
            UserRegisterResult userRegisterResult = (UserRegisterResult) baseResult;
            LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
            Optional.ofNullable(userRegisterResult).ifPresent(registerResult -> {
                if ("02021001".equals(registerResult.getRetCode())) {
                    creditPortraitService.updatePortrait(lendTransBo, registerResult.getRetCode() + ":" + registerResult.getRetMsg());
                }
            });
        }
    }

    @Override
    public void doObtainData(ProcessContext context) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        repayTransBo.getDataJson().put("originOrderNo", repairOrderService.getOriginOrderNo(repayTransBo.getOrderNo()));
    }
}
