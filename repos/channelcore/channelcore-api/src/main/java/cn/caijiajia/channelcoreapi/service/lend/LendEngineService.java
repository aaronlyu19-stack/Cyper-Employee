package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LeLendStatus;
import cn.caijiajia.channelcoreapi.convertor.LendEngineMapping;
import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.lend.ILendDelegator;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 借款引擎相关接口
 *
 * @author liuchenglong
 * @date 2025-02-18 16:33
 */
@Slf4j
@Service("apiLendEngineService")
public class LendEngineService {

    /**
     * 同步借款结果成功响应码
     */
    private static final int SYNC_SUCCESS_CODE = 200;

    /**
     * 订单已终态响应码(中禾信渠道特殊场景)
     */
    private static final int ORDER_FINAL_STATE_CODE = 2026;

    /**
     * 订单已终态关键消息
     */
    private static final String ORDER_FINAL_STATE_MSG = "订单已终态";

    @Autowired
    private DelegatorFactory delegatorFactory;

    private ILendDelegator getLendDelegator() {
        return delegatorFactory.getDelegator(ILendDelegator.class);
    }

    /**
     * 查询订单信息
     *
     * @param queryOrderInfoBO 查询订单信息请求
     * @return 查询订单信息结果
     */
    public LeQueryOrderInfoResultBO orderInfoQuery(LeQueryOrderInfoBO queryOrderInfoBO) {
        ILendDelegator lendDelegator = getLendDelegator();
        return lendDelegator.orderInfoQuery(queryOrderInfoBO);
    }

    /**
     * 查询放款中的订单信息
     *
     * @param uid     用户uid
     * @param channel 渠道
     * @return 放款中的订单信息
     */
    public List<LeQueryOrderInfoResultBO.OrderInfoBo> queryLendingOrder(String uid, String channel) {
        LeQueryOrderInfoBO queryOrderInfoBO = new LeQueryOrderInfoBO();
        queryOrderInfoBO.setUid(uid);
        queryOrderInfoBO.setLendStatues(Collections.singletonList(LeLendStatus.LENDING.getLendStatus()));
        queryOrderInfoBO.setAccountTypes(Lists.newArrayList(ApiBusinessTypeEnum.API_ASSET.name(), ApiBusinessTypeEnum.API_LIGHT.name()));
        LeQueryOrderInfoResultBO leQueryOrderInfoResultBO = orderInfoQuery(queryOrderInfoBO);
        if (leQueryOrderInfoResultBO == null || CollectionUtils.isEmpty(leQueryOrderInfoResultBO.getOrderInfoBos())) {
            return new ArrayList<>();
        }
        return leQueryOrderInfoResultBO.getOrderInfoBos().stream()
                .filter(orderInfoBo -> Objects.equals(channel, orderInfoBo.getLendSource())
                        || (StringUtils.isNotBlank(orderInfoBo.getLendSource()) && orderInfoBo.getLendSource().contains(channel)))
                .collect(Collectors.toList());
    }


    /**
     * 借款路由-重资产
     *
     * @param lendRouteBO 借款路由请求
     * @return 借款路由结果
     */
    public LendRouteInfoBO lendRoute(LendRouteBO lendRouteBO) {
        try {
            LendRouteReqBO lendRouteReqBO = LendEngineMapping.INSTANCE.convertToLendRouteReq(lendRouteBO);
            ILendDelegator lendDelegator = getLendDelegator();
            return lendDelegator.lendRoute(lendRouteReqBO);
        } catch (Exception e) {
            log.error("获取用户资方路由信息调用连续出现异常：{}", JSON.toJSONString(lendRouteBO), e);
            throw new ApiBizException(ResponseEnum.LEND_ROUTE_ERROR);
        }
    }

    /**
     * 借款路由-轻资产
     *
     * @param lightLendRouteReq 借款路由请求
     * @return 借款路由结果
     */
    public LendRouteV3Resp lendRoute(LightLendRouteReq lightLendRouteReq) {
        ILendDelegator lendDelegator = getLendDelegator();
        return lendDelegator.lendRoute(lightLendRouteReq);
    }

