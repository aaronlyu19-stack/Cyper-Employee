package cn.caijiajia.fundcore.service.fundcore.credit.handler;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Created by huangshimin on 2024/1/31.
 */
@Component
public class CreditInfoHandlerFactory {

    private static final ConcurrentHashMap<String, AbstractCreditInfoHandler> CREDIT_SERVICE_MAP = new ConcurrentHashMap<>();

    public CreditInfoHandlerFactory(List<AbstractCreditInfoHandler> services) {
        services.forEach(v -> CREDIT_SERVICE_MAP.putIfAbsent(v.getCreditHandlerType(), v));
    }

    public AbstractCreditInfoHandler findCorrectService(CreditHandlerType bizType) {
        AbstractCreditInfoHandler creditInfoHandler = CREDIT_SERVICE_MAP.get(bizType.name());
        if (creditInfoHandler == null) {
            throw new CjjServerException(9999, "未找到对应业务类型" + bizType);
        }
        return creditInfoHandler;
    }
}
