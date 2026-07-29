package cn.caijiajia.repayengine.domain.context;

import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialRespV3;
import cn.caijiajia.repayengine.domain.bo.StageOrderTrialResult;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;

/**
 * @desc：重点关注 Deprecated 注解的字段，这些字段最终都会保存在 bizflow 控制表，可能会造成写入等待
 * @date：2019-08-02 14:12
 * @author：lujie
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class RepayApplyContext extends RepayContext {

    /**
     * 还款原始请求信息
     */
    private RepayApplyReq req;

    /**
     * 还款处理对象
     */
    private RepayApplyBo bo;

    /**
     * 还款原始请求信息
     */
    private RepayApplyResp resp;

    /**
     * 还款试算结果,在最后一个节点读完成以后需要手动清理，避免写入数据库
     */
    private RepayTrialRespV3 repayTrialRespV3;

    /**
     * 是否采用还款试算v3策略
     */
    @Deprecated
    private Boolean repayTrialV3StrategyUsedFlag;

    /**
     * 订单/分期维度的试算结果-支付方式,在最后一个节点读完成以后需要手动清理，避免写入数据库
     */
    private List<StageOrderTrialResult> stageOrderTrialResultList;

    /**
     * 本次还款订单明细信息，仅包含本次还款使用到的成分，使用前需要保证订单信息是客户账中最新的信息
     * 在最后一个节点读完成以后需要手动清理，避免写入数据库
     */
    private List<StageOrderWrapper> stageOrderWrapperList;
    /**
     * 订单上下文
     */
    private Map<String, StageOrderContext> stageOrderContextMap;
    /**
     * 原始请求参数 还款渠道 repayWay,目前试算灰度用，后期灰度结束，可下掉
     */
    @Deprecated
    private RepayWay repayWay;
    /**
     * 原始请求参数 还款类型 repayType,目前试算灰度用，后期灰度结束，可下掉
     */
    @Deprecated
    private RepayType repayType;

    private String code;

    /**
     * DCP 提前还当前灰度参数
     */
    private Boolean dcpEarlyRepayCurrPlanFlag;

}
