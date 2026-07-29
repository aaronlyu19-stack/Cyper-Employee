package cn.caijiajia.channelcoreapi.integration.lend.impl;

import java.util.Optional;
import org.assertj.core.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.lend.TeLendApplyStatus;
import cn.caijiajia.channelcoreapi.constants.lend.TeLendStatus;
import cn.caijiajia.channelcoreapi.convertor.ZhxLendApplyMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendConfirmBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendConfirmResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendResultQueryBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendSchemeTrailResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendSubmitResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeQueryOrderInfoBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeQueryOrderInfoResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendEngineLendTrialBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendLoanedNotifyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendRouteInfoBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendRouteReqBO;
import cn.caijiajia.channelcoreapi.domain.lend.SyncLendResultBO;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.lend.ILendDelegator;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.tradengine.apply.feignclient.TradengineGuaranteeLendFeignClient;
import cn.caijiajia.tradengine.common.constants.CodeEnum;
import cn.caijiajia.tradengine.lend.common.req.GuaranteeLendSubmitReq;
import cn.caijiajia.tradengine.lend.common.req.GuaranteelendConfirmReq;
import cn.caijiajia.tradengine.lend.common.resp.GuaranteeLendConfirmResp;
import cn.caijiajia.tradengine.lend.common.resp.GuaranteeLendInfoResp;
import cn.caijiajia.tradengine.lend.common.resp.GuaranteeLendSubmitResp;

