package cn.caijiajia.fundcore.service.fundcore.jointloan;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 联合贷个性化流程工厂
 *
 * @author huchen
 * @date 2025/07/28
 */
@Component
public class JointLoanTradePersonalFactory {

    @Resource
    private JointLoanTradeDefaultService jointLoanTradeDefaultService;
    private final static Map<String, IJointLoanTradePersonalService> jointLoanTradePersonalMap = new ConcurrentHashMap<>();

    /**
     * 联贷贸交易个性化工厂
     *
     * @param jointLoanTradePersonalList 联贷贸交易个性化工厂
     */
    public JointLoanTradePersonalFactory(List<IJointLoanTradePersonalService> jointLoanTradePersonalList) {
        jointLoanTradePersonalList.forEach(service -> jointLoanTradePersonalMap.putIfAbsent(service.getBank(), service));
    }

    /**
     * 查找对应的实现
     *
     * @param bank bank
     * @return {@link IJointLoanTradePersonalService }
     */
    public IJointLoanTradePersonalService findConcreteService(String bank) {
        return jointLoanTradePersonalMap.getOrDefault(bank, jointLoanTradeDefaultService);
    }
}
