package cn.caijiajia.fundcore.service.fundcore.repay.pay.impl;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.deviceInfo.bo.DeviceInfoDetailBo;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 亿联还款通知
 *
 * @author machi
 */

@Service
@Slf4j
public class YillionRepayNotifyService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ObtainDataService obtainDataService;

    public RepayResult doAfterRepayOver(RepayTransBo repayTransBo) {
        log.info("yillion还款通知,repayTransBo = {}", JSONObject.toJSONString(repayTransBo));

        log.info("uid = " + repayTransBo.getUid());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(repayTransBo.getCreditInfoCondition());

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());

        JSONObject dataJson = repayTransBo.getDataJson();
        dataJson.put(GwParamKeyConstant.CREDIT_APPLY_NO, creditInfo.getRsv1()); //授信申请流水号
        dataJson.put(GwParamKeyConstant.APPLY_NO, stageOrder.getTransSerial()); //借款流水号
        dataJson.put(GwParamKeyConstant.CONTRACT_NO, repayTransBo.getOrderNo()); //合同号
        dataJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo()); //资方借据号
        dataJson.put(GwParamKeyConstant.REPAY_NO, repayTransBo.getBizSerial()); //还款申请号

        CardVo cardInfo = obtainDataService.getCardInfo(stageOrder.getLendCardNo());
        DeviceInfoDetailBo deviceInfo = obtainDataService.getUserLatestDeviceInfo(repayTransBo.getUid());
        dataJson.put("card", cardInfo);
        dataJson.put("deviceInfo", deviceInfo);

        // 还款计划列表re
        List<StagePlan> stagePlans = stagePlanService.getStagePlansWithBlobs(repayTransBo.getOrderNo(), repayTransBo.getStageNoList());

        // 还款方式
        String orderType = getOrderType(stagePlans);
        if (repayTransBo.getSettle() != null) {
            dataJson.put("repayType", repayTransBo.getSettle() ? "ADV_SETTLE" : orderType);
        } else {
            dataJson.put("repayType", orderType);
        }
        repayTransBo.setSettle("ADV_SETTLE".equals(orderType));
        repayTransBo.setStagePlans(stagePlans);

        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_NOTIFY, JSONObject.toJSONString(repayTransBo), RepayResult.class);
    }

    private String getOrderType(List<StagePlan> stagePlans) {
        return stagePlanService.settleAdvanceAfterRepayByHb(stagePlans) ? "ADV_SETTLE" :
                stagePlanService.isOverdueAfterRepay(stagePlans.get(0)) ? "REPAY_DEPOSIT" : "REPAY_CURR";
    }
}