/**
 * <pre>
 * 调用Lendengine应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component
public class ZhxLendDelegator extends BaseZhxDelegator implements ILendDelegator {

    @Autowired
    private TradengineGuaranteeLendFeignClient lendFeignClient;

    /**
     * 借款路由-重资产
     *
     * @param lendRouteReqBO 借款路由请求
     * @return 借款路由结果
     */
    @Override
    public LendRouteInfoBO lendRoute(LendRouteReqBO lendRouteReqBO) {
        return null;
    }

    /**
     * 借款路由-轻资产
     *
     * @param lightLendRouteReq 借款路由请求
     * @return 借款路由结果
     */
    @Override
    public LendRouteV3Resp lendRoute(LightLendRouteReq lightLendRouteReq) {
        return null;
    }

    /**
     * 借款试算
     *
     * @param lendTrialBO 借款试算请求
     * @return 借款试算结果
     */
    @Override
    public LeLendSchemeTrailResultBO trailLendScheme(LendEngineLendTrialBO lendTrialBO) {
        return null;
    }

    /**
     * 借款申请提交
     *
     * @param leLendSubmitBO 借款申请请求
     * @return 借款申请结果
     */
    @Override
    public LeLendSubmitResultBO submitLend(LeLendSubmitBO leLendSubmitBO) {
        GuaranteeLendSubmitReq lendSubmitReq = ZhxLendApplyMapping.INSTANCE.convertToLendSubmitReq(leLendSubmitBO);
        lendSubmitReq.setApplyTime(DateUtil.now());//申请时间必填
        GuaranteeLendSubmitResp lendSubmitResp = super.apply(()->{
            try {
                return lendFeignClient.lendSubmit(lendSubmitReq);
            } catch (Exception e) {
                log.error("提交借款申请异常",e);
                throw e;
            }
        });
        if (lendSubmitResp == null) {
            return null;
        }
        return ZhxLendApplyMapping.INSTANCE.convertToLeLendSubmitResultBO(lendSubmitResp);
    }

    /**
     * 借款申请确认
     *
     * @param leLendConfirmBO 借款申请确认请求
     * @return 借款申请确认结果
     */
    @Override
    public LeLendConfirmResultBO confirmLend(LeLendConfirmBO leLendConfirmBO) {
        return null;
    }

    /**
     * 查询订单信息
     *
     * @param leQueryOrderInfoBO 查询订单信息请求
     * @return 查询订单信息结果
     */
    @Override
    public LeQueryOrderInfoResultBO orderInfoQuery(LeQueryOrderInfoBO leQueryOrderInfoBO) {
        return null;
    }

    @Override
    public LeLendResultBO getLendAuditResult(LeLendResultQueryBO lendResultQueryBO) {
        GuaranteeLendInfoResp resp = super.apply(lendResultQueryBO.getBizSerial(), lendFeignClient::query);
        if (resp == null) {
            return null;
        }
        LendStatusCode lendStatusCode = LendStatusCode.lending;
        String statusDesc = null;
        TeLendApplyStatus applyStatus = TeLendApplyStatus.instance(resp.getApplyStatus());
        //借款失败
        if (applyStatus != null && TeLendApplyStatus.isLendFailed(applyStatus)) {
            lendStatusCode = LendStatusCode.lendFailed;
            statusDesc = applyStatus.getDesc();
        }
        if (applyStatus != null && TeLendApplyStatus.AUDITED == applyStatus) {
            lendStatusCode = LendStatusCode.lending;
            statusDesc = LendStatusCode.lending.getCaption();
        }
        return new LeLendResultBO()
                .setOrderNo(resp.getOrderNo())
                .setLendStatus(lendStatusCode.name())
                .setRealBizSerial(resp.getBizSerial())
                .setRealLendStatus(resp.getApplyStatus())
                .setStatusDesc(statusDesc)
                .setAuditStatus(resp.getApplyStatus());
    }

    @Override
    public LeLendConfirmResultBO lendLoanedNotify(LendLoanedNotifyBO lendLoanedNotifyBO) {
        GuaranteelendConfirmReq req = new GuaranteelendConfirmReq();
        req.setBizSerial(lendLoanedNotifyBO.getLendSerial());
        req.setUid(lendLoanedNotifyBO.getUid());
        req.setStatus(TeLendStatus.valueOf(lendLoanedNotifyBO.getLoanStatus()).getTeCode());
        req.setChannel(lendLoanedNotifyBO.getChannel());
        cn.caijiajia.tradengine.lend.common.req.GuaranteelendConfirmReq.StageOrderInfo info =
                new cn.caijiajia.tradengine.lend.common.req.GuaranteelendConfirmReq.StageOrderInfo();
        info.setLendAmount(lendLoanedNotifyBO.getLendAmount());
        info.setOrderEndDate(Optional.ofNullable(lendLoanedNotifyBO.getDueEndDate()).map(time -> {
            return cn.caijiajia.channelcoreapi.util.DateUtil.toEpochMilli(time);
        }).orElse(null));
        info.setOrderStartDate(Optional.ofNullable(lendLoanedNotifyBO.getDueStartDate()).map(time -> {
            return cn.caijiajia.channelcoreapi.util.DateUtil.toEpochMilli(time);
        }).orElse(null));
        info.setTotalStage(lendLoanedNotifyBO.getTotalStage());
        req.setStageOrderInfo(info);
        GuaranteeLendConfirmResp resp = super.apply( () ->{
            try {
                return lendFeignClient.confirm(req);
            } catch (Exception e) {
                log.error("确认借款请求失败",e);
                throw e;
            }
        });
        //已和黄昊确认 confirm 状态等于 200、2026(重复通知且状态一致) 表示成功
        if (!(CodeEnum.SUCCESS.getCode()
                == resp.getRespCode() || CodeEnum.LEND_FINAL_STATUS_ERROR.getCode() == resp.getRespCode())) {
            return new LeLendConfirmResultBO().setRespCode(resp.getRespCode())
                    .setRefuseReason(resp.getRespMsg());
        }
        return new LeLendConfirmResultBO()
                .setRespCode(200).setRefuseReason(resp.getRespMsg());
    }

    /**
     * 查询借款结果
     *
     * @param lendResultQueryBO 查询借款结果请求
     * @return 查询借款结果结果
     */
    @Override
    public LeLendResultBO getLendResultV2(LeLendResultQueryBO lendResultQueryBO) {
        return null;
    }

    @Override
    public SyncLendResultBO syncLendResult(SyncLendResultBO syncLendResultBO) {
        GuaranteelendConfirmReq confirmReq = ZhxLendApplyMapping.INSTANCE.convertToSyncLendResult(syncLendResultBO);
        GuaranteeLendConfirmResp resp = super.apply(confirmReq, lendFeignClient::confirm);
        if (resp == null) {
            return null;
        }
        return ZhxLendApplyMapping.INSTANCE.convertToSyncLendResultBO(resp);
    }

    @Override
    protected String callError() {
        return CallError.CALL_LEND_ERROR.getMsg();
    }
}
