package cn.caijiajia.repayfront.factory;

import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.service.IRepayRuleQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 还款规则查询工厂类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/25
 */
@Component
public class RepayRuleQueryFactory {

    @Autowired
    private List<IRepayRuleQueryService> repayRuleQueryServiceList;

    /**
     * 获取与给定还款方式和资产属性对应的还款规则查询服务。
     *
     * @param repayWay        指定的还款方式。
     * @param assetsAttribute 指定的资产属性。
     * @return 返回符合条件的还款规则查询服务接口实例。
     */
    public Optional<IRepayRuleQueryService> getRepayRuleQueryService(RepayWay repayWay, String assetsAttribute) {
        // 通过流处理，筛选出支持指定还款方式和资产属性的还款规则查询服务，并返回第一个匹配项
        return repayRuleQueryServiceList.stream()
                .filter(repayRuleQueryService -> repayRuleQueryService.isRepayRuleExist(repayWay, assetsAttribute))
                .findFirst();
    }

}
