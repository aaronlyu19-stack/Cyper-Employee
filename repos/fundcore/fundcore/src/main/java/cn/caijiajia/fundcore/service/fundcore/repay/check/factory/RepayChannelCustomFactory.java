package cn.caijiajia.fundcore.service.fundcore.repay.check.factory;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Created by zhanghao on 2019/6/27.
 */
@Slf4j
@Component
public class RepayChannelCustomFactory implements ApplicationContextAware {

    private final static Map<BankEnum, IRepayChannelCustom> repayChannelCustomMap = new ConcurrentHashMap<>();

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, IRepayChannelCustom> services = applicationContext.getBeansOfType(IRepayChannelCustom.class);
        services.values().forEach(service -> repayChannelCustomMap.putIfAbsent(service.getBank(), service));
    }

    /**
     * 执行获取还款渠道
     *
     * @param bank
     * @param repayReq
     * @param resultMap
     * @return
     */
    public RepayChannelEnum execute(String bank, PreRepayReq repayReq, Map<String, Integer> resultMap) {
        return Optional.ofNullable(repayChannelCustomMap.get(BankEnum.valueOf(bank)))
                .map(service -> service.getRepayChannel(repayReq, resultMap)).orElse(null);
    }
}
