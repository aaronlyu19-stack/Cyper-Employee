package cn.caijiajia.hbloandeal.service;


import cn.caijiajia.hbloandeal.bo.LendLogMonitorBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.lendengine.common.bo.StrategyItemBo;
import cn.caijiajia.lendengine.common.resp.LendStrategyResp;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.caijiajia.hbloandeal.common.LogMonitorUtil.*;


/**
 *
 * @author: gyk
 * @date: 2021/08/04
 * @describle:反欺诈账户安全日志记录
 **/
@Slf4j
@Service
public class AntiFraudRecordService {

    @Autowired
    private Configs configs;


    @Autowired
    private LogMonitorService logMonitorService;


    /** 记录le策略的返回内容，耗时*/
    public void sendCommonMsg(LendStrategyResp resp, long time){
        Map<String,Object> result = Maps.newHashMap();
        Map<String, String> lendApiCostConfig = configs.getLendApiCostConfig();
        //获取接口默认响应超时时间
        String intervalStr = lendApiCostConfig.get("dealLendTrade") == null? "3000" : lendApiCostConfig.get("dealLendTrade");
        Long threshold = Long.valueOf(intervalStr);
        if (null != resp && CollectionUtils.isNotEmpty(resp.getExecuteItems())){
            StrategyItemBo itemBo = resp.getExecuteItems().get(0);
            result.putAll(itemBo.getExtMap());
            result.put("itemCode",itemBo.getItemCode());
            result.put("remark",itemBo.getRemark());
            result.put("lendStrategyInterval",time);
            if (time > threshold){
                result.put("times",1);
            }
            MetricsLogger.logJson(HBLOANDEAL_LEND_STRATEGY_INTERVAL, result);
        }else {
            result.put("remark","接口返回为空");
            result.put("lendStrategyInterval",time);
            if (time > threshold){
                result.put("times",1);
            }
            MetricsLogger.logJson(HBLOANDEAL_LEND_STRATEGY_INTERVAL, result);
        }
    }

    /** 记录le策略的返回异常*/
    public void sendLendStrategyExceptionMsg(Exception ex, String result){
        LendLogMonitorBo bo  = new LendLogMonitorBo();
        bo = (LendLogMonitorBo)logMonitorService.initExceptionMsg(ex,result,bo);
        bo.setApiName("getLendTradeStrategy");
        bo.setTimes(1);
        MetricsLogger.logJson(HBLOANDEAL_LEND_STRATEGY_EXCEPTION, JSON.toJSON(bo));
    }

    /** 记录le预借款路由的返回异常*/
    public void sendPreLendRouteExceptionMsg(Exception ex, String result){
        LendLogMonitorBo bo  = new LendLogMonitorBo();
        bo = (LendLogMonitorBo)logMonitorService.initExceptionMsg(ex,result,bo);
        bo.setApiName("lendRoute");
        bo.setTimes(1);
        MetricsLogger.logJson(HBLOANDEAL_PRE_LEND_ROUTE_EXCEPTION, JSON.toJSON(bo));
    }

    /** 记录le预借款提交的返回异常*/
    public void sendPreLendConfirmExceptionMsg(Exception ex, String result){
        LendLogMonitorBo bo  = new LendLogMonitorBo();
        bo = (LendLogMonitorBo)logMonitorService.initExceptionMsg(ex,result,bo);
        bo.setApiName("confirmLend");
        bo.setTimes(1);
        MetricsLogger.logJson(HBLOANDEAL_PRE_LEND_CONFIRM_EXCEPTION, JSON.toJSON(bo));
    }

}
