package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.TradeMsgDto;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static java.util.stream.Collectors.groupingBy;

/**
 * 亿联回调
 *
 * @Author wangjingyuan
 * @Date 2020/6/15 11:32 上午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.YILLION,supportBanks = BankEnum.YLYXBANK)
public class YillionTradeMsgHandlerService extends AbstractTradeMsgHandlerService {

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    private static final String SPLIT_FLAG = "#";

    private static final String FUNDCORE_PAY_OFFLINE_SPLIT = "fundcore_pay_offline_split";

    private static final String YILLION_REPAY_NOTIFY = "yillion_repay_notify";

    private static final String OFFLINE_REPAY = "OFFLINE_REPAY";

    /**
     * 创建trans_log
     * 仅记录线下还款transLog
     *
     * @param tradeMsgDto
     */
    @Override
    public void createTransLog(TradeMsgDto tradeMsgDto) {
        if (tradeMsgDto.getIncomeSerial() != null) {
            String incomeSerial = tradeMsgDto.getIncomeSerial();
            String transLogId = tradeMsgDto.getTransLogId();
            String bank = tradeMsgDto.getBank();
            List<TradeMsgDto.RepayDetail> repayDetails = tradeMsgDto.getRepayDetailList();
            // 汇总订单信息
            Map<String, List<Tuple<String, TradeMsgDto.RepayDetail>>> orderMap = repayDetails.stream()
                    .map(repayDetail -> {
                        Tuple<String, TradeMsgDto.RepayDetail> tuple = new Tuple(
                                repayDetail.getStageOrderNo() + SPLIT_FLAG + repayDetail.getStage()
                                , repayDetail);
                        return tuple;
                    })
                    .collect(groupingBy(Tuple::getLeft));
            // 根据订单号插入transLog
            AtomicInteger seqNo = new AtomicInteger(0);
            orderMap.entrySet().stream()
                    .map(entry -> {
                        String orderNo = entry.getKey();
                        Integer amount = entry.getValue().stream()
                                .map(tuple -> tuple.getRight())
                                .map(repayDetail -> repayDetail.getAmount())
                                .reduce(Math::addExact)
                                .orElseThrow(() -> new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, "还款金额计算失败"));
                        List<String> orderNoAndStage = Splitter.on(SPLIT_FLAG).splitToList(orderNo);
                        TransLog transLog = new TransLog();
                        String transSerial = transLogId + "_" + seqNo.getAndIncrement();
                        if (transLogService.selectByPrimaryKey(transSerial) != null) {
                            transSerial = transLogId + "_" + seqNo.getAndIncrement();
                        }
                        transLog.setTransSerial(transSerial);
                        transLog.setBizSerial(transSerial);
                        transLog.setUid(tradeMsgDto.getUid());
                        transLog.setStageOrderNo(orderNoAndStage.get(0));
                        transLog.setTransType(TransType.REPAY.name());
                        transLog.setSubTransType(tradeMsgDto.getBank() + "_" + TranType.OFFLINE_REPAY.toString());
                        transLog.setSerialNo(incomeSerial);
                        transLog.setAmount(amount);
                        transLog.setDeductChannel(tradeMsgDto.getBank());
                        transLog.setBeginStage(Integer.valueOf(orderNoAndStage.get(1)));
                        transLog.setEndStage(Integer.valueOf(orderNoAndStage.get(1)));
                        transLog.setMerchDate(new Date());
                        transLog.setResult(TransResultStatus.SUCCESS.name());
                        transLog.setBank(tradeMsgDto.getBank());
                        if (transLogService.findTransLogByBizSerial(incomeSerial) == TransLogService.EMPTY) {
                            transLogService.insertTransLog(transLog);
                            return transLog;
                        }
                        return null;
                    })
                    .filter(Objects::nonNull)
                    .forEach(transLog ->
                            createBizFlow(bank, transLog, incomeSerial)
                    );
        }

    }

    /**
     * 创建结清业务流
     *
     * @param bank
     * @param transLog
     */
    private void createBizFlow(String bank, TransLog transLog,String incomeSerial) {
        log.info("yillion创建结清业务流，translog = {}",JSONObject.toJSONString(transLog));
        Date now = new Date();
        // 最后一期还款，则创建试算业务流
        String stageOrderNo = transLog.getStageOrderNo();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, transLog.getBeginStage());

        if (stageOrder.getTotalStage() == transLog.getBeginStage()) {
            // 如果资方状态未结清则创建业务流
            if (!StagePlanStatusEnum.PAY_OFF.name().equalsIgnoreCase(stagePlan.getFundStatus())) {
                // 构造还款请求
                RepayReq repayReq = createRepayReq(transLog);

                // 创建异步业务流进行试算
                bizFlowFactory.createBizFlow(FUNDCORE_PAY_OFFLINE_SPLIT,
                        transLog.getBizSerial(),
                        Maps.newHashMap(),
                        RepayTransBo.builder().assetId(stageOrder.getAssetId())
                                .bank(bank)
                                .orderNo(transLog.getStageOrderNo())
                                .loanNo(stageOrder.getLoanReceiptNo())
                                .repayReq(repayReq)
                                // 因线下还款，无法确定最终推送期数，默认使用最后一期期号
                                .stageNoList(Lists.newArrayList(transLog.getBeginStage()))
                                .build()
                );
                //线下提前结清
                if (incomeSerial.startsWith(OFFLINE_REPAY)){
                    createOfflineNotifyFlow(transLog,repayReq,stageOrder,true);
                }
            }
        }
        //线下逾期还款 or 线下正常还款
        else if(incomeSerial.startsWith(OFFLINE_REPAY) && now.after(stagePlan.getRepayDate())){
            RepayReq repayReq = createRepayReq(transLog);
            createOfflineNotifyFlow(transLog,repayReq,stageOrder,false);
        }
    }

    /**
     * 构造还款请求
     */
    private RepayReq createRepayReq(TransLog transLog){
        RepayReq repayReq = RepayReq.builder()
                .orderNo(transLog.getStageOrderNo())
                .uid(transLog.getUid())
                .build();
        return repayReq;
    }

    /**
     * 创建异步还款通知业务流
     * @param transLog
     * @param repayReq
     * @param stageOrder
     * @param settle 是否线下提前结清
     */
    private void createOfflineNotifyFlow(TransLog transLog,RepayReq repayReq,StageOrder stageOrder,Boolean settle){
        String bizSerial = UUID.randomUUID().toString();
        JSONObject dataJson = new JSONObject();
        bizFlowFactory.createBizFlow(YILLION_REPAY_NOTIFY,
                bizSerial,
                Maps.newHashMap(),
                RepayTransBo.builder().assetId(stageOrder.getAssetId())
                        .dataJson(dataJson)
                        .uid(transLog.getUid())
                        .bizSerial(bizSerial)
                        .bank(stageOrder.getFund())
                        .orderNo(transLog.getStageOrderNo())
                        .loanNo(stageOrder.getLoanReceiptNo())
                        .online(Boolean.FALSE)
                        .settle(settle)
                        .repayReq(repayReq)
                        .repayResult(RepayResult.builder().repayAmount(Long.valueOf(transLog.getAmount())).build())
                        .stageNoList(Lists.newArrayList(transLog.getBeginStage()))
                        .build());
    }
}
