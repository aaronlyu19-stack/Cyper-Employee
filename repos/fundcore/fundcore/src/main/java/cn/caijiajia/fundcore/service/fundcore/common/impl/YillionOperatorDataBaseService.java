package cn.caijiajia.fundcore.service.fundcore.common.impl;


import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;


/**
 * 亿联三方分账成功之后，异步拉起还款通知业务流
 */
@Slf4j
@Service
public class YillionOperatorDataBaseService extends OperatorDataBaseAdapter {

    private static final String YILLION_REPAY_NOTIFY = "yillion_repay_notify";

    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public void doAfterRepayOver(ProcessContext context) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        RepayResult repayResult = repayTransBo.getRepayResult();
        log.info("yillion还款通知入口：{}", JSONObject.toJSONString(repayTransBo));

        //还款失败的过滤
        if (!StatusEnum.SUCCESS.name().equals(repayResult.getStatus().name())){
            return;
        }
        TransLog transLog = transLogService.selectTransLogByBizSerial(repayTransBo.getBizSerial());

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());

        // 构造通知请求
        RepayReq repayReq = RepayReq.builder()
                .orderNo(transLog.getStageOrderNo())
                .uid(transLog.getUid())
                .cardNo(transLog.getCardNo())
                .build();

        // 创建异步业务流
        String bizSerial = UUID.randomUUID().toString();
        JSONObject dataJson = new JSONObject();
        bizFlowFactory.createBizFlow(YILLION_REPAY_NOTIFY,
                bizSerial,
                Maps.newHashMap(),
                RepayTransBo.builder()
                        .uid(transLog.getUid())
                        .bizSerial(bizSerial)
                        .dataJson(dataJson)
                        .repayResult(repayResult)
                        .bank(repayTransBo.getBank())
                        .assetId(stageOrder.getAssetId())
                        .orderNo(stageOrder.getStageOrderNo())
                        .loanNo(stageOrder.getLoanReceiptNo())
                        .online(Boolean.TRUE)
                        .repayReq(repayReq)
                        .stageNoList(IntStream.range(transLog.getBeginStage(), transLog.getEndStage() + 1)
                                .boxed().collect(toList()))
                        .build());
    }

//    @Override
//    public String getBank() {
//        return BankEnum.YILLION.name();
//    }
}
