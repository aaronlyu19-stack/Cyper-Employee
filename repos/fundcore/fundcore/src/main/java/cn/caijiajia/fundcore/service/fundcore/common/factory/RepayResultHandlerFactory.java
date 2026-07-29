package cn.caijiajia.fundcore.service.fundcore.common.factory;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.repay.result.IRepayResultService;
import cn.caijiajia.fundcore.service.fundcore.repay.result.impl.CommonRepayResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 还款结果处理服务工厂类，用于根据还款交易对象获取合适的还款结果处理服务实例。
 *
 * @author 黄士民
 * @date 2025/6/8 19:52
 */
@Component
public class RepayResultHandlerFactory {

    /**
     * 通用还款结果处理服务实例，作为默认的还款结果处理服务。
     */
    @Autowired
    private CommonRepayResultService commonRepayResultService;

    /**
     * 还款结果处理服务列表，包含所有实现了 IRepayResultService 接口的服务实例。
     */
    @Autowired
    private List<IRepayResultService> repayResultServiceList;

    /**
     * 根据还款交易对象获取合适的还款结果处理服务实例。
     * 遍历还款结果处理服务列表，找到支持该还款交易对象的服务实例；
     * 若未找到，则返回通用还款结果处理服务实例。
     *
     * @param repayTransBo 还款交易对象，包含还款相关的信息
     * @return 合适的还款结果处理服务实例，如果没有匹配的服务则返回通用服务实例
     */
    public IRepayResultService getRepayResultService(RepayTransBo repayTransBo) {
        // 从还款结果处理服务列表中过滤出支持当前还款交易对象的服务实例
        // 若存在则返回第一个匹配的服务实例，否则返回通用还款结果处理服务实例
        return repayResultServiceList.stream()
                .filter(repay -> repayTransBo != null && repay.support(repayTransBo))
                .findFirst().orElseGet(() -> commonRepayResultService);
    }
}
