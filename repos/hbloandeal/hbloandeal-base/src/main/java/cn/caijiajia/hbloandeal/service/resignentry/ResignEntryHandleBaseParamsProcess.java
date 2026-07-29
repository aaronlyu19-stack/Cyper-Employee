package cn.caijiajia.hbloandeal.service.resignentry;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.req.ResignEntryHandleReq;
import cn.caijiajia.hbloandeal.common.resp.ResignHandleContext;
import cn.caijiajia.hbloandeal.domain.ResignLog;
import cn.caijiajia.hbloandeal.service.ResignLogService;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.SignCardServiceImpl;
import cn.caijiajia.hbloandeal.service.sign.rpc.RpcServiceWrapper;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 重签约入口处理基础参数组装process
 *
 * @author hh～～
 * @date 2022/6/30 2:18 PM
 */
@Service
@Slf4j
public class ResignEntryHandleBaseParamsProcess extends BaseBizFlowProcess<ResignHandleContext> {

    @Autowired
    private RpcServiceWrapper rpcServiceWrapper;

    @Autowired
    private ResignLogService resignLogService;

    @Autowired
    private SignCardServiceImpl signCardService;

    @Override
    protected ProcessResult doProcess(ProcessContext<ResignHandleContext> processContext, ResignHandleContext resignHandleContext) {

        log.info("h5-resignentry-bizFlow{}:resignEntryHandleBaseParamsProcess:{}", processContext.getBizKey(), JSON.toJSONString(processContext));
        ResignEntryHandleReq req = JSON.parseObject(JSON.toJSONString(processContext.getRequestParam().getResignEntryHandleReq()), ResignEntryHandleReq.class);

        // 获取用户默认卡信息
        DefaultDebitCardResp debitCardResp = rpcServiceWrapper.getDefaultCard(req.getUid());

        // 获取当前场景下该用户7日内签约时间
        Map<String, List<String>> signInfo = buildSignInfo(req);

        // 获取还呗签约次数
        paymentSignTimes(req, signInfo, debitCardResp);

        // 调用产品策略所需基础参数
        processContext.getFacts().put(HbLoandealConstants.HAD_DEFAULT_CARD, Objects.nonNull(debitCardResp));
        processContext.getFacts().put(HbLoandealConstants.SIGN_TIME_LIST, signInfo);
        processContext.getFacts().put(HbLoandealConstants.DECISION_REQ_BANK, req.getAssetBank());
        processContext.getFacts().put(HbLoandealConstants.DECISION_REQ_ASSETID, req.getAssetId());
        processContext.getFacts().put(HbLoandealConstants.CARD_BANK, req.getBankName());
        processContext.getFacts().put(HbLoandealConstants.REPAY_CARD_NO, req.getCardNo());
        processContext.getFacts().put(HbLoandealConstants.HAD_ASSET_SIGN_JUDGE, false);
        processContext.getFacts().put(HbLoandealConstants.HAD_ALI_PAY_SIGN_JUDGE, false);
        processContext.getFacts().put(HbLoandealConstants.HAD_HB_SIGN_JUDGE, false);
        processContext.getFacts().put(HbLoandealConstants.RESIGN_FLOW_END_TAG, false);
        processContext.getFacts().put(HbLoandealConstants.SCENE, req.getScene());
        processContext.getFacts().put(HbLoandealConstants.STRATEGY_EXECUTE_TIMES, 0);
        processContext.getFacts().put(HbLoandealConstants.REQUEST_CHANNEL, ParameterThreadLocal.getRequestChannel());
        processContext.getFacts().put(HbLoandealConstants.MPASS_VERSION, ParameterThreadLocal.getPhoneOSVersion());
        processContext.getFacts().put(HbLoandealConstants.ACCOUNT_TYPE, req.getAccountType());
        return createSuccessProcessResult();
    }

    /**
     * 还呗签约次数
     *
     * @param req
     * @param signInfo
     */
    private void paymentSignTimes(ResignEntryHandleReq req, Map<String, List<String>> signInfo, DefaultDebitCardResp debitCardResp) {
        String cardId = StringUtils.isNotBlank(req.getCardId()) ? req.getCardId() : Objects.nonNull(debitCardResp) ? debitCardResp.getCardId() : null;
        if (StringUtils.isNotBlank(cardId)) {
            List<PaymentContractNoResp> paymentContractNoResps = signCardService.getPaymentSignTimes(cardId);
            if (CollectionUtils.isNotEmpty(paymentContractNoResps)) {
                List<String> signTime = paymentContractNoResps.stream().map(paymentContractNoResp -> {
                    if (Objects.nonNull(paymentContractNoResp.getCreatedAt())) {
                        return DateUtil.convert2Str(paymentContractNoResp.getCreatedAt(), DateUtil.ALL_2);
                    } else {
                        return "";
                    }
                }).collect(Collectors.toList());
                signInfo.put(HbLoandealConstants.PAYMENT_SIGN_TIMES, signTime);
            }
        }
    }

    /**
     * 获取用户的签约信息
     *
     * @param req
     * @return
     */
    private Map<String, List<String>> buildSignInfo(ResignEntryHandleReq req) {

        Map<String, List<String>> dataInfo = Maps.newHashMap();
        // 获取7日内签约信息
        List<ResignLog> resignLogs = resignLogService.getResignLogListByTime(7, req.getUid());
        if (CollectionUtils.isEmpty(resignLogs)) {
            return dataInfo;
        }

        // 信息筛选 by sign type分组，取出签约时间
        return resignLogs.stream().collect(Collectors.groupingBy(ResignLog::getSignScene, Collectors.mapping(resignLog -> convertTime(resignLog.getUpdatedAt()), Collectors.toList())));

    }

    /**
     * 时间转换
     *
     * @param updatedAt 修改时间
     * @return 时间字符串
     */
    private String convertTime(Date updatedAt) {
        if (Objects.isNull(updatedAt)) {
            return "";
        }
        return DateUtil.convert2Str(updatedAt, DateUtil.ALL_2);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
