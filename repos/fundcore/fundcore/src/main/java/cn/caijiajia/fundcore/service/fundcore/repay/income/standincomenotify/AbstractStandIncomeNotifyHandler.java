package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeHandlerType;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @desc ：标准入账处理器
 * @auth ：majc
 * @date ：2023/9/15
 **/
@Slf4j
@Component
public abstract class AbstractStandIncomeNotifyHandler {

    @Resource
    private DistributedLock distributedLock;
    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected ClearingRepayService clearingRepayService;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private Configs configs;
    @Autowired
    private Map<StandIncomeHandlerType, List<BaseStandIncomeNotifyHandler>> incomeNotifyHandlerMap;

    public void incomeNotify(IncomeNotify incomeNotify) {
        log.info("接到incomeNotify入账消息,{}", JSONObject.toJSONString(incomeNotify));
        String lockKey = incomeNotify.getBank() + ":repayDetail" + incomeNotify.getBizSerial();
        try {
            Map<String, Map<String, String>> mqMaps = configs.getMqNoPerform();
            if (mqMaps != null && mqMaps.containsKey(incomeNotify.getBank())
                    && "false".equalsIgnoreCase(mqMaps.get(incomeNotify.getBank()).get("incomeNotify"))) {
                return;
            }
            distributedLock.lock(lockKey);
            if (CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
                return;
            }
            /**
             * 获取所有的执行器
             * 执行器按照顺序执行， 允许中断，不允许跳
             */
            List<StandIncomeHandlerType> handlerTypes = Arrays.stream(StandIncomeHandlerType.values()).sorted(Comparator.comparingInt(v -> v.getSort())).collect(Collectors.toList());

            StandIncomeNotifyContext context = new StandIncomeNotifyContext();
            context.setIncomeNotify(incomeNotify);
            context.setBank(incomeNotify.getBank());

            for (StandIncomeHandlerType type : handlerTypes) {
//                log.info("StandIncomeNotifyHandler,开始执行对应流程,当前执行器:{},当前上下文:{}", type.name(), JSONObject.toJSONString(context));
                List<BaseStandIncomeNotifyHandler> collect = incomeNotifyHandlerMap.get(type).stream().filter(v -> v.support(context, incomeNotify)).collect(Collectors.toList());
                if (collect.size() > 1) {
                    log.warn("对应StandIncomeNotifyHandler,{}", JSONObject.toJSONString(collect));
                    throw new RuntimeException("入账流程执行器存在多个,请排查");
                }
                BaseStandIncomeNotifyHandler handler = incomeNotifyHandlerMap.get(type).stream().filter(v -> v.ifBase()).findFirst().orElse(null);
                if (handler == null) {
                    log.warn("对应StandIncomeNotifyHandler不存在基础执行器,{}", JSONObject.toJSONString(collect));
                    throw new RuntimeException("入账流程不存在该类型" + type.name() + "基础执行器,请排查");
                }
                if (handler.preCheck(context, incomeNotify)) {
                    handler.execute(context, incomeNotify);
                }
                // 当前执行器判定为流程退出
                if (context.getHandlerExit() != null && context.getHandlerExit().getRight()) {
                    log.warn("StandIncomeNotifyHandler,执行器:{},标记了退出,流程结束", context.getHandlerExit().getLeft().name());
                    return;
                }
            }

        } catch (Exception e) {
            log.warn("StandIncomeNotifyHandler,exception", e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }


}
