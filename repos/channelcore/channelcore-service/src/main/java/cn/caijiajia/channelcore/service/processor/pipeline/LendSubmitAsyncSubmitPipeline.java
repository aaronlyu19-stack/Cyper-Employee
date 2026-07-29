package cn.caijiajia.channelcore.service.processor.pipeline;

import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.lendengine.LendengineDelegator;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.annotation.PipelineProcessor;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

@PipelineProcessor(name = "LendSubmitAsyncSubmitPipeline", maxTimes = 5, isAlarm = true)
public class LendSubmitAsyncSubmitPipeline implements PipelineProcess {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private LendSyncAuditStatusV2Pipeline lendSyncAuditStatusV2Pipeline;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private List<IBeforeLendSubmitService> beforeLendSubmitServiceList;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Resource
    private LendengineDelegator lendengineDelegator;
    @Autowired
    private TerminalProcessService terminalProcessService;
    @Resource
    private ChannelcoreProductImpl channelcoreProduct;
    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Autowired
    private LendFeignClient lendFeignClient;
    @Override
    public PipelineProcessResponse pipelineProcess(PipelineProcessRequest request) {
        LendParams lendParams = JSON.parseObject(request.getFacts(), LendParams.class);

        //借款异步提交
        return lendTrackingService.tracking(Pair.of(request,lendParams),this::handle,
                LendBizActionCode.TRADE_APILEND_LEND_SUBMIT,lendParams.getUid(),lendParams.getChannel(),lendParams.getLoanLifeToken());
    }

