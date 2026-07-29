package cn.caijiajia.fundcore.service.standard.credit.check;

import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.standard.bo.CreditBeforeCheckResult;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CREDIT_CHECK_STATUS;

/**
 * 授信前置检查
 *
 * @author zengxiaojie
 */
@Service
public class CreditCheckByStrategyService {

    @Autowired
    private List<CreditBeforeCheckService> creditBeforeCheckServices;

    /**
     * 授信前置检查
     * @param lendTransBo 放款上下文
     * @param creditCheckAllItems 授信检查项
     * @return 授信检查结果
     */
    public List<CreditBeforeCheckResult> creditCheck(LendTransBo lendTransBo, List<SparklingStrategyOutBo.CreditCheckItem> creditCheckAllItems) {
        // 针对在 FundStandardCreditStrategyHandlerProcess 中检查协议号失败的场景，无需继续执行授信流程，直接返回失败结果
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        if (lendResult != null && StatusEnum.FAIL.equals(lendResult.getStatus())) {
            List<CreditBeforeCheckResult> checkResults = new ArrayList<>();
            Map<String, Object> resultFacts = new HashMap<>();
            resultFacts.put(FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
            checkResults.add(CreditBeforeCheckResult.builder()
                    .checkItemName("lendStatus")
                    .resultFacts(resultFacts)
                    .message(lendResult.getRetMsg())
                    .needChangeCreditStatus(YesNoEnum.NO)
                    .build());
            return checkResults;
        }

        return getCreditBeforeCheckResults(lendTransBo, creditCheckAllItems);
    }

    /**
     * 获取授信检查结果
     * @param lendTransBo 放款上下文
     * @param creditCheckAllItems 授信检查项
     * @return 授信检查结果
     */
    private List<CreditBeforeCheckResult> getCreditBeforeCheckResults(LendTransBo lendTransBo, List<SparklingStrategyOutBo.CreditCheckItem> creditCheckAllItems) {
        // 获取启用的授信检查项
        Map<String, SparklingStrategyOutBo.CreditCheckItem> creditCheckItemMap = creditCheckAllItems.stream()
                .filter(SparklingStrategyOutBo.CreditCheckItem::isEnableCheck)
                .collect(Collectors.toMap(SparklingStrategyOutBo.CreditCheckItem::getCheckItem, Function.identity()));

        // 根据授信检查项找到对应的检查类
        List<CreditBeforeCheckService> checkServices = creditBeforeCheckServices.stream()
                .filter(creditBeforeCheckService -> !ObjectUtils.isEmpty(creditCheckItemMap.get(creditBeforeCheckService.getCheckItemName())))
                .map(creditBeforeCheckService -> {
                    creditBeforeCheckService.setSortOrder(creditCheckItemMap.get(creditBeforeCheckService.getCheckItemName()).getOrder());
                    creditBeforeCheckService.setFailHandler(creditCheckItemMap.get(creditBeforeCheckService.getCheckItemName()).getFailHandler());
                    return creditBeforeCheckService;
                })
                .sorted(Comparator.comparing(CreditBeforeCheckService::getSortOrder))
                .collect(Collectors.toList());

        // 循环调用检查类
        List<CreditBeforeCheckResult> checkResults = checkServices.stream()
                .map(creditBeforeCheckService -> creditBeforeCheckService.check(lendTransBo))
                .collect(Collectors.toList());

        return checkResults;
    }

}
