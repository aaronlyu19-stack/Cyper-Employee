package cn.caijiajia.hbloandeal.service.card.signcard;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.ProtocolSignSprklingParamsBo;
import cn.caijiajia.hbloandeal.bo.ProtocolSignSprklingResultBo;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.SignCardServiceImpl;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.ParameterThreadLocalUtils;
import cn.caijiajia.hbloandeal.util.ThreadPoolUtil;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;


/**
 * @author hh～～
 * @BelongsProject: hbloandeal
 * @Description：动码协议签约相关
 * @date 2/2/23 10:29 AM
 * @Version 1.0
 */
@Slf4j
@Service
public class BaseSignAgreementService {

    @Resource
    private SignCardServiceImpl signCardService;

    @Resource
    private AssetBankConfigService assetBankConfigService;

    @Resource
    private BizFlowStatelessClient bizFlowStatelessClient;

    @Resource
    private Configs configs;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private PlanBizSystemTriggerService bizSystemTriggerService;


    @Resource
    private LogMonitorService logMonitorService;


    @Autowired
    private HbloandealLoanMapService loanMapService;


    private static final String OUTPUT = "OUTPUT";

    private static final String PROTOCOL_SIGN_BF_KEY = "protocolSignBfKey";

    private static final ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(100);

    /**
     * 获取协议签约策略结果 输出是否需要协议签约&是否需要动码兜底
     *
     * @param protocolSignSprklingParamsBo
     * @return
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_SECURITYLEND_BEFORE_SIGNAGREEMENT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProtocolSignSprklingResultBo protocolSignSprklingResult(@FlowNodeBizData(type = ContextBizDataType.PROXY) ProtocolSignSprklingParamsBo protocolSignSprklingParamsBo) {

        try {
            // 获取用户签约次数
            List<PaymentContractNoResp> paymentContractNoList = signCardService.getPaymentSignTimes(protocolSignSprklingParamsBo.getCardId());

            // 资方是否需要协议签约
            Boolean assetNeedSign = assetBankConfigService.requireProtocolPayment(protocolSignSprklingParamsBo.getAssetBank(), protocolSignSprklingParamsBo.getAssetProductId());

            // 异步策略调用
            List<String> signTimes = CollectionUtils.isNotEmpty(paymentContractNoList) ? paymentContractNoList.stream().map(contractInfo -> DateUtil.convert2Str(contractInfo.getCreatedAt(), DateUtil.ALL_2)).collect(Collectors.toList()) : Collections.emptyList();
            protocolSignSprklingParamsBo.setSignList(signTimes);
            protocolSignSprklingParamsBo.setPaymentContractNoList(paymentContractNoList);
            protocolSignSprklingParamsBo.setAssetNeedSign(assetNeedSign);
            String bizSerialId = UUID.randomUUID().toString();
            protocolSignSprklingParamsBo.setBizSerialId(bizSerialId);
            loanMapService.addUnStatusBizFlowKey(bizSerialId);

            Future<ProtocolSignSprklingResultBo> future = exeProtocolSignSprkling(protocolSignSprklingParamsBo);

            // 获取策略调用结果
            ProtocolSignSprklingResultBo protocolSignSprklingResultBo = future.get(configs.getExeProtocolSignSprklingConfBo().getTimeOut(), TimeUnit.MILLISECONDS);
            logMonitorService.logProductSignSparklingResult(ParameterThreadLocal.getUid(), protocolSignSprklingResultBo);
            return protocolSignSprklingResultBo;
        } catch (TimeoutException e) {
            log.info("exeProtocolSignSprkling timeout:{}", JSON.toJSONString(protocolSignSprklingParamsBo), e);
            return null;
        } catch (Exception e) {
            log.info("exeProtocolSignSprkling error:{}", JSON.toJSONString(protocolSignSprklingParamsBo), e);
            return null;
        }
    }

    /**
     * 异步开启获取结果
     *
     * @param protocolSignSprklingParamsBo
     * @return
     */
    public Future<ProtocolSignSprklingResultBo> exeProtocolSignSprkling(ProtocolSignSprklingParamsBo protocolSignSprklingParamsBo) {
        log.info("开始执行协议签约策略结果 异步流程：{}", JSON.toJSONString(protocolSignSprklingParamsBo));
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        return executorService.submit(() -> {
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            BizFlowReq executeReq = new BizFlowReq<>();
            executeReq.setBizKey(configs.getLendProcessBizFlow().get(PROTOCOL_SIGN_BF_KEY));
            executeReq.setBizSerial(protocolSignSprklingParamsBo.getBizSerialId());
            Map<String, Object> facts = Maps.newHashMap();
            facts.put("uid", ParameterThreadLocal.getUid());
            facts.put("scene", protocolSignSprklingParamsBo.getScene());
            facts.put("subScene", protocolSignSprklingParamsBo.getSubScene());
            facts.put("assetNeedSign", protocolSignSprklingParamsBo.getAssetNeedSign());
            facts.put("paymentContractNoList", protocolSignSprklingParamsBo.getPaymentContractNoList());
            facts.put("signTimes", protocolSignSprklingParamsBo.getSignList());
            facts.put(HbLoandealConstants.ASSET_BANK, protocolSignSprklingParamsBo.getAssetBank());
            facts.put(HbLoandealConstants.ASSET_ID, protocolSignSprklingParamsBo.getAssetProductId());
            facts.put(HbLoandealConstants.LOAN_LIFE_TOKEN, protocolSignSprklingParamsBo.getLoanLifeToken());
            executeReq.setFacts(facts);
            SystemPlanExecBo systemPlanExecBo = new SystemPlanExecBo();
            systemPlanExecBo.setBizSerial(executeReq.getBizSerial());
            systemPlanExecBo.setBizKey(configs.getLendProcessBizFlowV2().get(SwitchConfigService.PROTOCOL_SIGN_SPARKLING));
            systemPlanExecBo.setFacts(executeReq.getFacts());
            BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo);
            BizflowResp bizFlowResp = bizSystemBo.getBizflowResp();

            return JSON.parseObject(JSON.toJSONString(bizFlowResp.getFacts().get(OUTPUT)), ProtocolSignSprklingResultBo.class);
        });
    }

}
