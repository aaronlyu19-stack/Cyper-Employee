package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo.ExtendInfoReq;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.lendengine.LendengineDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.ChannelExtend;
import cn.caijiajia.channelcore.service.consts.ChannelExtendScene;
import cn.caijiajia.channelcore.service.defaults.IExtendInfoService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

/**
 * @author wuxiaoxing
 * @date 2022/11/1 13:50
 */
@Slf4j
@Component("lendSubmitProcess006")
public class LendSubmitProcess006 extends BaseChannelProcess {

    @Resource
    private ConfigsUtil configsUtil;

    @Resource
    private LendengineDelegator lendengineDelegator;

    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Resource
    private ICreditQueryService creditQueryService;

    @Autowired
    private IExtendInfoService extendInfoService;

    @Autowired
    private LendFeignClient lendFeignClient;

    @Autowired
    private LendTrackingService lendTrackingService;

    /**
     * 融担前置渠道通配符
     **/
    public static final String ROUTENAME_CODE_PREFIX = "RD_";

    @Override
    @SneakyThrows
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        throw e;
    }

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        String processHandleSource = FactsUtils.getFactsString(processContext.getFacts(), BizFact.PROCESS_HANDLE_SOURCE.getCode());
        String lendSubmitTimes = FactsUtils.getFactsString(processContext.getFacts(), BizFact.LEND_SUBMIT_TIMES.getCode());
        if (StringUtils.isBlank(processHandleSource)) {
            return createCallbackProcessResult("流程请求来源非设定来源，callback");
        }
        LendParams lendParams = bizContext.getLendParams();
        int submitTimes = (StringUtils.isNotBlank(lendSubmitTimes) ? Integer.parseInt(lendSubmitTimes) : 0) + 1;
        processContext.getFacts().put(BizFact.LEND_SUBMIT_TIMES.getCode(), String.valueOf(submitTimes));

        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByInnerSerial(lendParams.getInnerSerial());
        if (!LendOrderExtStatusEnum.INIT.name().equals(lendOrderExt.getStatus())) {
            return createSuccessProcessResult();
        }

        try {
            // 创建上下文
            HttpReqContextLocal hrcl = Optional.ofNullable(HttpReqContextLocal.get()).orElse(HttpReqContextLocal.creation());
            hrcl.getArguments().put(HANDLER_REQUESTROUTENAME, lendParams.getChannel());
            ParameterThreadLocal.setRequestChannel(lendParams.getChannel());

            //借款提交并埋点
            LendConfirmResp lendConfirmResp = lendTrackingService.trackingFunctionUpdateBizSerial(lendParams, this::lendSubmit,
                    LendBizActionCode.TRADE_APILEND_LEND_ORDER,
                    lendParams.getUid(), lendParams.getChannel(), lendParams.getBizSerial(), lendParams.getLoanLifeToken());


            if (lendConfirmResp == null || StringUtils.isBlank(lendConfirmResp.getOrderNo())) {
                log.warn("用户uid:{},借款提交失败,innerSerial:{},bizSerial:{}", lendParams.getUid(),lendParams.getInnerSerial(), lendParams.getBizSerial());
                return createPausedProcessResult("借款提交异常，稍后重试!");
            }

            // 落表
            //查询授信账户信息
            QueryCreditResponse queryCreditResponse = null;
            try {
                queryCreditResponse = creditQueryService.creditQuery(lendParams.getUid(), lendParams.getChannel());
            } catch (Exception e) {
                log.warn("借款提交查询授信账户信息异常.uid={}", lendParams.getUid(), e);
            }
            String extInfo = StringUtils.defaultIfBlank(lendParams.getExtInfo(), "{}");
            JSONObject extInfoObj = JSON.parseObject(extInfo);
            int availableLimit = 0;
            if (queryCreditResponse != null && queryCreditResponse.getMaxAmount() != null) {
                availableLimit = queryCreditResponse.getMaxAmount();
            }
            extInfoObj.put("api_appen_lend_available_limit", availableLimit);
            extInfo = JSON.toJSONString(extInfoObj);
            lendParams.setBank(lendConfirmResp.getAssetBank());
            lendParams.setAssetId(lendConfirmResp.getAssetProductId());
            lendParams.setOrderNo(lendConfirmResp.getOrderNo());
            // 更新 bus_lend_order
            lendBasicService.updateOrderNoAndStatusBySerialAndChannel(lendParams.getSerial(), lendParams.getChannel(),
                    lendConfirmResp.getOrderNo(), LendOrderStatusEnum.PROCESSING.name());
            // 更新 bus_lend_order_ext
            lendOrderExtWrapMapper.updateOrderNoAndBankAndAssetIdByInnerSerial(lendParams.getInnerSerial(), lendParams.getOrderNo(),
                    lendParams.getBank(), lendParams.getAssetId(),
                    LendOrderExtStatusEnum.PROCESSING.name(), extInfo);
            processContext.getRequestParam().setLendParams(lendParams);
            // 保存扩展信息
            LendSubmitRequest request = bizContext.getLendSubmitRequest();
            this.saveChannelExtend(request, lendParams.getChannel(), lendConfirmResp.getOrderNo());
            //转到借款审核状态轮询任务
            if (submitTimes > 1) {
                return createSuccessProcessResult();
            } else {
                return callbackProcessAndRemoveSource(processContext, "借款提交，转异步");
            }
        } catch (Exception e) {
            log.warn("innerSerial:{},submitTimes:{},借款异步处理提交流程出错：{}", lendParams.getInnerSerial(), submitTimes, e);
            //超过最大执行次数以后，抛出借款提交失败的异步消息
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendParams.getChannel());
            Integer lendSubmitMaxTimes = channelConfig.getLendConfig().getLendSubmitMaxTimes();
            if (submitTimes >= (Objects.nonNull(lendSubmitMaxTimes) ? lendSubmitMaxTimes : 5)) {
                log.info("借款处理达到最大次数.innerSerial={}, channel={}", lendParams.getInnerSerial(), lendParams.getChannel());

                // 更新借款提交失败
                lendBasicService.handleLendOrderAndExtSubmitFail(lendParams.getSerial(), lendParams.getChannel(),
                        StringUtils.substring(e.getMessage(), 0, 100), lendParams.getInnerSerial(),
                        StringUtils.defaultIfBlank(lendParams.getExtInfo(), "{}"));

                // 推送审核状态
                lendBasicService.lendAuditResultNotify(lendParams.getSerial(), lendParams.getChannel());

                return createSuccessProcessResult();
            } else {
                return callbackProcessAndRemoveSource(processContext, "借款提交异常，稍后重试!");
            }
        }
    }

    private LendConfirmResp lendSubmit(LendParams lendParams) {
        Map<String, String> req = new HashMap<>();
        //此处用le的bizSerial获取状态
        req.put("bizSerial", lendParams.getBizSerial());
        req.put("submitBizSerial", lendParams.getBizSerial());
        GetLendResultV2Resp getLendResultResp = lendFeignClient.getLendResultV2(req);
        LendConfirmResp lendConfirmResp;
        if (Objects.nonNull(getLendResultResp) && StringUtils.isNotBlank(getLendResultResp.getOrderNo())) {
            lendConfirmResp = LendConfirmResp.builder()
                    .assetBank(getLendResultResp.getAssetBank())
                    .assetProductId(getLendResultResp.getAssetProductId())
                    .orderNo(getLendResultResp.getOrderNo())
                    .build();
        } else {
            LendSubmitResp lendSubmitResp = leLendSubmit(lendParams);
            //借款确认
            lendConfirmResp = leLendConfirm(lendParams, lendSubmitResp);
        }
        return lendConfirmResp;
    }

    /**
     * 保存扩展信息
     *
     * @param lendSubmitRequest 借款请求
     * @param channel           渠道
     * @param orderNo           订单号
     */
    private void saveChannelExtend(LendSubmitRequest lendSubmitRequest, String channel, String orderNo) {
        boolean needSaveChannelExtend = ChannelExtend.contain(channel);
        if (needSaveChannelExtend) {
            ExtendInfoReq extendInfoReq = lendSubmitRequest.getExtendInfoReq();
            if (extendInfoReq != null) {
                Map<String, Object> extMap = extendInfoReq.convertMap();
                extendInfoService.saveExtendInfos(channel, orderNo, ChannelExtendScene.LEND.name(), extMap);
            }
        }
    }


    private String subStr(String message) {
        if (StringUtils.isBlank(message) || message.length() <= 99) {
            return message;
        } else {
            return message.substring(0, 99);
        }
    }

    private LendConfirmResp leLendConfirm(LendParams lendParams, LendSubmitResp lendSubmitResp) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendParams.getChannel());
        LendConfirmReq lendConfirmReq = new LendConfirmReq();
        lendConfirmReq.setUid(lendParams.getUid());
        lendConfirmReq.setBizType(lendParams.getBusinessType());
        lendConfirmReq.setBizSerial(lendParams.getBizSerial());
        //对方代扣设置参数
        lendConfirmReq.setLendSource(channelConfig.getLendConfig().getLendSource());
        lendConfirmReq.setLendCardId(lendSubmitResp.getLendCard().getCardId());
        lendConfirmReq.setAssetBank(lendSubmitResp.getAssetBank());
        lendConfirmReq.setAssetProductId(lendSubmitResp.getAssetProductId());
        lendConfirmReq.setLendAmount(lendParams.getPrincipal());
        lendConfirmReq.setStage(lendParams.getStage());
        if (Indicator.isTrue(lendParams.getChooseEquityLend())) {
            lendConfirmReq.setEquityToken(lendParams.getEquityToken());
            lendConfirmReq.setSupportEquity(Boolean.TRUE);
            lendConfirmReq.setCanUseEquity(Boolean.TRUE);
            lendConfirmReq.setEquityProductCd(lendParams.getProductCode());
            lendConfirmReq.setHasUsedEquity(Boolean.TRUE);
        }

        Map<String, Object> extField = new HashMap<>();
        extField.put("routeVersion", "V3");
        Object pid = JSON.parseObject(lendParams.getExtInfo()) == null ? ""
                : JSON.parseObject(lendParams.getExtInfo()).get("api_appen_audit_bryc_pid");
        extField.put("api_appen_audit_bryc_pid", pid);
        // 设置借款路由流水号
        if (StringUtils.isNotBlank(lendParams.getRouteBizSerial())) {
            extField.put("routeBizSerial", lendParams.getRouteBizSerial());
        }
        //融担透传参数
        if ((StringUtils.isNotEmpty(lendParams.getChannel()) && lendParams.getChannel().startsWith(ROUTENAME_CODE_PREFIX))
                && StringUtils.isNotEmpty(lendParams.getExtInfo())) {
            JSONObject extInfoObj = JSON.parseObject(lendParams.getExtInfo());
            if (extInfoObj != null) {
                extField.putAll(extInfoObj);
            }
        }
        lendConfirmReq.setExtField(extField);
        lendConfirmReq.setSkipVcode(true);
        lendConfirmReq.setRepayCardId(lendParams.getRepayCardId());
        lendConfirmReq.setLendPurpose(lendParams.getLendPurpose());
        //轻资产无需设置lendProduct
        if (!ApiBusinessTypeEnum.API_LIGHT.name().equals(lendParams.getBusinessType())
                && Objects.nonNull(channelConfig.getLendConfig())) {
            String lendProduct = channelConfig.getLendConfig().getLendProduct();
            lendConfirmReq.setProduct(lendProduct);
            lendConfirmReq.setProductCd(lendProduct);
        }
        lendConfirmReq.setCouponId(lendParams.getCouponId());
        lendConfirmReq.setFundLendMode(lendParams.getFundLendMode());
        LendConfirmResp lendConfirmResp;
        try {
            lendConfirmResp = lendengineDelegator.confirmLend(lendConfirmReq);
        } catch (Exception e) {
            log.error("lendengine确认借款失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(), subStr(e.getMessage()));
        } finally {
            lendBasicService.refreshLendBizSerial(lendParams.getChannel(), lendParams.getUid(), true);
        }
        if (lendConfirmResp.getRespCode() != 200) {
            log.warn("lendengine确认借款失败:" + lendConfirmResp.getRespMsg());
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(), lendConfirmResp.getRespMsg());
        }
        return lendConfirmResp;
    }


    private LendSubmitResp leLendSubmit(LendParams lendParams) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendParams.getChannel());
        cn.caijiajia.lendengine.common.req.LendSubmitReq lendSubmitReq = new cn.caijiajia.lendengine.common.req.LendSubmitReq();
        lendSubmitReq.setUid(lendParams.getUid());
        lendSubmitReq.setBizType(lendParams.getBusinessType());
        lendSubmitReq.setBizSerial(lendParams.getBizSerial());
        //对方代扣设置参数
        lendSubmitReq.setLendSource(channelConfig.getLendConfig().getLendSource());
        lendSubmitReq.setRepayCardId(lendParams.getRepayCardId());
        lendSubmitReq.setLendCardId(lendParams.getLendCardId());
        lendSubmitReq.setAssetBank(lendParams.getBank());
        lendSubmitReq.setAssetProductId(lendParams.getAssetId());
        lendSubmitReq.setLendAmount(lendParams.getPrincipal());
        lendSubmitReq.setStage(lendParams.getStage());
        //轻资产无需设置lendProduct
        if (!ApiBusinessTypeEnum.API_LIGHT.name().equals(lendParams.getBusinessType())
                && StringUtils.isNotBlank(channelConfig.getLendConfig().getLendProduct())) {
            lendSubmitReq.setProductCd(channelConfig.getLendConfig().getLendProduct());
        }
        lendSubmitReq.setCouponId(lendParams.getCouponId());
        LendSubmitResp lendSubmitResp;
        try {
            lendSubmitResp = lendengineDelegator.submitLend(lendSubmitReq);
        } catch (Exception e) {
            log.warn("lendengine提交借款失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(), subStr(e.getMessage()));
        }
        if (lendSubmitResp.getRespCode() != 200) {
            log.warn("lendengine提交借款失败:" + lendSubmitResp.getRespMsg());
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(), lendSubmitResp.getRespMsg());
        }
        return lendSubmitResp;
    }

    @Override
    public String getName() {
        return "借款提交";
    }
}

