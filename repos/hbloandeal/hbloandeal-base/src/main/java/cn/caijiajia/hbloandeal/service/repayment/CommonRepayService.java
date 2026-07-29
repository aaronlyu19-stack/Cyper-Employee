package cn.caijiajia.hbloandeal.service.repayment;

import cn.caijiajia.bankgateway.common.req.CanRepayReq;
import cn.caijiajia.bankgateway.common.resp.CanRepayResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.service.PendingRepaymentService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * Created by huchaofeng on 2017/5/21.
 */
@Component
@Slf4j
public class CommonRepayService{

    @Autowired
    private LoanOrderFeignClientProxy loanStagePlanDelegator;

    @Autowired
    private CommonService commonService;

    @Resource
    private TransLogService transLogService;

    @Autowired
    private PendingRepaymentService pendingRepaymentService;

    @Autowired
    private Configs configs;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    public void initStageRepaymentInfoTransLogExtend(List<String> stagePlanNoList){
        List<Map<String,String>> valueMapList = Lists.newArrayList();
        for (String planNo : stagePlanNoList) {
            StagePlanResp stagePlanResp = loanStagePlanDelegator.getRepayInfoStagePlan(planNo);
            Integer repayAmount = stagePlanResp.getLeftAmount();
            if(commonService.isSeamless(stagePlanResp.getBank())) {
                BankStageOrderBo bankGatewayOrder = pendingRepaymentService.getStageOrderFromBankGateway(stagePlanResp.getBank(), stagePlanResp.getOrderNo());
                BankStagePlanBo currentStagePlanBo = pendingRepaymentService.getSamePlanByStageNo(stagePlanResp.getStageNo(), bankGatewayOrder.getStagePlans());
                BankStagePlanBo lastStagePlanBo = pendingRepaymentService.getSamePlanByStageNo(bankGatewayOrder.getStagePlans().size(), bankGatewayOrder.getStagePlans());  //最后一期
                if (planNo.equals(lastStagePlanBo.getStagePlanNo())){
                    repayAmount = bankGatewayOrder.getAmount();
                } else {
                    repayAmount = currentStagePlanBo.getTotalAmount();
                }
            }
            Map<String,String> valueMap = Maps.newHashMap();
            valueMap.put("amount",repayAmount.toString());
            valueMap.put("stage",stagePlanResp.getStageNo().toString());
            valueMap.put("stageOrderNo",stagePlanResp.getOrderNo());
            valueMap.put("totalStage",stagePlanResp.getStageTotal().toString());
            valueMapList.add(valueMap);
        }
        transLogService.insertStageRepaymentInfoTransLogExtend(JSONArray.toJSONString(valueMapList));
    }



    public boolean canEarlySettle(String bank,String orderNo){
        CanRepayReq canEarlySettleReq = CanRepayReq.builder()
                .bank(bank)
                .stageOrderNo(orderNo)
                .build();
        CanRepayResp canEarlySettleResp = bankGatewayProxyService.canRepay(canEarlySettleReq);
        if(canEarlySettleResp != null){
            return canEarlySettleResp.getCanEarlySettle();
        }
        return true;
    }

    public boolean canRepay(String bank,String orderNo,Integer stage){
        if(configs.getEarlyRepayBankNameList() != null && configs.getEarlyRepayBankNameList().contains(bank)){
            CanRepayReq canRepayReq = CanRepayReq.builder()
                    .bank(bank)
                    .stageOrderNo(orderNo)
                    .stage(stage)
                    .build();
            CanRepayResp canRepayResp = bankGatewayProxyService.canRepay(canRepayReq);
            if(canRepayResp != null){
                return canRepayResp.getStageCanRepay();
            }
        }
        return true;
    }
}
