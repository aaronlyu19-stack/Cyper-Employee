package cn.caijiajia.hbloandeal.service.preloan.v2;

import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.bo.constant.preloan.PreLoanMsgTypeEnum;
import cn.caijiajia.hbloandeal.bo.constant.preloan.PreLoanStatus;
import cn.caijiajia.hbloandeal.producer.PreLoanProducer;
import cn.caijiajia.hbloandeal.service.PendingLendRequestService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.framework.threadlocal.StatisticsThreadLocal;
import cn.caijiajia.hbloandeal.bo.LendLogMonitorBo;
import cn.caijiajia.hbloandeal.bo.constant.preloan.PreLoanFailReason;
import cn.caijiajia.hbloandeal.bo.loan.LendParams;
import cn.caijiajia.hbloandeal.bo.preloan.constant.PreLoanConstant;
import cn.caijiajia.hbloandeal.common.msg.LendExceptionMsg;
import cn.caijiajia.hbloandeal.domain.PendingLendRequest;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.producer.DataAnalysisProducer;
import cn.caijiajia.hbloandeal.service.AntiFraudRecordService;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.confirmlend.ConfirmLendV2Service;
import cn.caijiajia.hbloandeal.service.lendv4.PreLendOperationRecordService;
import cn.caijiajia.hbloandeal.service.lendv4.ProxyLendService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.LendRouteVersionEnum;
import cn.caijiajia.lendengine.common.resp.LendApplyConfirmResp;
import cn.caijiajia.lendfacade.common.req.LendConfirmRequest;
import cn.caijiajia.lendfacade.common.resp.LendConfirmResponse;
import cn.caijiajia.lendfacade.feignclient.LendFacadeFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;


@Slf4j
@Service
public class PreLendManageProcess {


    @Autowired
    private LendFacadeFeignClient lendFacadeFeignClient;

    @Autowired
    private DataAnalysisProducer dataAnalysisProducer;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private AntiFraudRecordService antiFraudRecordService;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private PreLendOperationRecordService preLendOperationRecordService;

    @Autowired
    private ConfirmLendV2Service confirmLendV2Service;

    @Autowired
    private ProxyLendService proxyLendService;

    @Autowired
    private PendingLendRequestService pendingLendRequestService;

    @Autowired
    private PreLoanProducer preLoanProducer;




