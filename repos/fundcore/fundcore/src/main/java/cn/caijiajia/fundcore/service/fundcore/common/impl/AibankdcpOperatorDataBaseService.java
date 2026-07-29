package cn.caijiajia.fundcore.service.fundcore.common.impl;


import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.SeqGenerateRule;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.refund.RefundTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.infrustracture.mq.info.RepayResultMsgBo;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.sync.plan.SyncPlanToLocalFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.CopyObjectUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * aibankdcp 授信后上传影像资料及相关协议
 */
@Service
@Slf4j
public class AibankdcpOperatorDataBaseService extends OperatorDataBaseAdapter{


    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private GenerateImagesTransferNode generateImagesTransferNode;

    @Autowired
    private Configs configs;


    @Autowired
    private RepayLogService repayLogService;

    @Autowired
    private BankDockingProducer bankDockingProducer;

    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private SyncPlanToLocalFactory syncPlanToLocalFactory;

    private static final String  DCP_GRAY_SCALE_FLAG = "earlyRepayCurrPlan";

    @Autowired
    private ContractTransitService contractTransitService;

    /**
     * 还款成功 同步资方还款计划
     * @param context
     * @param transLog
     */
    @Override
    public void doAfterRepaySuccess(ProcessContext context, TransLog transLog) {
        if ("FAILED".equals(transLog.getResult())){
            return;
        }
        // 入账流程 判断是提前还当期的分期 去同步资方还款计划
        if (context.getRequestParam() instanceof RepayTransBo) {
            String repayAdvanceString = RepayCheckEnum.REPAY_ADVANCE.toString();
            RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
            boolean isNeedSynRepayPlan = repayTransBo.getResultMap() != null
                    && repayTransBo.getResultMap().containsKey(repayAdvanceString)
                    && repayTransBo.getResultMap().get(repayAdvanceString) == 1;
            if (isNeedSynRepayPlan) {
                NotifyResultBo repayResult = JSON.parseObject(transLog.getRespInfo(), NotifyResultBo.class);
                if (CollectionUtils.isNotEmpty(repayResult.getRepayPlanList())) {
                   return;
                }
                synRepayPlan(repayTransBo,repayResult);
                transLog.setRespInfo(JSON.toJSONString(repayResult));
                transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());

            }
        }
    }


    private void synRepayPlan(RepayTransBo repayTransBo,NotifyResultBo repayResult){
        // 查询资方最新还款计划
        RepayPlanStoreResult result = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_PLAN_QUERY,
                JSON.toJSONString(repayTransBo), RepayPlanStoreResult.class);
        if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
            List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
            if (!CollectionUtils.isEmpty(plans)) {
                syncPlanToLocalFactory.sysStagePlan(plans, repayTransBo);
                repayResult.setRepayPlanList(plans);
            }
        } else {
            throw new CjjClientException(ErrorResponse.REPAY_PLAN_NOT_FOUND_CODE, ErrorResponse.REPAY_PLAN_NOT_FOUND_MSG);
        }
    }
    @Override
    public void doAfterRepayOver(ProcessContext context) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        RepayResult result = repayTransBo.getRepayResult();
        if (result.getStatus() == StatusEnum.SUCCESS) {
            Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());

            updateStagePlan(repayTransBo, repayTime);

            updateTransLog(repayTransBo);

            updateStageOrder(repayTransBo, repayTime);

            // 发送还款成功消息
            sendRepayResultMqMsg(repayTransBo.getBizSerial(), repayTransBo);

            updateRepayPlanFundItem(repayTransBo);
        }
    }

    /**
     * 打标条件：部分退货，资方结清日hb-status仍为LENDING
     * @param repayTransBo
     */
    private boolean shouldPasteBuybackTag(RepayTransBo repayTransBo,StagePlan stagePlan) {
        JSONObject dataJson = repayTransBo.getDataJson();
        RefundTransBo refundTransBo = dataJson.getObject("refundTransBo", RefundTransBo.class);
        if (null != refundTransBo && CollectionUtils.isNotEmpty(refundTransBo.getStagesOfPasteTag()) && refundTransBo.getStagesOfPasteTag().contains(stagePlan.getStageNo())) {
            return true;
        }
        return false;
    }

    private boolean isRefund(RepayTransBo repayTransBo) {
        JSONObject dataJson = repayTransBo.getDataJson();
        RefundTransBo refundTransBo = dataJson.getObject("refundTransBo", RefundTransBo.class);
        return null != refundTransBo;

    }

    @Async(value = "bizflowThreadPoolExecutor")
    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();

        log.info("aibankdcp授信成功后流程开始,uid:{},stageOrderNo:{}",lendTransBo.getLendForm().getUid(),lendTransBo.getStageOrderNo());

        //未配置了指定资方，则走老的协议流程
        if(!contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(),lendTransBo)){
            doAfterCredit(lendTransBo);
        }

    }

    @Async(value = "bizflowThreadPoolExecutor")
    @Override
    public void doAfterCreditFail(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();

        log.info("aibankdcp授信失败后流程开始,uid:{},stageOrderNo:{}",lendTransBo.getLendForm().getUid(),lendTransBo.getStageOrderNo());

        //未配置了指定资方，则走老的协议流程
        if(!contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(),lendTransBo)){
            doAfterCredit(lendTransBo);
        }
    }

    private void doAfterCredit(LendTransBo lendTransBo) {
        try {
            lendTransBo = copyLendTransBo(lendTransBo);
            DbKeyThreadlocalStore.setBankThreadLocal(lendTransBo.getBank());

            //设置流水号
            Map<String, Object> ext = Maps.newHashMap();
            String creditApplyNo = lendTransBo.getLendProcess().getCreditResult().getApplyNo();
            ext.put("fileNo", creditApplyNo);
            ext.put("dateStr",getDateStr(creditApplyNo));
            ext.put("stageOrderNo",lendTransBo.getLendForm().getStageOrderNo());

            //设置身份证照片
            FileTransferNode fileTransferNode = generateImagesTransferNode.generateImages(lendTransBo.getBank(), lendTransBo.getUid(), true, ext);
            FileTransferBo fileTransferBo = FileTransferBo.builder().bank(lendTransBo.getBank()).first(fileTransferNode).build();
            lendTransBo.setFileTransferBo(fileTransferBo);

            //创建业务流
            String bizSerial = lendTransBo.getBank() + "-" + BizSupportEnum.CREDIT.name() + "-" + lendTransBo.getStageOrderNo();
            bizFlowFactory.createBizFlow("aibankdcp_upload_image_and_contract", bizSerial, Maps.newHashMap(), lendTransBo);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    private String getDateStr(String creditApplyNo) {
        Map<String, Map<String, SeqGenerateRule>> aibankdcpSeq = this.configs.getFundcoreSeqGenerateRule();
        SeqGenerateRule seqGenerateRule = aibankdcpSeq.get(BizSupportEnum.CREDIT.name()).get(BankEnum.AIBANKDCP.name());
        String delPrefix = creditApplyNo.substring(seqGenerateRule.getPrefix().length());
        return delPrefix.substring(0,8);
    }

    private LendTransBo copyLendTransBo(LendTransBo lendTransBo) {
        LendTransBo lendTransBoCp = new LendTransBo();
        CopyObjectUtils.copy(lendTransBo,lendTransBoCp);
        return lendTransBoCp;
    }

    private void updateStagePlan(RepayTransBo repayTransBo, Date repayTime) {

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getRepayReq().getStagePlans());

        Integer totalAmount = 0;
        for (RepayResult.RepayStagePlan repayStagePlan : repayTransBo.getRepayResult().getRepayStagePlanList()) {
            totalAmount+=repayStagePlan.getRepaidTotalAmt().intValue();
        }

        this.repayLogService.updateStagePlanWhenRepaySuccess(true,stagePlans,repayTime,totalAmount);


        for (int i = 0; i < stagePlans.size(); i++) {
            StagePlan updatePlan = new StagePlan();
            StagePlan stagePlan = stagePlans.get(i);
            updatePlan.setId(stagePlan.getId());
            //部分退货打回购标
            /*if (shouldPasteBuybackTag(repayTransBo, stagePlan)) {
                updatePlan.setFundPreStatus("BUYBACK");
                updatePlan.setIsMargin(true);
                stagePlanService.updateByPrimaryKeySelective(updatePlan);
            }*/
            //退货需要更新hbStatus
            if (isRefund(repayTransBo)) {
                //排除掉客户提前还款hold住的分期，防止覆盖HbRepaidTim
                if (!StagePlanStatus.PAY_OFF.name().equals(stagePlan.getHbStatus())) {
                    updatePlan.setHbStatus(StagePlanStatus.PAY_OFF.name());
                    updatePlan.setHbRepaidTime(repayTime);
                    this.stagePlanService.updateByPrimaryKeySelective(updatePlan);
                }
            }

        }
    }

    private void updateTransLog(RepayTransBo repayTransBo) {
        TransLog updateLog = new TransLog();
        updateLog.setAmount(repayTransBo.getRepayTrialResp().getTrialAmount().intValue());
        transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getBizSerial());
    }

    private void updateStageOrder(RepayTransBo repayTransBo, Date repayTime) {
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            if (isRefund(repayTransBo)) {
                this.stageOrderService.updateOrderStatusToPayOff(repayTransBo.getRepayReq().getOrderNo(),repayTime);
                return;
            }
            stageOrderService.updateFundStatusToPayOff(repayTransBo.getRepayReq().getOrderNo(), maxStageNo, repayTime);
        }
    }

    private void updateRepayPlanFundItem(RepayTransBo repayTransBo) {
        try {
            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS).handle(ClearingRepaySuccessContext.builder().repayTransBo(repayTransBo).build());
        } catch (Exception e) {
            log.warn("还款成功，二清数据处理异常");
        }
    }

    private void sendRepayResultMqMsg(String bizSerial,RepayTransBo repayTransBo) {
        try {
            log.info("send aibankdcp repay success msg {}", repayTransBo);
            TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(transLog.getStageOrderNo(), repayTransBo.getStageNoList());

            RepayResultMsgBo repayResultMsgBo = RepayResultMsgBo.builder()
                    .uid(transLog.getUid())
                    .stageOrderNo(transLog.getStageOrderNo())
                    .repayMode(transLog.getSubTransType())
                    .bank(transLog.getBank())
                    .assetId(stagePlans.get(0).getAssetId())
                    .result(transLog.getResult())
                    .stagePlans(stagePlans)
                    .settleFlag(repayTransBo.getSettle())
                    .build();

            bankDockingProducer.sendRepayResultMsg(repayResultMsgBo);
        } catch (Exception e) {
            log.warn("send repay result error", e);
        }

    }

    @Override
    public String getBank() {
        return BankEnum.AIBANKDCP.name();
    }

    public Boolean isDCPGrayScale(String bank, JSONObject ext) {
        if (!Objects.equals(bank, BankEnum.AIBANKDCP.name())) {
            return false;
        }
        if (ext == null || ext.isEmpty()) {
            return false;
        }
        return ext.containsKey(DCP_GRAY_SCALE_FLAG)
                && Boolean.TRUE.equals(ext.getBoolean(DCP_GRAY_SCALE_FLAG));
    }
}
