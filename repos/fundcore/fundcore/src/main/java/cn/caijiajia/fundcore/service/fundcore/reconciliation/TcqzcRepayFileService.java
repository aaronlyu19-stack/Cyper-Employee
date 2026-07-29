package cn.caijiajia.fundcore.service.fundcore.reconciliation;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.ErrorResponse.PARSE_FILE_ERR_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.PARSE_FILE_ERR_MSG;

/**
 * Created by huangshimin on 2021-04-09.
 */
@Slf4j
@Service
public class TcqzcRepayFileService extends LightFundStagePlanService {
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Override
    public boolean handleRepayPlanFile(String localPath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(localPath))) {
            String line ="";
            while ((line = reader.readLine()) != null) {
                anslysisTcqzcRepayFile(line);
            }
        } catch (Exception e) {
            log.warn("{}读取本地文件失败", DbKeyThreadlocalStore.getBankThreadLocal(), e);
        }
        return false;
    }

    private void anslysisTcqzcRepayFile(String line) {
        JSONObject jsonObject = JSONObject.parseObject(line);
        String loanNo = jsonObject.getString("loanNo");
        String repayNo = jsonObject.getString("repayNo");
        String repayMode = jsonObject.getString("repayMode");
        String repayStage = jsonObject.getString("repayStage");
        Integer repayStartStage=1;
        String repaidDate = jsonObject.getString("repaidDate");
        String repayAmout = jsonObject.getString("repayAmout");
        String repayStatus = jsonObject.getString("repayStatus");
        log.info("anslysisTcqzcRepayFile jsonObject，{}",jsonObject);
        if(StringUtils.isEmpty(loanNo)){
            log.warn("anslysisTcqzcRepayFile loanNo is empty,{}",line);
            return;
        }
        TransLog transLogExists = transLogService.findTransLogByBizSerial(repayNo);
        if (transLogExists != null&&StringUtils.isNotBlank(transLogExists.getBizSerial())) {
            log.warn("anslysisTcqzcRepayFile repayNo is Already exists ,{}",loanNo);
            return;
        }
        StageOrder stageOrder=stageOrderService.getStageOrderLoanReceiptNo(loanNo);
        if(stageOrder==null){
            log.warn("anslysisTcqzcRepayFile stageOrder is null,{}",loanNo);
            return;
        }
        List<StagePlan> stagePlans=stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
//        log.warn("anslysisTcqzcRepayFile-stagePlans,{}",JSONObject.toJSON(stagePlans));
        if(StringUtils.isBlank(repayStage)){
            if(Optional.ofNullable(stagePlans).isPresent()) {
                List<StagePlan> stagePlans1=stagePlans.stream().filter(o -> StagePlanStatusEnum.LENDING.name().equals(o.getFundStatus())).collect(Collectors.toList());
                if(Optional.ofNullable(stagePlans1).isPresent()&&!stagePlans1.isEmpty()){
                    repayStartStage=stagePlans.stream()
                            .filter(o -> StagePlanStatusEnum.LENDING.name().equals(o.getFundStatus()))
                            .min((o1, o2) -> o1.getStageNo() - o2.getStageNo()).get().getStageNo();
                }
            }
            log.info("anslysisTcqzcRepayFile-repayStartStage{}",JSONObject.toJSONString(repayStartStage));
        }
        TransLog transLogResult= transLogService.getRepayTransLogsByStageOrder(stageOrder.getStageOrderNo(),StringUtils.isNotBlank(repayStage)?Integer.valueOf(repayStage):repayStartStage);
        if(transLogResult!=null){
            log.info("anslysisTcqzcRepayFile stageOrder is not BATCH_DEDUCT{}",JSONObject.toJSONString(transLogResult));
            return;
        }

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        try{
            TransLog transLog = new TransLog();
            transLog.setUid(stageOrder.getUid());
            transLog.setTransType(TransType.BATCH_DEDUCT.name());
            transLog.setSubTransType(TransType.BATCH_DEDUCT.name());
            transLog.setResult(transfStatus(repayStatus));
            transLog.setMerchDate(formatter.parse(repaidDate));
            transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            transLog.setRespInfo(JSONObject.toJSONString(jsonObject));
            transLog.setDeductChannel(DbKeyThreadlocalStore.getBankThreadLocal());
            transLog.setStageOrderNo(stageOrder.getStageOrderNo());
            transLog.setAmount(Integer.valueOf(repayAmout));
            transLog.setBizSerial(repayNo);
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setBeginStage(repayStage!=null?Integer.valueOf(repayStage):repayStartStage);
            transLog.setEndStage(repayStage!=null?Integer.valueOf(repayStage):stageOrder.getTotalStage());
//            log.info("anslysisTcqzcRepayFile transLog，{}",JSONObject.toJSONString(transLog));
//            RepayApplySubmitReq applySubmitReq=buildSubmitReq(repayNo, stageOrder, RepayResult.builder().repayNo(repayNo).repayAmount(Long.valueOf(repayAmout)).build(), jsonObject);
//            RepayApplySubmitResp repayApplySubmitResp=sendRepayMsgToRe(applySubmitReq);
//            if(Optional.ofNullable(repayApplySubmitResp).isPresent()){
//                transLog.setMessage(repayApplySubmitResp.getStatus().name()+":"+repayApplySubmitResp.getDesc());
//            }else{
//                transLog.setMessage("[sendRepayMsgToRe轻资产调用RE入账异常]");
//            }
            transLogService.batchInsertBatchDeductData(transLog);
//            log.info("anslysisTcqzcRepayFile repayApplySubmitResp，{}",JSONObject.toJSONString(repayApplySubmitResp));
        }catch (Exception e){
            log.warn("anslysisTcqzcRepayFile-Exception,{}",e);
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
     * @param jsonObject
     * @return
     */
    private RepayApplySubmitReq buildSubmitReq(String bizSerial, StageOrder order, RepayResult result, JSONObject jsonObject) {
        log.info("同程批扣通知调用repayEngine-repayApply请求参数：{},{}", JSONObject.toJSONString(result),jsonObject);

        RepayApplySubmitReq req = RepayApplySubmitReq.builder()
                .uid(order.getUid())
                .bizSerial(bizSerial)
                .repayAmount(result.getRepayAmount().intValue())
                .repayType(RepayType.BY_STAGE_PLAN)
                .payItemList(buildPayItemList(result))
                .stagePlanItemList(null)
                .repayWay(RepayWay.AUTO_DEDUCT)
                .extInfoMap(buildRepayInfoMap(order, jsonObject))
                .requestSource("TCQZCCHANNEL")
                .build();
        log.info("同程批扣通知调用repayEngine.repayApply请求参数：{}", JSONObject.toJSONString(req));
        return req;
    }
    private List<RepayApplySubmitReq.PayItem> buildPayItemList(RepayResult result) {
        log.info("同程批扣通知调用repayEngine-buildPayItemList请求参数：{}", JSONObject.toJSONString(result));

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
     * @param jsonObject
     * @return
     */
    private Map<String, String> buildRepayInfoMap(StageOrder order, JSONObject jsonObject) {
        Map<String, String> extInfoMap = new HashMap<>(1);
        String repayAmount = StringUtils.isNotBlank(jsonObject.getString("repayAmout"))?jsonObject.getString("repayAmout"):"0";
                //总金额
        String repayStage =StringUtils.isNotBlank(jsonObject.getString("repayStage"))?jsonObject.getString("repayStage"):"0";
                //期数
        String repayPrincipal =StringUtils.isNotBlank(jsonObject.getString("repayPrin"))?
                                    jsonObject.getString("repayPrin"):"0";
                //实还本金
        String repayInt = StringUtils.isNotBlank(jsonObject.getString("repayInt"))
                                    ?jsonObject.getString("repayInt"):"0";
                //实还利息
        String realInstFee =StringUtils.isNotBlank(jsonObject.getString("realInstFee"))?
                                    jsonObject.getString("realInstFee"):"0";
                //实还手续费
        String realSveFee = StringUtils.isNotBlank(jsonObject.getString("realSveFee"))?
                                    jsonObject.getString("realSveFee"):"0";
                //实还服务费
        String realPenalty = StringUtils.isNotBlank(jsonObject.getString("realPenalty"))?
                                    jsonObject.getString("realPenalty"):"0";
                //实还罚息
        String realInsuFee = StringUtils.isNotBlank(jsonObject.getString("realInsuFee"))?
                                    jsonObject.getString("realInsuFee"):"0";
                //实还保费
        String realOverDueFee =StringUtils.isNotBlank(jsonObject.getString("realOverDueFee"))?
                                    jsonObject.getString("realOverDueFee"):"0";
                //实还滞纳金
        String repayEarlySettleFee = StringUtils.isNotBlank(jsonObject.getString("realAdvanceSveFee"))?
                                    jsonObject.getString("realAdvanceSveFee"):"0";
                //实还提现手续费
        List<StagePlanRepayComponent> components = new ArrayList<>();
        log.info("同程批扣通知调用repayEngine-extInfoMap buildRepayInfoMap请求参数：{}", JSONObject.toJSONString(jsonObject));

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
        log.info("同程批扣通知调用repayEngine-extInfoMap请求参数：{}", JSONObject.toJSONString(extInfoMap));

        return extInfoMap;
    }
}