    /**
     * 借款试算
     *
     * @param lendTrialBO 借款试算请求
     * @return 借款试算结果
     */
    public LeLendSchemeTrailResultBO trailLendScheme(LendEngineLendTrialBO lendTrialBO) {
        try {
            ILendDelegator lendDelegator = getLendDelegator();
            return lendDelegator.trailLendScheme(lendTrialBO);
        } catch (Exception e) {
            log.error("借款试算出现异常：{}", JSON.toJSONString(lendTrialBO), e);
            throw new ApiBizException(ResponseEnum.LEND_TRIAL_ERROR);
        }
    }


    /**
     * 借款申请提交
     *
     * @param leLendSubmitBO 借款申请请求
     * @return 借款申请结果
     */
    public LeLendSubmitResultBO submitLend(LeLendSubmitBO leLendSubmitBO) {
        ILendDelegator lendDelegator = getLendDelegator();
        return lendDelegator.submitLend(leLendSubmitBO);
    }

    /**
     * 借款申请确认
     *
     * @param leLendConfirmBO 借款申请确认请求
     * @return 借款申请确认结果
     */
    public LeLendConfirmResultBO confirmLend(LeLendConfirmBO leLendConfirmBO) {
        ILendDelegator lendDelegator = getLendDelegator();
        return lendDelegator.confirmLend(leLendConfirmBO);
    }

    /**
     * 获取借款结果
     *
     * @param lendSerial 借款流水号
     * @return 借款结果
     */
    public LeLendResultBO lendResult(String lendSerial) {
        ILendDelegator lendDelegator = getLendDelegator();
        return lendDelegator.getLendResultV2(new LeLendResultQueryBO()
                .setBizSerial(lendSerial)
                .setSubmitBizSerial(lendSerial));
    }

    /**
     * 同步借款结果
     *
     * @param syncLendResultBO 同步借款结果请求
     */
    public void syncLendResult(SyncLendResultBO syncLendResultBO) {
        ILendDelegator lendDelegator = getLendDelegator();
        SyncLendResultBO result = lendDelegator.syncLendResult(syncLendResultBO);
        ValidateUtil.checkArgument(result != null, ResponseEnum.CALL_EXTERNAL_ERROR);
        ValidateUtil.checkArgument(isSyncLendResultSuccess(result), result.getRespMsg());
    }

    /**
     * 判断同步借款结果是否成功
     *
     * <p>业务说明:</p>
     * <ul>
     *   <li>正常情况: respCode=200 表示同步成功</li>
     *   <li>特殊场景: 中禾信渠道返回 respCode=2026 且消息包含"订单已终态",
     *       表示订单在资方侧已经是终态(如已放款/已拒绝),无需重复处理,视为成功</li>
     * </ul>
     *
     * @param result 同步借款结果
     * @return true-成功(包括正常成功和订单已终态), false-失败
     * @author wangtaotao
     * @date 2025-12-17
     */
    private boolean isSyncLendResultSuccess(SyncLendResultBO result) {
        // 正常成功
        if (result.getRespCode() == SYNC_SUCCESS_CODE) {
            log.info("同步借款结果成功, lendSerial={}, respCode={}",
                    result.getLendSerial(), result.getRespCode());
            return true;
        }

        // 订单已终态场景(中禾信渠道特殊处理,视为成功)
        // 业务背景: BS-6479 需求,订单在资方侧已终态时无需报错
        if (result.getRespCode() == ORDER_FINAL_STATE_CODE) {
            String respMsg = result.getRespMsg();
            if (respMsg != null && respMsg.contains(ORDER_FINAL_STATE_MSG)) {
                log.warn("同步借款结果-订单已终态(视为成功), lendSerial={}, respCode={}, respMsg={}",
                        result.getLendSerial(), result.getRespCode(), respMsg);
                return true;
            }
        }

        // 其他失败场景
        log.error("同步借款结果失败, lendSerial={}, respCode={}, respMsg={}",
                result.getLendSerial(), result.getRespCode(), result.getRespMsg());
        return false;
    }
}
