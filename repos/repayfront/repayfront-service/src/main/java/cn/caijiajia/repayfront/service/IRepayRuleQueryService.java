package cn.caijiajia.repayfront.service;

import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;

/**
 * <pre>
 * 还款规则查询相关服务
 * 查询
 * 映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/13
 */
public interface IRepayRuleQueryService {

    /**
     * 是否有对应的还款校验规则
     *
     * @param repayWay        还款方式
     * @param assetsAttribute 资金属性
     * @return 是否存在
     */
    Boolean isRepayRuleExist(RepayWay repayWay, String assetsAttribute);

    /**
     * 根据还款场景对应的校验规则，从资金配置中心或账务车间获取配置。
     * 资金配置的获取依据不同场景有所区别：
     * - 从资金配置中心获取配置时：仅需资金包信息。
     * - 从账务车间获取配置时：需要资金包、产品、渠道组等信息。
     *
     * @param assetBank    资金方标识
     * @param assetId      资金包标识
     * @param repayWay     还款方式
     * @param productCd    产品标识
     * @param channelGroup 渠道组标识
     * @return 返回资金配置中心的还款校验规则对象，如果无法获取则返回null。
     * @see RepayWay 还款方式枚举
     */
    RepayRuleBo getRepayRule(String assetBank, String assetId, RepayWay repayWay, String productCd, String channelGroup);
}
