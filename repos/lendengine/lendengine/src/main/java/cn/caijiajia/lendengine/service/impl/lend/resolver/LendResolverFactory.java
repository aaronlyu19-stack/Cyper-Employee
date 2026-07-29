package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.resolver.ILendResolver;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 18:32
 * @Description:
 */
@Component
public class LendResolverFactory {

    private static final Map<String, ILendResolver> RESOLVERS = new HashMap<>();

    @Resource(name = "btLendResolver")
    private BTLendResolver btLendResolver;

    @Resource(name = "cashLendResolver")
    private CashLendResolver cashLendResolver;

    @Resource(name = "enjoyPayResolver")
    private EnjoyPayResolver enjoyPayResolver;

    @Resource(name = "flashPayResolver")
    private FlashPayResolver flashPayResolver;

    @Resource(name = "commonCashResolver")
    private CommonCashResolver commonCashResolver;

    @Resource(name = "imprestLendResolver")
    private ImprestLendResolver imprestLendResolver;

    @Resource(name = "assetLendResolver")
    private AssetLendResolver assetLendResolver;

    @Resource(name = "flashPayEmployeeResolver")
    private FlashPayEmployeeResolver flashPayEmployeeResolver;

    @Resource(name = "preloanLendResolver")
    private PreloanLendResolver preloanLendResolver;

    @Autowired
    private AlLendResover alLendResover;

    @Autowired
    private LendengineFunctions lendengineFunctions;

    @PostConstruct
    public void start() {
        RESOLVERS.put(BizTypeCode.BALANCE_TRANSFER.name(), btLendResolver);
        RESOLVERS.put(BizTypeCode.CASH.name(), cashLendResolver);
        RESOLVERS.put(BizTypeCode.TRIAL_FUND.name(), commonCashResolver);
        RESOLVERS.put(BizTypeCode.HUGE_LOAN.name(), commonCashResolver);
        RESOLVERS.put(BizTypeCode.ENJOY_PAY.name(), enjoyPayResolver);
        RESOLVERS.put(BizTypeCode.FLASH_PAY.name(), flashPayResolver);
        RESOLVERS.put(BizTypeCode.HUGE_LOAN_OFFLINE.name(), commonCashResolver);
        RESOLVERS.put(BizTypeCode.BUSINESS_LOAN.name(), commonCashResolver);
        RESOLVERS.put(BizTypeCode.HB_IMPREST.name(), imprestLendResolver);
        RESOLVERS.put(BizTypeCode.API_ASSET.name(), assetLendResolver);
        RESOLVERS.put(BizTypeCode.API_LIGHT.name(), alLendResover);
        RESOLVERS.put(BizTypeCode.FLASH_PAY_EMPLOYEE.name(), flashPayEmployeeResolver);
        RESOLVERS.put(LendTypeCode.PRELOAN.name(), preloanLendResolver);
    }

    public ILendResolver getResolver(BizTypeCode bizType, LendTypeCode lendType) throws CjjServerException {
        Args.notNull(bizType, "bizType");
        // 预借款特殊的提交逻辑
        String key = lendType != LendTypeCode.PRELOAN ? bizType.name() : lendType.name();
        ILendResolver resolver = RESOLVERS.get(lendengineFunctions.revertBizType(key));
        if (resolver == null) {
            throw ExceptionUtils.innerError(String.format("意外的没有找到%s的resolver实现类：", bizType));
        }
        return resolver;
    }

}
