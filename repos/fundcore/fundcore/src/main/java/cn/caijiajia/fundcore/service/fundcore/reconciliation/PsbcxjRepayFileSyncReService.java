package cn.caijiajia.fundcore.service.fundcore.reconciliation;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.reconciliation.psbcxj.PsbcBatchFileBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

import static cn.caijiajia.fundcore.constant.ErrorResponse.PARSE_FILE_ERR_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.PARSE_FILE_ERR_MSG;
@Slf4j
@Service
public class PsbcxjRepayFileSyncReService extends LightFundStagePlanService{
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;

    @Async
    public void prepareHandleRepayFile(List<PsbcBatchFileBo> psbcBatchFileBos,String bank){
        ConcurrentLinkedQueue<PsbcBatchFileBo> queue = new ConcurrentLinkedQueue<>();
        queue.addAll(psbcBatchFileBos);
        log.info("anslysisPsbcxjRepayFile-psbcBatchFileBo，{}",JSONObject.toJSONString(queue));
        {
            PsbcBatchFileBo psbcBatchFileBo;
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                while ((psbcBatchFileBo = queue.poll()) != null) {
                    anslysisPsbcxjRepayFile(psbcBatchFileBo);
                }
            } catch (Exception e) {
                log.warn("处理批扣文件错误", e);
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }
        }
    }

    private void anslysisPsbcxjRepayFile(PsbcBatchFileBo psbcBatchFileBo) {
        String loanNo = psbcBatchFileBo.getLoanaccount();
        String repayNo = psbcBatchFileBo.getLocalrequestno();
        String repayStartStage = psbcBatchFileBo.getRepaystartp();
        String repayEndStage   = psbcBatchFileBo.getRepayendp();
        String repaidDate      = psbcBatchFileBo.getRepaydate();
        String repayAmout = psbcBatchFileBo.getRepayamount();
        String repayStatus = "SUCCESS";
//        log.info("anslysisPsbcxjRepayFile-psbcBatchFileBo，{}",psbcBatchFileBo);
        if(StringUtils.isEmpty(loanNo)){
            log.warn("anslysisPsbcxjRepayFile loanNo is empty,{}",psbcBatchFileBo);
            return;
        }
        TransLog transLogExists = transLogService.findTransLogByBizSerial(repayNo);
        if (transLogExists != null&&StringUtils.isNotBlank(transLogExists.getBizSerial())) {
            log.warn("anslysisTcqzcRepayFile repayNo is Already exists ,{}",loanNo);
            return;
        }
        StageOrder stageOrder=stageOrderService.getStageOrderLoanReceiptNo(loanNo);
        if(stageOrder==null){
            log.warn("anslysisPsbcxjRepayFile stageOrder is null,{}",loanNo);
            return;
        }
//        TransLog transLogResult= transLogService.getRepayTransLogsByStageOrder(stageOrder.getStageOrderNo(),Integer.valueOf(repayStartStage));
//        if(transLogResult!=null){
//            log.info("anslysisPsbcxjRepayFile stageOrder is not BATCH_DEDUCT{}",JSONObject.toJSONString(transLogResult));
//            return;
//        }
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        try{
            TransLog transLog = new TransLog();
            transLog.setUid(stageOrder.getUid());
            transLog.setTransType(TransType.BATCH_DEDUCT.name());
            transLog.setSubTransType(TransType.BATCH_DEDUCT.name());
            transLog.setResult(repayStatus);
            transLog.setMerchDate(formatter.parse(repaidDate));
            transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            transLog.setRespInfo(JSONObject.toJSONString(psbcBatchFileBo));
            transLog.setDeductChannel(DbKeyThreadlocalStore.getBankThreadLocal());
            transLog.setStageOrderNo(stageOrder.getStageOrderNo());
            transLog.setAmount(Integer.valueOf(new BigDecimal(repayAmout).multiply(new BigDecimal(100)).intValue()));
            transLog.setBizSerial(repayNo);
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setBeginStage(Integer.valueOf(repayStartStage));
            transLog.setEndStage(Integer.valueOf(repayEndStage));
            log.info("anslysisPsbcxjRepayFile transLog，{}",JSONObject.toJSONString(transLog));
//            RepayApplySubmitReq applySubmitReq=buildSubmitReq(repayNo, stageOrder, RepayResult.builder().repayNo(repayNo).repayAmount(Long.valueOf(repayAmout)).build(), psbcBatchFileBo);
//            RepayApplySubmitResp repayApplySubmitResp=sendRepayMsgToRe(applySubmitReq);
//            if(Optional.ofNullable(repayApplySubmitResp).isPresent()){
//                transLog.setMessage(repayApplySubmitResp.getStatus().name()+":"+repayApplySubmitResp.getDesc());
//            }else{
//                transLog.setMessage("[sendRepayMsgToRe轻资产调用RE入账异常]");
//            }
            transLogService.batchInsertBatchDeductData(transLog);
//            log.info("anslysisPsbcxjRepayFile repayApplySubmitResp，{}",JSONObject.toJSONString(repayApplySubmitResp));
        }catch (Exception e){
            log.warn("anslysisPsbcxjRepayFile-Exception,{}",e);
            throw new CjjClientException(PARSE_FILE_ERR_CODE, PARSE_FILE_ERR_MSG);
        }

    }
    /**
     * 转译资方还款状态
     * @param status
     * @return
     */
    private String transfStatus(String status){
        return Optional.ofNullable(status).map(s -> {
            switch (s) {
                case "S":
                    return TransResultStatus.SUCCESS.name();
                case "F":
                    return TransResultStatus.FAILED.name();
                default:
                    return TransResultStatus.UNKNOWN.name();
            }
        }).orElse(TransResultStatus.UNKNOWN.name());
    }
    /**
     *
     * @param bizSerial
     * @param order
     * @param result
     * @param psbcBatchFileBo
     * @return
     */
    private RepayApplySubmitReq buildSubmitReq(String bizSerial, StageOrder order, RepayResult result, PsbcBatchFileBo psbcBatchFileBo) {
        log.info("Psbcxj批扣通知调用repayEngine-repayApply请求参数：{},{}", JSONObject.toJSONString(result),JSONObject.toJSONString(psbcBatchFileBo));

        RepayApplySubmitReq req = RepayApplySubmitReq.builder()
                .uid(order.getUid())
                .bizSerial(bizSerial)
                .repayAmount(result.getRepayAmount().intValue())
                .repayType(RepayType.BY_STAGE_PLAN)
                .payItemList(buildPayItemList(result))
                .stagePlanItemList(null)
                .repayWay(RepayWay.AUTO_DEDUCT)
                .extInfoMap(buildRepayInfoMap(order, psbcBatchFileBo))
                .requestSource("PSBCXJCHANNEL")
                .build();
        log.info("PSBCXJ批扣通知调用repayEngine.repayApply请求参数：{}", JSONObject.toJSONString(req));
        return req;
    }
    private List<RepayApplySubmitReq.PayItem> buildPayItemList(RepayResult result) {
        log.info("PSBCXJ批扣通知调用repayEngine-buildPayItemList请求参数：{}", JSONObject.toJSONString(result));

        return Lists.newArrayList(RepayApplySubmitReq.PayItem.builder()
                .payInstrumentNo(covertInstrumentNo(result.getRepayNo()))
                .payType(PayType.BGW_OFFLINE_PAY)
                .payAmount(result.getRepayAmount().intValue())
                .build());
    }
    /**
     * 转换流水号，加一个bank前置
     *
     * @param repayNo
     * @return
     */
    private String covertInstrumentNo(String repayNo) {
        return BankEnum.TCQZC.name()+"_"+repayNo;
    }
    /**
     * repayAmount：为本次实际还款金额
     * totalAmount：为应还金额
     * 目前没有部分还款场景，所以只要分期结清了，repayAmount = totalAmout
     *
     * @param order
     * @param psbcBatchFileBo
     * @return
     */
    private Map<String, String> buildRepayInfoMap(StageOrder order, PsbcBatchFileBo psbcBatchFileBo) {
        Map<String, String> extInfoMap = new HashMap<>(1);
        //总金额
        String repayAmount = StringUtils.isNotBlank(psbcBatchFileBo.getRepayamount())?psbcBatchFileBo.getRepayamount():"0";
        //期数
        String repayStage =StringUtils.isNotBlank(psbcBatchFileBo.getRepayendp())?psbcBatchFileBo.getRepayendp():"0";
        //实还本金
        String repayPrincipal =StringUtils.isNotBlank(psbcBatchFileBo.getPlanpaidp())?
                psbcBatchFileBo.getPlanpaidp():"0";
        //实还利息
        String repayInt = StringUtils.isNotBlank(psbcBatchFileBo.getPlanpaidi())
                ?psbcBatchFileBo.getPlanpaidi():"0";
        //实还罚息
        String realPenalty = StringUtils.isNotBlank(psbcBatchFileBo.getPlanpaidw())?
                psbcBatchFileBo.getPlanpaidw():"0";
        //实还保费
        String realInsuFee = "0";
        //实还滞纳金
        String realOverDueFee ="0";
        //实还提现手续费
        String repayEarlySettleFee = StringUtils.isNotBlank(psbcBatchFileBo.getPlanpaidf())?
                psbcBatchFileBo.getPlanpaidf():"0";

        List<StagePlanRepayComponent> components = new ArrayList<>();
        log.info("psbcxj批扣通知调用repayEngine-extInfoMap buildRepayInfoMap请求参数：{}", JSONObject.toJSONString(psbcBatchFileBo));

        // 本金
        RepayComponentInfo principal = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.PRINCIPAL)
                .repayAmount(Integer.valueOf(repayPrincipal))
                .totalAmount(Integer.valueOf(repayPrincipal))
                .build();
        // 利息
        RepayComponentInfo fee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.FEE)
                .repayAmount(Integer.valueOf(repayInt))
                .totalAmount(Integer.valueOf(repayInt))
                .build();
        // 罚息
        RepayComponentInfo interest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.INTEREST)
                .repayAmount(Integer.valueOf(realPenalty))
                .totalAmount(Integer.valueOf(realPenalty))
                .build();
        // 总额
        RepayComponentInfo amount = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.AMOUNT)
                .repayAmount(Integer.valueOf(repayAmount))
                .totalAmount(Integer.valueOf(repayAmount))
                .build();
        // 提前结清手续费
        RepayComponentInfo earlySettleFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.EARLY_SETTLE_FEE)
                .repayAmount(Integer.valueOf(repayEarlySettleFee))
                .totalAmount(Integer.valueOf(repayEarlySettleFee))
                .build();

        RepayComponentInfo compoundInterest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.COMPOUND_INTEREST).repayAmount(0).totalAmount(0).build();
        RepayComponentInfo warrantyFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.WARRANTY_FEE).repayAmount(Integer.valueOf(realInsuFee)).totalAmount(Integer.valueOf(realInsuFee)).build();
        RepayComponentInfo leftAmount = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.LATE_FEE).repayAmount(Integer.valueOf(realOverDueFee)).totalAmount(Integer.valueOf(realOverDueFee)).build();

        components.add(StagePlanRepayComponent.builder()
                .stageNo(Integer.valueOf(repayStage))
                .stageOrderNo(order.getStageOrderNo())
                .repayComponentInfoList(Lists.newArrayList(principal, fee, interest, compoundInterest, warrantyFee, amount, earlySettleFee, leftAmount))
                .build());

        extInfoMap.put("stagePlanComponentList", JSONObject.toJSONString(components));
        log.info("psbcxj批扣通知调用repayEngine-extInfoMap请求参数：{}", JSONObject.toJSONString(extInfoMap));

        return extInfoMap;
    }
}
