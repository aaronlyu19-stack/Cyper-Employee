package cn.caijiajia.lendengine.service.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.service.lend.bo.LendHoldDecisionResult;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendHoldResult;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Set;

/**
 * @Auther: guoxijin
 * @Date: 2019/5/17 13:54
 * @Description:
 */
public interface ILendHoldService {

    /**
     * 放款前hold判断及处理
     *
     * @param input   放款申请输入参数
     * @param lendApplyBo   借款申请上下文信息
     * @return  <hold结果, hold原因>
     */
    @Deprecated
    LendHoldResult pushHoldV2Process(LendApplyCommitInput input, LendApplyBo lendApplyBo);

    /**
     * 放款失败hold判断
     *
     * @param input   放款申请输入参数
     * @param lendApplyBo   借款申请上下文信息
     * @return  <hold结果, hold原因>
     */
    LendHoldDecisionResult isLendHoldV2(LendApplyCommitInput input, LendApplyBo lendApplyBo);

    /**
     * 放款前hold释放
     *
     * @param lendApply   借款申请信息
     * @param lendApplyBo   借款申请上下文信息
     * @return  <hold结果, hold原因>
     */
    boolean releaseLendHoldV2(LendApply lendApply, LendApplyBo lendApplyBo);

    /**
     * 释放订单
     *
     * @param orderNo
     */
    void releaseOrder(String orderNo, String bank, String assetId);

    /**
     * 获取在hold账中的订单
     *
     * @param assetId 资金包
     * @return 在hold账中的订单
     */
    Set<String> getHoldOrders(String assetId);

    /**
     * 释放hold：通过小批量放款、失败配置
     * @param lendApplyBo       借款上下文
     * @return  hold结果
     */
    LendHoldResult releaseOrderByReleaseConfig(LendApplyBo lendApplyBo);

    /**
     * 放款前推送Hold判断
     *
     * @param lendApplyBo   借款申请上下文信息
     * @return  <hold结果, hold原因>
     */
    Pair<LendHoldResult, String> pushHoldV2(LendApplyBo lendApplyBo);

    /**
     * 放款前推送Hold判断（带白名单校验）
     *
     * @param input 借款申请输入参数，可为null
     * @param lendApplyBo   借款申请上下文信息
     * @return  <hold结果, hold原因>
     */
    Pair<LendHoldResult, String> pushHoldV2(LendApplyCommitInput input, LendApplyBo lendApplyBo);

    /**
     * 放款前推送Hold判断：执行决策
     *
     * @return  <hold结果, hold原因>
     */
    Pair<LendHoldResult, String>  pushHoldByDecision(ProcessContext<LendApplyCommitContext> processContext);

    /**
     * hold订单：记录到redis
     *
     * @param orderNo 订单编号
     * @param assetId 资产编号
     * @return boolean true:成功 false:失败
     */
    boolean holdOrderRedis(String orderNo, String assetId);

    /**
     * 释放hold订单：从redis中移除
     *
     * @param orderNo 订单编号
     * @param assetId 资产编号
     * @return boolean true:成功 false:失败
     */
    boolean releaseOrderRedis(String orderNo, String assetId);
}
