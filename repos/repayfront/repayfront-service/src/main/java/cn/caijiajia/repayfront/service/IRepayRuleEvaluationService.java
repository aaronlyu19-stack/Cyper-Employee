package cn.caijiajia.repayfront.service;

import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;

/**
 * <pre>
 * 存在部分还款规则需要按uid进行灰度验证时单独定制
 * 资金或账务车间灰度切换维度暂时只能支持到资金包,不能支持到用户
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/13
 */
public interface IRepayRuleEvaluationService {

    /**
     * 判断指定的还款方式、资产ID和用户ID是否在灰度测试范围内。
     *
     * @param repayWay 还款方式对象，包含各种还款相关信息。
     * @param assetId  资产的唯一标识符。
     * @param uid      用户的唯一标识符。
     * @return 如果指定的还款方式、资产ID和用户ID在灰度测试范围内，则返回true；否则返回false。
     */
    boolean inGray(RepayWay repayWay, String assetId, String uid);

    /**
     * 对还款规则业务对象进行赋值
     *
     * @param repayRuleBo 还款规则业务对象，封装了与还款相关的各项规则参数。
     * @return 还款校验对象
     */
    RepayRuleBo evaluation(RepayRuleBo repayRuleBo);
}
