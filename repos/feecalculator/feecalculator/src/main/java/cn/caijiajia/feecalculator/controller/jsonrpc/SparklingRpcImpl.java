package cn.caijiajia.feecalculator.controller.jsonrpc;

import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import com.alibaba.fastjson.JSONObject;
import com.googlecode.jsonrpc4j.spring.AutoJsonRpcServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@AutoJsonRpcServiceImpl
@Component
@Slf4j
public class SparklingRpcImpl implements SparklingRpc{

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Override
    public List<BankStagePlan> fundCoreLendTrial(Map<String,Object> map) {
        LoanTrialBo loanTrialBo = JSONObject.parseObject(JSONObject.toJSONString(map), LoanTrialBo.class);
        List<BankStagePlan> bankStagePlans = null;
        try {
            bankStagePlans = bankGateWayClient.queryStageOrderTrialInfo(loanTrialBo);
            int sumPrincipal = bankStagePlans.stream().mapToInt(BankStagePlan::getPrincipal).sum();
            if (sumPrincipal != loanTrialBo.getPrincipal()) {
                LogMonitorUtils.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_DOCKING_ERROR,"试算返回本金与总本金不一致", loanTrialBo);
            }
        } catch (Exception e) {
            log.warn("资方试算调用失败：{}", e.getMessage());
        }
        return bankStagePlans;
    }

    @Override
    public String testJsonRpc(String a) {
        System.out.println("a:" + a);
        return "a:" + a;
    }
}