    private PipelineProcessResponse handle(Pair<PipelineProcessRequest,LendParams> params){
        PipelineProcessRequest request = params.getLeft();
        LendParams lendParams = params.getRight();
        logger.info("用户uid:{},借款开始异步处理innerSerial:{},bizSerial:{}", lendParams.getUid(),lendParams.getInnerSerial(), lendParams.getBizSerial());
        String channel = lendParams.getChannel();
        // 创建上下文
        HttpReqContextLocal hrcl = HttpReqContextLocal.get();
        if (hrcl == null) HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, lendParams.getChannel());
        ParameterThreadLocal.setRequestChannel(lendParams.getChannel());
        try {
            //贷中补件或贷中绑卡保存代扣协议
            beforeLendSubmit(lendParams);

            //借款提交并埋点
            LendConfirmResp lendConfirmResp = lendTrackingService.trackingFunctionUpdateBizSerial(lendParams,this::lendSubmit,
                    LendBizActionCode.TRADE_APILEND_LEND_ORDER,
                    lendParams.getUid(),lendParams.getChannel(),lendParams.getBizSerial(),lendParams.getLoanLifeToken());

            if (lendConfirmResp == null || StringUtils.isBlank(lendConfirmResp.getOrderNo())) {
                logger.warn("用户uid:{},借款提交失败,innerSerial:{},bizSerial:{}", lendParams.getUid(),lendParams.getInnerSerial(), lendParams.getBizSerial());
                return PipelineProcessResponse.builder()
                        .processExecStatus(PipelineExecStatus.PAUSED)
                        .resultParam(request.getContextParam())
                        .build();
            }

            // 落表
            //查询授信账户信息
            QueryCreditResponse queryCreditResponse = null;
            try {
                queryCreditResponse = creditQueryService.creditQuery(lendParams.getUid(), channel);
            } catch (Exception e) {
                logger.warn("借款提交查询授信账户信息异常.uid={}",lendParams.getUid(),e);
            }
            String extInfo=StringUtils.defaultIfBlank(lendParams.getExtInfo(),"{}");
            JSONObject extInfoObj=JSONObject.parseObject(extInfo);
            int availableLimit=0;
            if(queryCreditResponse!=null && queryCreditResponse.getMaxAmount()!=null){
                availableLimit=queryCreditResponse.getMaxAmount();
            }
            extInfoObj.put("api_appen_lend_available_limit",availableLimit);
            extInfo=JSONObject.toJSONString(extInfoObj);
            lendParams.setBank(lendConfirmResp.getAssetBank());
            lendParams.setAssetId(lendConfirmResp.getAssetProductId());
            lendParams.setOrderNo(lendConfirmResp.getOrderNo());
            // 更新 bus_lend_order
            lendBasicService.updateOrderNoAndStatusBySerialAndChannel(lendParams.getSerial(), channel, lendConfirmResp.getOrderNo(), LendOrderStatusEnum.PROCESSING.name());
            // 更新 bus_lend_order_ext
            lendOrderExtWrapMapper.updateOrderNoAndBankAndAssetIdByInnerSerial(lendParams.getInnerSerial(), lendParams.getOrderNo(),
                    lendParams.getBank(), lendParams.getAssetId(),
                    LendOrderExtStatusEnum.PROCESSING.name(),extInfo);
            //转到借款审核状态轮询任务
            return PipelineProcessResponse.builder()
                    .nextProcess(lendSyncAuditStatusV2Pipeline)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .resultParam(request.getContextParam())
                    .build();
        } catch (Exception e) {
            logger.warn("借款异步处理提交流程出错：", e);
            //超过最大执行次数以后，抛出借款提交失败的异步消息
            if (request.getHandledTimes() == (request.getMaxTimes() - 1)) {
                logger.info("借款处理达到最大次数.innerSerial={}, channel={}", lendParams.getInnerSerial(), channel);
                //转发借款提交失败异步消息
                LendResultRabbitMqRequest lendResult = new LendResultRabbitMqRequest();
                lendResult.setUid(lendParams.getUid());
                lendResult.setLendAmount(lendParams.getPrincipal());
                lendResult.setStage(lendParams.getStage());
//                lendResult.setOrderNo(getLendResultV2Resp.getOrderNo());
                //防止路由报错，先设置firstOrderNo，通用更新逻辑根据innerSerial
                lendResult.setFirstOrderNo(lendParams.getInnerSerial());
                lendResult.setInnerSerial(lendParams.getInnerSerial());
                lendResult.setLendTime(lendParams.getLendAt());
                lendResult.setLendResultTime(new Date());
                lendResult.setAssetBank(lendParams.getBank());
                lendResult.setAssetProductId(lendParams.getAssetId());
                lendResult.setLendStatus(LendStatusCode.rejected);
                lendResult.setFailedReason(subStr(e.getMessage()));
                logger.info("异步借款提交失败最大次数后转发失败消息：{}",JSON.toJSON(lendResult));
                channelcoreProduct.sendRouterEventExceedMsg(channel, "channelcore.queue.lendResult", lendResult);

                HttpReqContextLocal.clear();
                return PipelineProcessResponse.builder()
                        .nextProcess(terminalProcessService)
                        .processExecStatus(PipelineExecStatus
                                .DONE)
                        .resultParam(request.getContextParam())
                        .build();
            } else {
                return PipelineProcessResponse.builder()
                        .processExecStatus(PipelineExecStatus.PAUSED)
                        .resultParam(request.getContextParam())
                        .build();
            }

        } finally {
            HttpReqContextLocal.clear();
        }
    }

    private LendConfirmResp lendSubmit(LendParams lendParams){
        // 幂等检查: 根据流水号查询LE是否已经成功
        Map<String, String> req = new HashMap<>();
        req.put("bizSerial", lendParams.getBizSerial());
        req.put("submitBizSerial", lendParams.getBizSerial());
        GetLendResultV2Resp getLendResultResp = lendFeignClient.getLendResultV2(req);
        if (Objects.nonNull(getLendResultResp) && StringUtils.isNotBlank(getLendResultResp.getOrderNo())) {
            return LendConfirmResp.builder()
                    .assetBank(getLendResultResp.getAssetBank())
                    .assetProductId(getLendResultResp.getAssetProductId())
                    .orderNo(getLendResultResp.getOrderNo())
                    .build();
        }
        //借款提交
        LendSubmitResp lendSubmitResp=leLendSubmit(lendParams);
        //借款确认
        return leLendConfirm(lendParams, lendSubmitResp);
    }

    private void beforeLendSubmit(LendParams lendParams) {
        IBeforeLendSubmitService iBeforeLendSubmitService = null;
        for (int i = 0; (beforeLendSubmitServiceList != null
                && i < beforeLendSubmitServiceList.size()); i++) {
            if (lendParams.getChannel().equals(beforeLendSubmitServiceList.get(i).getCreditChannel())) {
                iBeforeLendSubmitService = beforeLendSubmitServiceList.get(i);
                break;
            }
        }
        if (iBeforeLendSubmitService == null) {
            logger.info("借款提交未匹配实现类.channel:{}", lendParams.getChannel());
            return;
        }
        logger.info("开始异步借款提交处理:{}", JSON.toJSON(lendParams));
        // 借款前贷中补件
        iBeforeLendSubmitService.beforeLendSubmit(lendParams);
    }

    private LendSubmitResp leLendSubmit(LendParams lendParams) {
        cn.caijiajia.lendengine.common.req.LendSubmitReq lendSubmitReq = new cn.caijiajia.lendengine.common.req.LendSubmitReq();
        lendSubmitReq.setUid(lendParams.getUid());
        lendSubmitReq.setBizType(lendParams.getBusinessType());
        lendSubmitReq.setBizSerial(lendParams.getBizSerial());
        //对方代扣设置参数
        //lendSubmitReq.setBizTypeTag("REPAY_ANY");
        lendSubmitReq.setLendSource(configsUtil.getChannelLendSource(lendParams.getChannel()));
        lendSubmitReq.setRepayCardId(lendParams.getRepayCardId());
        lendSubmitReq.setLendCardId(lendParams.getLendCardId());
        lendSubmitReq.setAssetBank(lendParams.getBank());
        lendSubmitReq.setAssetProductId(lendParams.getAssetId());
        lendSubmitReq.setLendAmount(lendParams.getPrincipal());
        lendSubmitReq.setStage(lendParams.getStage());
        //轻资产无需设置lendProduct
        if(!ApiBusinessTypeEnum.API_LIGHT.name().equals(lendParams.getBusinessType())){
            //// 侯俊20210827要求调用LE系统接口添加‘productCd’字段
            String lendProduct = configsUtil.getChannelParam(lendParams.getChannel()).getString("lendProduct");// 借款产品
            if (StringUtils.isNotBlank(lendProduct)) {
                lendSubmitReq.setProductCd(lendProduct);
            }
        }
        lendSubmitReq.setCouponId(lendParams.getCouponId());
        LendSubmitResp lendSubmitResp;
        try {
            lendSubmitResp = lendengineDelegator.submitLend(lendSubmitReq);
        } catch (Exception e) {
            logger.warn("lendengine提交借款失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(),subStr(e.getMessage()));
        }
        if (lendSubmitResp == null || lendSubmitResp.getRespCode() != 200) {
            logger.warn("lendengine提交借款失败:" + lendSubmitResp.getRespMsg());
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(), lendSubmitResp.getRespMsg());
        }
        return lendSubmitResp;
    }

    private LendConfirmResp leLendConfirm(LendParams lendParams, LendSubmitResp lendSubmitResp) {
        LendConfirmReq lendConfirmReq = new LendConfirmReq();
        lendConfirmReq.setUid(lendParams.getUid());
        lendConfirmReq.setBizType(lendParams.getBusinessType());
        lendConfirmReq.setBizSerial(lendParams.getBizSerial());
        //对方代扣设置参数
        //lendConfirmReq.setBizTypeTag("REPAY_ANY");
        lendConfirmReq.setLendSource(configsUtil.getChannelLendSource(lendParams.getChannel()));
        lendConfirmReq.setLendCardId(lendSubmitResp.getLendCard().getCardId());
        lendConfirmReq.setAssetBank(lendSubmitResp.getAssetBank());
        lendConfirmReq.setAssetProductId(lendSubmitResp.getAssetProductId());
        lendConfirmReq.setLendAmount(lendParams.getPrincipal());
        lendConfirmReq.setStage(lendParams.getStage());
        //lendConfirmReq.setRouteVersion("V3"); ///20210629
        Map<String, Object> extField = new HashMap<>();
        extField.put("routeVersion", "V3");
        Object pid = JSONObject.parseObject(lendParams.getExtInfo()) == null ? ""
                : JSONObject.parseObject(lendParams.getExtInfo()).get("api_appen_audit_bryc_pid");
        extField.put("api_appen_audit_bryc_pid", pid);
        // 设置借款路由流水号
        if (StringUtils.isNotBlank(lendParams.getRouteBizSerial())) {
            extField.put("routeBizSerial", lendParams.getRouteBizSerial());
        }
        lendConfirmReq.setExtField(extField);
        lendConfirmReq.setSkipVcode(true);
        //lendConfirmReq.setLendAccountType(lendGetUserLendDataResp.getLendAccountType());
        lendConfirmReq.setRepayCardId(lendParams.getRepayCardId());
        lendConfirmReq.setLendPurpose(lendParams.getLendPurpose());
        //轻资产无需设置lendProduct
        if(!ApiBusinessTypeEnum.API_LIGHT.name().equals(lendParams.getBusinessType())){
            //2021-5-24账户隔离后需要传产品
            JSONObject channelParam = configsUtil.getChannelParam(lendParams.getChannel());
            if (channelParam.containsKey("lendProduct") && StringUtils.isNotBlank(channelParam.getString("lendProduct"))) {
                String lendProduct = channelParam.getString("lendProduct");
                lendConfirmReq.setProduct(lendProduct);
                lendConfirmReq.setProductCd(lendProduct);
            }
        }
        lendConfirmReq.setCouponId(lendParams.getCouponId());
        lendConfirmReq.setFundLendMode(lendParams.getFundLendMode());
        LendConfirmResp lendConfirmResp;
        try {
            lendConfirmResp = lendengineDelegator.confirmLend(lendConfirmReq);
        } catch (Exception e) {
            logger.error("lendengine确认借款失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(),subStr(e.getMessage()));
        } finally {
            lendBasicService.refreshLendBizSerial(lendParams.getChannel(), lendParams.getUid(), true);
        }
        if (lendConfirmResp == null || lendConfirmResp.getRespCode() != 200) {
            logger.warn("lendengine确认借款失败:" + lendConfirmResp.getRespMsg());
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(), lendConfirmResp.getRespMsg());
        }
        return lendConfirmResp;
    }


    private String subStr(String message) {
        if (StringUtils.isBlank(message) || message.length() <= 99) {
            return message;
        } else {
            return message.substring(0, 99);
        }
    }

}
