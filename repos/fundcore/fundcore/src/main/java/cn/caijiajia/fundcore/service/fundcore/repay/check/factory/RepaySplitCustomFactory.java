package cn.caijiajia.fundcore.service.fundcore.repay.check.factory;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepaySplitCustom;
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
 * Created by zhanghao on 2019/6/26.
 */
@Slf4j
@Component
public class RepaySplitCustomFactory implements ApplicationContextAware {

    private final static Map<BankEnum, IRepaySplitCustom> repaySplitCustomMap = new ConcurrentHashMap<>();

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, IRepaySplitCustom> services = applicationContext.getBeansOfType(IRepaySplitCustom.class);
        services.values().forEach(service -> repaySplitCustomMap.putIfAbsent(service.getBank(), service));
    }

    public Boolean execute(String bank, PreRepayReq repayReq, Map<String, Integer> resultMap) {
        return Optional.ofNullable(repaySplitCustomMap.get(BankEnum.valueOf(bank)))
                .map(service -> service.canSplit(repayReq, resultMap)).orElseGet(() -> false);
    }
}
