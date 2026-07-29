package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.support.SyncRepayTaskThreadFactory;
import cn.caijiajia.fundcore.util.CopyObjectUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.PORTRAIT_APPLY_NO;

@Slf4j
@Component
public class HrbbcfOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private SyncRepayTaskThreadFactory syncRepayTaskThreadFactory;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private GenerateImagesTransferNode generateImagesTransferNode;

    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Override
    public void doAfterRepayOver(ProcessContext context) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        if (TransType.REPAY.name().equals(repayTransBo.getTransType())
                || Objects.equals(repayTransBo.getStandardRepay(), Boolean.TRUE)) {
            return;
        }
        RepayResult result = repayTransBo.getRepayResult();
        if (result.getStatus() == StatusEnum.SUCCESS) {
            Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
            updateStagePlan(repayTransBo, repayTime);
            updateTransLog(repayTransBo);
            // if the max period is equal to the total of periods, it's considered an settlement
            updateStageOrder(repayTransBo, repayTime);

            // 二清还款更新
            updateClearingRepay(repayTransBo);
        }
        doAsyncAfterRepayOver(repayTransBo);
    }

    private void updateClearingRepay(RepayTransBo repayTransBo) {
        // 二清还款计划 还款成功更新应还
        clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS).handle(ClearingRepaySuccessContext.builder().repayTransBo(repayTransBo).build());
    }

    private void updateStagePlan(RepayTransBo repayTransBo, Date repayTime) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getRepayReq().getStagePlans());
        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();
        Integer fee = MoneyUtil.yuan2Fen(repayTrialResp.getTrialAmount()) - MoneyUtil.yuan2Fen(repayTrialResp.getPrincipal());
        boolean buyback = repayTransBo.getResultMap().containsKey(RepayCheckEnum.BUY_BACK.name());
        for (int i = 0; i < stagePlans.size(); i++) {
            StagePlan updatePlan = new StagePlan();
            StagePlan stagePlan = stagePlans.get(i);
            updatePlan.setId(stagePlan.getId());
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setFundRepaidTime(repayTime);
            if (buyback) {
                updatePlan.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
                updatePlan.setIsMargin(Boolean.TRUE);
            }
            Integer actualAmount = i == 0 ? fee + stagePlan.getPrincipal() : stagePlan.getPrincipal();
            updatePlan.setActualAmount(actualAmount);
            stagePlanService.updateByPrimaryKeySelective(updatePlan);
        }
    }

    private void updateTransLog(RepayTransBo repayTransBo) {
        TransLog updateLog = new TransLog();
        updateLog.setAmount(MoneyUtil.yuan2Fen(repayTransBo.getRepayTrialResp().getTrialAmount()));
        transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getBizSerial());
    }

    private void updateStageOrder(RepayTransBo repayTransBo, Date repayTime) {
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            stageOrderService.updateFundStatusToPayOff(repayTransBo.getRepayReq().getOrderNo(), maxStageNo, repayTime);
        }
    }

    private void doAsyncAfterRepayOver(RepayTransBo repayTransBo) {
        syncRepayTaskThreadFactory.handleSyncRepayTask(repayTransBo.getResultMap().containsKey(TransType.BUY_BACK.name()), repayTransBo.getOrderNo(), repayTransBo.getBank());
    }

    @Async(value = "bizflowThreadPoolExecutor")
    @Override
    public void doAfterPortraitQuery(ProcessContext context) {
        try {
            LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
            log.info("hrbbcf人行征信结束后流程开始,uid:{}",lendTransBo.getLendForm().getUid());

            lendTransBo = copyLendTransBo(lendTransBo);
            DbKeyThreadlocalStore.setBankThreadLocal(lendTransBo.getBank());

            // 用户ID
            String uid = lendTransBo.getLendForm().getUid();
            //生成协议，将stageOrderNo设置为uid
            lendTransBo.getLendForm().setStageOrderNo(uid);

            //设置流水号
            Map<String,Object> ext = Maps.newHashMap();
            String queryApplyNo = lendTransBo.getDataJson().getString(PORTRAIT_APPLY_NO);
            ext.put("hrbbcfApplyNo", queryApplyNo);

            //设置身份证照片
            FileTransferNode fileTransferNode = generateImagesTransferNode.generateImages(lendTransBo.getBank(), lendTransBo.getUid(), false, ext);
            FileTransferBo fileTransferBo = FileTransferBo.builder().bank(lendTransBo.getBank()).first(fileTransferNode).build();
            lendTransBo.setFileTransferBo(fileTransferBo);

            //创建业务流
            String bizSerial = lendTransBo.getBank() + "-" + BizSupportEnum.CREDIT_PORTRAIT + "-" + uid;
            bizFlowFactory.createBizFlow("fundcore_hrbbcf_upload_image_and_contract", bizSerial, Maps.newHashMap(), lendTransBo);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    @Async(value = "bizflowThreadPoolExecutor")
    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        log.info("hrbbcf授信成功后流程开始,uid:{},stageOrderNo:{}",lendTransBo.getLendForm().getUid(),lendTransBo.getStageOrderNo());

//        doAfterCredit(lendTransBo);

    }

    @Async(value = "bizflowThreadPoolExecutor")
    @Override
    public void doAfterCreditFail(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        log.info("hrbbcf授信失败后流程开始,uid:{},stageOrderNo:{}",lendTransBo.getLendForm().getUid(),lendTransBo.getStageOrderNo());
//        doAfterCredit(lendTransBo);

    }

   /* @Override
    public void doAfterLendSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();

        //移除影像资料
        if (null != lendTransBo.getFileTransferBo() && null != lendTransBo.getFileTransferBo().getFirst()) {
            lendTransBo.getFileTransferBo().setFirst(null);
        }

        //创建业务流
        String bizSerial = lendTransBo.getBank() + "-" + BizSupportEnum.LEND + "-" + lendTransBo.getStageOrderNo();
        bizFlowFactory.createBizFlow("fundcore_hrbbcf_upload_image_and_contract", bizSerial, Maps.newHashMap(), lendTransBo);
    }
*/

    private void doAfterCredit(LendTransBo lendTransBo) {
        lendTransBo = copyLendTransBo(lendTransBo);
        DbKeyThreadlocalStore.setBankThreadLocal(lendTransBo.getBank());

        //设置流水号
        Map<String, Object> ext = Maps.newHashMap();
        String queryApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        ext.put("hrbbcfApplyNo", queryApplyNo);

        //设置身份证照片
        FileTransferNode fileTransferNode = generateImagesTransferNode.generateImages(lendTransBo.getBank(), lendTransBo.getUid(), true, ext);
        FileTransferBo fileTransferBo = FileTransferBo.builder().bank(lendTransBo.getBank()).first(fileTransferNode).build();
        lendTransBo.setFileTransferBo(fileTransferBo);

        //创建业务流
        String bizSerial = lendTransBo.getBank() + "-" + BizSupportEnum.CREDIT + "-" + lendTransBo.getStageOrderNo();
        bizFlowFactory.createBizFlow("fundcore_hrbbcf_upload_image_and_contract", bizSerial, Maps.newHashMap(), lendTransBo);
    }

    private LendTransBo copyLendTransBo(LendTransBo lendTransBo) {
        LendTransBo lendTransBoCp = new LendTransBo();
        CopyObjectUtils.copy(lendTransBo,lendTransBoCp);
        return lendTransBoCp;
    }

    @Override
    public String getBank() {
        return BankEnum.HRBBCF.name();
    }
}