    //借款提交
    public LendApplyConfirmResp preLendConfirm(LendParams lendParams, PendingLendRequest pendingLendRequest) {
        String uid = lendParams.getUid();
        String loanLifeToken = StringUtils.isNotBlank(lendParams.getLoanLifeToken()) ? lendParams.getLoanLifeToken() : lendParams.getBizSerial();
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            loanLifeToken = UUID.randomUUID().toString();
        }
        LendConfirmRequest req = new LendConfirmRequest();
        req.setUid(uid);
        //使用r_c作为借款渠道,目前生产环境全量灰度 = 1，原预借款HbloandealCommonConstant.CHANNEL_NAME_APP
        String lendSource = HbloandealCommonConstant.CHANNEL_NAME_APP;
        if (StringUtil.isNotEmpty(ParameterThreadLocal.getRequestChannel())) {
            lendSource = ParameterThreadLocal.getRequestChannel().toUpperCase();
        }
        req.setLendSource(lendSource);
        req.setBizType(lendParams.getAccountType());
        req.setLendCardId(lendParams.getCreditCard().getCardId());
        req.setLendAmount(lendParams.getPrinciple());
        req.setStage(lendParams.getStage());
        req.setRepayCardId(lendParams.getDebitCard().getCardId());
        req.setNewRouteFlag(true);
        req.setAssetBank(lendParams.getBank());
        req.setAssetProductId(lendParams.getAssetId());
        req.setCouponId(lendParams.getCouponId());
        req.setBizSerial(loanLifeToken);
        req.setLendAccountType(lendParams.getLendAccountType());
        //本次预借款改造，统一走LE的V3
        Map<String, Object> extField = lendParams.getExtField();
        extField.put("routeVersion", LendRouteVersionEnum.V3.name());
        extField.put("cjjId", cacheService.queryPreLendCjjId(uid));
        req.setExtField(extField);
        req.setLendType("PRELOAN");
        req.setSkipVcode(true);
        //预借款添加借款用途
        req.setLendPurpose(lendParams.getLendUse());
        req.setFundLendMode(lendParams.getFundLendMode());
        LendConfirmResponse lendConfirmResponse = launchPreLendConfirm(req, uid, pendingLendRequest);
        // 网络加速代理随机域名
        dealPreLendProxy(lendParams.getBank(), uid, loanLifeToken);
        return LendApplyConfirmResp.builder()
                .assetBank(lendConfirmResponse.getAssetBank())
                .assetProductId(lendConfirmResponse.getAssetProductId())
                .lendCardId(lendConfirmResponse.getLendCardId())
                .loanAuditStatus(lendConfirmResponse.getLoanAuditStatus())
                .orderNo(lendConfirmResponse.getOrderNo())
                .refuseReason(lendConfirmResponse.getRefuseReason())
                .build();
    }


    private void dealPreLendProxy(String assetBank, String uid, String loanLifeToken) {
        try {
            String cacheZoneProxyTagV2 = cacheService.getCacheZoneProxyTagV2(uid);
            log.info("预借款网络加速代理随机缓存标识:{}", cacheZoneProxyTagV2);
            if (StringUtils.isNotEmpty(cacheZoneProxyTagV2)) {
                cacheService.deleteCacheZoneProxyTagV2(uid);
                ConfirmLendV2Req confirmLendV2Req = new ConfirmLendV2Req();
                confirmLendV2Req.setPreLendProxy(1);
                confirmLendV2Req.setAssetBank(assetBank);
                confirmLendV2Req.setUid(uid);
                confirmLendV2Req.setLoanLifeToken(loanLifeToken);
                confirmLendV2Service.lendIpProxyInsert(confirmLendV2Req, cacheZoneProxyTagV2, proxyLendService.queryRandomIp(assetBank));
            }
        } catch (Exception e) {
            log.warn("预借款借款确认环节-网络随机代理异常");
        }
    }



    /**
     * 预借款-发起借款确认
     */
    public LendConfirmResponse launchPreLendConfirm(LendConfirmRequest req, String uid, PendingLendRequest pendingLendRequest) {
        try {
            LendConfirmResponse lendConfirmResponse = lendFacadeFeignClient.confirmLend(req);
            // 记录借款操作日志表
            sureRecord(lendConfirmResponse, req.getBizSerial());
            // 处理预借款借款确认异常
            dealPreLoanConfirmExceptionResp(lendConfirmResponse);
            return lendConfirmResponse;
        } catch (Exception e) {
            // 提交异常记录
            antiFraudRecordService.sendPreLendConfirmExceptionMsg(e, null);
            // 发送神策
            sendLendExceptionMsg("预借款方案提交后-预借款提交异常", uid, e);
            // 更新借款操作流程表
            preLendOperationRecordService.updateMessageAndCode(req.getBizSerial(), PreLoanConstant.PRE_LOAN_CONFIRM_FAIL_MESSAGE, PreLoanConstant.PRE_LOAN_CONFIRM_FAIL_CODE);
            // 更新预借款表
            pendingLendRequestService.updatePreLoanResultById(pendingLendRequest.getId(), PreLoanFailReason.FAILED_BY_SUBMIT_PRE_LOAN, PreLoanStatus.LEND_FAILED);
            preLoanProducer.sendPreLoanMsg(pendingLendRequest, PreLoanMsgTypeEnum.PRE_LOAN_FAILED);
            throw e;
        }
    }


    private void sendLendExceptionMsg(String interceptPhase, String uid, Exception e) {
        LendExceptionMsg lendExceptionMsg = new LendExceptionMsg();
        LendLogMonitorBo bo = new LendLogMonitorBo();
        bo = (LendLogMonitorBo) logMonitorService.initExceptionMsg(e, null, bo);
        lendExceptionMsg.setErrorCode(StringUtil.isNotEmpty(bo.getRespCode()) ? Integer.valueOf(bo.getRespCode()) : null);
        String message = StringUtil.isNotEmpty(bo.getRespMsg()) ? bo.getRespMsg() : bo.getDevMsg();
        lendExceptionMsg.setSourceMsg(message);
        lendExceptionMsg.setReplaceMsg(message);
        lendExceptionMsg.setRawMsg(bo.getDevMsg());
        lendExceptionMsg.setUid(uid);
        lendExceptionMsg.setInterceptPhase(interceptPhase);
        lendExceptionMsg.setRequestId(ParameterThreadLocal.getRequestId());
        lendExceptionMsg.setRequestApi(StatisticsThreadLocal.getApiName());
        lendExceptionMsg.setExceptionType(e.getClass().getSimpleName());
        dataAnalysisProducer.sendLendExceptionMsg(lendExceptionMsg);
    }

    /**
     * 记录借款确认第四步
     *
     * @param lendConfirmResponse LE借款确认返回
     * @param loanLifeToken 借款生命周期
     */
    public void sureRecord(LendConfirmResponse lendConfirmResponse, String loanLifeToken) {
        try {
            if (null == lendConfirmResponse || null == lendConfirmResponse.getOrderNo()){
                return;
            }
            preLendOperationRecordService.dealConfirm(loanLifeToken);
        } catch (Exception e) {
            log.warn("预借款操作日志管理-记录借款确认第四步异常", e);
        }
    }

    /**
     * 处理预借款借款确认异常返回
     *
     * @param lendConfirmResponse 预借款借款确认返回
     */
    private void dealPreLoanConfirmExceptionResp(LendConfirmResponse lendConfirmResponse){
        if (null == lendConfirmResponse){
            return;
        }
        if (200 == lendConfirmResponse.getRespCode()){
            return;
        }
        if (BooleanUtils.isFalse(lendConfirmResponse.isSuccess())){
            throw new CjjClientException(lendConfirmResponse.getRespCode(),lendConfirmResponse.getRespMsg());
        }
    }
}
