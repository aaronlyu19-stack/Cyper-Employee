package cn.caijiajia.repayfront.service.impl.repayruleeval;

import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.service.IRepayRuleEvaluationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 针对国民信托、西藏信托对客打开提前还当期功能灰度验证
 * 灰度内用户默认支持
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/13
 */
@Slf4j
@Service
public class EarlyRepayEvaluationImpl implements IRepayRuleEvaluationService {

    @Autowired
    private Configs configs;

    /**
     * 判断指定的资产ID和用户ID是否在提前还款灰度测试范围内。
     *
     * @param repayWay 还款方式。此参数在方法实现中未使用，但可能用于未来扩展。
     * @param assetId  资产ID，用于识别特定的资产。
     * @param uid      用户ID，用于识别特定的用户。
     * @return 如果指定的资产ID和用户ID在提前还款灰度测试范围内，则返回true；否则返回false。
     */
    @Override
    public boolean inGray(RepayWay repayWay, String assetId, String uid) {
        // 获取配置中关于提前还款灰度测试的资产ID列表
        final Map<String, List<String>> orderEarlyRepayGrayAssetId = configs.getFeecalculatorOrderEarlyRepayGrayAssetId();
        if (orderEarlyRepayGrayAssetId.containsKey(assetId)) {
            final List<String> uidList = orderEarlyRepayGrayAssetId.get(assetId);
            if (CollectionUtils.isEmpty(uidList)) {
                return true;
            }
            // 检查用户ID是否以灰度测试范围内任一用户ID开头
            return uidList.stream().anyMatch(uid::startsWith);
        }
        return false;
    }

    /**
     * 对还款规则进行评估和处理。
     *
     * @param repayRuleBo 还款规则对象，包含还款相关的规则信息。
     * @return 返回经过评估处理后的还款规则对象。
     */
    @Override
    public RepayRuleBo evaluation(RepayRuleBo repayRuleBo) {
        // 设置提前还款标志为false
        repayRuleBo.setEarlyRepay(false);
        log.info("earlyRepay evaluated false by gray");
        return repayRuleBo;
    }
}
