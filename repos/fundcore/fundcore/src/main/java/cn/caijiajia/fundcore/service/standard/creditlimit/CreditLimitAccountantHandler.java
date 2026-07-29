package cn.caijiajia.fundcore.service.standard.creditlimit;

import cn.caijiajia.fundcore.aspect.retry.RetryLimit;
import cn.caijiajia.fundcore.bo.creditlimit.CreditLimitAccountantContext;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Component
public class CreditLimitAccountantHandler {
    @Autowired
    private List<CreditLimitAccountant> creditLimitAccountants;

    @Async(value = "commonThreadPoolExecutor")
    @RetryLimit
    public void handle(CreditLimitAccountantContext context) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(context.getMBank());
            CreditLimitAccountant creditLimitAccountant = creditLimitAccountants.stream()
                    .sorted(Comparator.comparingInt(CreditLimitAccountant::orderBy))
                    .filter(accountant -> accountant.offer(context))
                    .findFirst()
                    .orElse(null);
            creditLimitAccountant.calculate(context);
        } catch (Exception e) {
            log.warn("授信额度变更异常:{}", JSON.toJSONString(context), e);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
