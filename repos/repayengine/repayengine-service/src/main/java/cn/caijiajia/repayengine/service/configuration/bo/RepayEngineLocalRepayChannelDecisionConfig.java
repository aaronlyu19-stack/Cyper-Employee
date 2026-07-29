package cn.caijiajia.repayengine.service.configuration.bo;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.REUtils;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;

import java.util.Set;

/**
 * 本地还款渠道决策配置
 *
 * @author liMingLiang
 * @date 2021/1/5
 */
@Data
public class RepayEngineLocalRepayChannelDecisionConfig {

    /**
     * 需要进行决策的bank-assetId set
     */
    Set<String> bankAssetIdSet;

    /**
     * 正常决策结果
     */
    private RepayChannelStrategyResp normalStrategyResp;

    /**
     * 补扣决策结果
     */
    private RepayChannelStrategyResp bkStrategyResp;

    /**
     * 蚁盾降级用决策结果
     */
    private RepayChannelStrategyResp downgradingStrategyResp;

    /**
     * 蚁盾降级时，获取默认蚁盾决策结果
     * 要求必须获取到
     */
    public static RepayChannelStrategyResp satetyFetchDowngradingStrategyResp(Configs configs, String compensator) {
        RepayEngineLocalRepayChannelDecisionConfig decisionConfig = configs.getRepayEngineLocalRepayChannelDecisionConfig();
        if (decisionConfig == null || decisionConfig.getDowngradingStrategyResp() == null) {
            throw REExceptionUtils.newClientException(ErrorCode.DOWNGRADING_DECISION_RESULT_NOT_FOUND);
        }
        RepayChannelStrategyResp strategyResp = decisionConfig.getDowngradingStrategyResp();
        if (MapUtils.isEmpty(strategyResp.getRepayComponentInfoMap())) {
            throw REExceptionUtils.newClientException(ErrorCode.DOWNGRADING_DECISION_RESULT_NOT_FOUND);
        }

        strategyResp.getRepayComponentInfoMap().values().forEach(item -> item.setBizCode(REUtils.calcBkBizCode(compensator)));
        return strategyResp;
    }

    public static boolean useLocalRoute(BankEnum assetBank, String assetId, RepayEngineLocalRepayChannelDecisionConfig config) {
        if (assetBank == null || assetId == null || config == null) {
            return false;
        }
        if (CollectionUtils.isEmpty(config.getBankAssetIdSet()) || config.getNormalStrategyResp() == null || config.getBkStrategyResp() == null) {
            return false;
        }
        return config.bankAssetIdSet.contains(assetBank + CommonConst.CHAR_SEPARATOR_BAR + assetId);
    }

    /**
     * 蚁盾降级时，获取默认蚁盾决策结果
     * 要求必须获取到
     */
    public static RepayChannelStrategyResp satetyFetchStrategyResp(Configs configs, String bizCode) {
        RepayEngineLocalRepayChannelDecisionConfig decisionConfig = configs.getRepayEngineLocalRepayChannelDecisionConfig();
        if (decisionConfig == null || decisionConfig.getDowngradingStrategyResp() == null) {
            throw REExceptionUtils.newClientException(ErrorCode.DOWNGRADING_DECISION_RESULT_NOT_FOUND);
        }
        RepayChannelStrategyResp strategyResp = decisionConfig.getDowngradingStrategyResp();
        if (MapUtils.isEmpty(strategyResp.getRepayComponentInfoMap())) {
            throw REExceptionUtils.newClientException(ErrorCode.DOWNGRADING_DECISION_RESULT_NOT_FOUND);
        }

        strategyResp.getRepayComponentInfoMap().values().forEach(item -> item.setBizCode(bizCode));
        return strategyResp;
    }
}
