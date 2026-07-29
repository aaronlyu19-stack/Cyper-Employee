package cn.caijiajia.channelcore.service.common.bizflow;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfExecutionMapper;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.constants.enums.TrackingStatus;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.TrackingBo;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyInBo;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.common.AccessStrategyReduceConfig;
import cn.caijiajia.channelcore.service.bo.common.ChannelStrategyGrayConfig;
import cn.caijiajia.channelcore.service.bo.credit.CreditStrategyInBo;
import cn.caijiajia.channelcore.service.bo.credit.CreditStrategyOutBo;
import cn.caijiajia.channelcore.service.common.access.AccessStrategyService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.StrategyConstants;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.GrayUtil;
import cn.caijiajia.channelcore.service.util.ParamUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 业务触发,回调相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/8
 */
@Slf4j
@Service
public class BizFlowExeService {

    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private AccessStrategyService accessStrategyService;
    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;
    @Autowired
    private BfExecutionMapper bfExecutionMapper;

    @Autowired
    private LendTrackingService lendTrackingService;

    /**
     * 执行撞库策略
     *
     * @param bizSerial
     * @param accessStrategyInBo
     * @return
     */
    public AccessStrategyOutBo runAccessStrategy(String idNoMd5, String bizSerial, AccessStrategyInBo accessStrategyInBo) {
        final ChannelStrategyGrayConfig grayConfig = configs.getChannelStrategyGrayConfig();
        if (Boolean.parseBoolean(grayConfig.getAccessStrategyGray()) && GrayUtil.grayV2(grayConfig.getAccessStrategyPrefix(), idNoMd5)
                && grayConfig.getAccessStrategyChannel().contains(accessStrategyInBo.getChannel())) {
            // 统计撞库策略值
            setAccessStrategyTotal(accessStrategyInBo, accessStrategyInBo.getChannel());

            long beginStrategy = System.currentTimeMillis();
            String bizKey = StrategyConstants.ACCESS_STRATEGY_BIZKEY;
            final Map<String, Object> param = ParamUtil.beanToMap(accessStrategyInBo);
            param.put(StrategyConstants.STRATEGY_PARAM_UID, idNoMd5);
            final BizflowResp<BizContext> bizflowResp = this.runStrategy(bizKey, bizSerial, new BizContext(), param);
            long costStrategy = System.currentTimeMillis() - beginStrategy;
            log.info("runAccessStrategy cost {} by idNoMd5 {}", costStrategy, idNoMd5);
            if (bizflowResp != null && BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                Map<String, Object> facts = bizflowResp.getFacts();
                List<AccessStrategyOutBo.AccessMode> accessModeList = FactsUtils.getFactsObj(facts, StrategyConstants.ACCESS_STRATEGY_RESULT, new TypeToken<List<AccessStrategyOutBo.AccessMode>>() {
                });
                return AccessStrategyOutBo.builder().accessModes(accessModeList).build();
            }
        }
        return null;
    }


    /**
     * 执行进件策略
     *
     * @param bizSerial
     * @param creditStrategyInBo
     * @return
     */
    public CreditStrategyOutBo runCreditStrategy(String idNoMd5, String bizSerial, CreditStrategyInBo creditStrategyInBo) {
        final ChannelStrategyGrayConfig grayConfig = configs.getChannelStrategyGrayConfig();
        if (Boolean.parseBoolean(grayConfig.getCreditStrategyGray()) && GrayUtil.grayV2(grayConfig.getCreditStrategyPrefix(), idNoMd5)
                && grayConfig.getCreditStrategyChannel().contains(creditStrategyInBo.getChannel())) {
            long beginStrategy = System.currentTimeMillis();
            String bizKey = StrategyConstants.CREDIT_STRATEGY_BIZKEY;
            final Map<String, Object> param = ParamUtil.beanToMap(creditStrategyInBo);
            param.put(StrategyConstants.STRATEGY_PARAM_UID, idNoMd5);
            final BizflowResp<BizContext> bizflowResp = this.runStrategy(bizKey, bizSerial, new BizContext(), param);
            long costStrategy = System.currentTimeMillis() - beginStrategy;
            log.info("runCreditStrategy cost {} by idNoMd5 {}", costStrategy, idNoMd5);
            if (bizflowResp != null && BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                Map<String, Object> facts = bizflowResp.getFacts();
                String heightFlag = FactsUtils.getFactsString(facts, StrategyConstants.CREDIT_STRATEGY_HEIGHTFLAG, StrategyConstants.ACCESS_DENIED);
                String lightFlag = FactsUtils.getFactsString(facts, StrategyConstants.CREDIT_STRATEGY_LIGHTFLAG, StrategyConstants.ACCESS_DENIED);
                return CreditStrategyOutBo.builder().heightFlag(heightFlag).lightFlag(lightFlag).build();
            }
        }
        return null;
    }

    /**
     * 执行策略
     *
     * @param bizKey
     * @param facts
     */
    public BizflowResp<BizContext> runStrategy(String bizKey, String bizSerial, BizContext strategyContext, Map<String, Object> facts) {
        return runBizFlowStateless(bizKey,bizSerial,strategyContext,facts);
    }


    /**
     * 执行无状态-bizflow
     * @return
     */
    public BizflowResp runBizFlowStateless(String bizKey, String bizSerial, BizContext bizContextRequest, Map<String, Object> facts ){
        final boolean bizFlowV5Gray = configsUtil.commonInGray(CommonGraySwitch.BIZ_FLOW_V5,
                ParameterThreadLocal.getRequestChannel(), bizSerial);
        if (bizFlowV5Gray) {
            final Map<String, String> bizFlowKeyV5Convert = configs.getBizFlowKeyV5Convert();
            if (bizFlowKeyV5Convert.containsKey(bizKey)) {
                return this.runBizFlowV5(bizFlowKeyV5Convert.get(bizKey),bizSerial, bizContextRequest,facts);
            }
        }
        BizFlowReq<BizContext> executeReq = new BizFlowReq<>();
        executeReq.setBizKey(bizKey);
        executeReq.setBizSerial(bizSerial);
        executeReq.setFacts(facts);
        executeReq.setRequestParam(bizContextRequest);
        return bizFlowStatelessClient.runBizFlow(executeReq);
    }

    /**
     * 启动业务流程
     *
     * @param bizKey
     * @param facts
     */
    public BizflowResp<BizContext> runBizFlow(String bizKey, String bizSerial, BizContext bizContextRequest, Map<String, Object> facts) {
        facts.put(BizFact.BIZ_SCENE.getCode(), bizKey);
        final boolean bizFlowV5Gray = configsUtil.commonInGray(CommonGraySwitch.BIZ_FLOW_V5, ParameterThreadLocal.getRequestChannel(), bizSerial);
        if (bizFlowV5Gray) {
            final Map<String, String> bizFlowKeyV5Convert = configs.getBizFlowKeyV5Convert();
            if (bizFlowKeyV5Convert.containsKey(bizKey)) {
                return this.runBizFlowV5(bizFlowKeyV5Convert.get(bizKey), bizSerial, bizContextRequest, facts);
            }
        }
        BizFlowReq<BizContext> executeReq = new BizFlowReq<>();
        executeReq.setBizKey(bizKey);
        executeReq.setBizSerial(bizSerial);
        executeReq.setFacts(facts);
        executeReq.setRequestParam(bizContextRequest);
        return bizFlowClient.runBizFlow(executeReq);
    }

    /**
     * 启动业务流程1.5
     *
     * @param bizKey
     * @param facts
     */
    public BizflowResp<BizContext> runBizFlowV5(String bizKey, String bizSerial, BizContext bizContextRequest, Map<String, Object> facts) {
        SystemPlanExecBo systemPlanExecBo = new SystemPlanExecBo();
        systemPlanExecBo.setBizSerial(bizSerial);
        systemPlanExecBo.setBizKey(bizKey);
        systemPlanExecBo.setFacts(facts);
        final BizSystemBo bizSystemBo = planBizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> bizContextRequest);
        return Optional.ofNullable(bizSystemBo).map(BizSystemBo::getBizflowResp).orElse(null);
    }

    /**
     * 异步执行借款处理
     * @param lendOrderExt
     */
    public void dealLendByBizFlow(LendOrderExt lendOrderExt){
        try {
            // 准备回调事实信息，包括异步处理标志和处理来源
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.ASYN_HANDLE.getCode(), "Y");
            facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "JOB");
            // 调用业务流程执行服务，传入订单内部序列号和事实信息，进行回调处理
            if(LendOrderExtStatusEnum.INIT.name().equals(lendOrderExt.getStatus())){
                //订单初始化异步提交并埋点
                lendTrackingService.tracking(Pair.of(lendOrderExt,facts),this::callBackBizFlowAndTracking,
                        LendBizActionCode.TRADE_APILEND_LEND_SUBMIT,
                        lendOrderExt.getUid(),lendOrderExt.getChannel(),
                        this::judgeResult,null);
            }else{
                callBackBizFlow(lendOrderExt.getInnerSerial(), facts);
            }
        } catch (Exception e) {
            // 捕获异常，记录警告日志
            log.warn("LendResultHandleJob erro {} {}",lendOrderExt.getChannel(), e.getMessage());
        }
    }

    private TrackingBo judgeResult(BizflowResp result) {
        if(Objects.nonNull(result) && BizFlowStatus.ERROR.equals(result.getResult())){
            return new TrackingBo().setDesc(result.getMessage()).setStatus(TrackingStatus.FAIL);
        }else {
            return null;
        }
    }

    private BizflowResp callBackBizFlowAndTracking(Pair<LendOrderExt,Map<String, Object>> params){
        LendOrderExt lendOrderExt = params.getLeft();
        Map<String, Object> facts = params.getRight();
        return callBackBizFlow(lendOrderExt.getInnerSerial(), facts);
    }

    /**
     * 回调callback节点
     *
     * @param bizSerial
     * @param facts
     */
    public BizflowResp callBackBizFlow(String bizSerial, Map<String, Object> facts) {
        final BizflowResp bizflowResp = this.callBackBizFlowV2(bizSerial, facts);
        if (bizflowResp != null) {
            return bizflowResp;
        }
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial)
                .andExecStatusEqualTo("CALLBACK");
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
        if (CollectionUtils.isNotEmpty(bfFlowInfos)) {
            final BfFlowInfo bfFlowInfo = bfFlowInfos.get(0);
            BizFlowReq<Object> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bfFlowInfo.getBizKey());
            executeReq.setBizSerial(bizSerial);
            executeReq.setFacts(facts);
            return bizFlowClient.callbackBizFlow(executeReq, null, "MERGE");
        }
        return null;
    }

    /**
     * 业务流1.5
     * 回调callback节点
     *
     * @param bizSerial
     * @param facts
     */
    public BizflowResp callBackBizFlowV2(String bizSerial, Map<String, Object> facts) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial)
                .andExecStatusEqualTo("PAUSED");
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);

        if (CollectionUtils.isNotEmpty(bfFlowInfos)) {
            final BfFlowInfo bfFlowInfo = bfFlowInfos.get(0);
            BizFlowReq<Object> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bfFlowInfo.getBizKey());
            executeReq.setBizSerial(bizSerial);
            executeReq.setFacts(facts);
            return bizFlowClient.callbackBizFlow(executeReq, null, "MERGE");
        }
        return null;
    }

    /**
     * 处理bizflow异常结束但流程没结束的场景
     *
     * @param bizSerial
     */
    private void dealBizRecord(String bizSerial) {
        // TODO: 2022/10/27  处理bizflow异常结束但流程没结束的场景
    }

    /**
     * 处理bizflow异常结束但流程没结束的场景
     *
     * @param bizflowResp
     */
    public void dealBizFlowResp(BizflowResp bizflowResp) {
        // TODO: 2022/10/27 处理bizflow异常结束但流程没结束的场景
    }

    /**
     * 需要特殊处理 bizflow 中执行异常
     */
    public void handleBizFlowProcessException(BizflowResp<BizContext> bizFlowResp) {
        final Map<String, Object> facts = bizFlowResp.getFacts();
        final String errorCode = FactsUtils.getFactsString(facts, BizFact.ERROR_CODE.getCode());
        final String errorMsg = FactsUtils.getFactsString(facts, BizFact.ERROR_MSG.getCode());
        if (StringUtils.isNotBlank(errorCode)) {
            throw new ServiceException(errorCode, errorMsg);
        }
    }


    /**
     * 统计撞库策略值
     * @param accessStrategyInBo
     * @param channel
     */
    private void setAccessStrategyTotal(AccessStrategyInBo accessStrategyInBo, String channel){
        String accessStage = accessStrategyInBo.getAccessStage();
        AccessStrategyReduceConfig channelStrategyGrayConfig = configsUtil.getChannelStrategyGrayConfig(channel, accessStage);
        if(Objects.nonNull(channelStrategyGrayConfig)){
            accessStrategyInBo.setReduceTime(channelStrategyGrayConfig.getReduceTime());
            // 0点～6点前累计准入撞库总量
            String assessZeroFuseTotal = accessStrategyService.getAssessZeroFuseTotal(channelStrategyGrayConfig.getAssessZeroFuseTotalDate(),
                    channel, accessStage);
            // 6点后～截止当前时间累计准入撞库总量
            String assessSixFuseTotal = accessStrategyService.getAssessSixFuseTotal(channelStrategyGrayConfig.getAssessSixFuseTotalDate(),
                    channel, accessStage);
            accessStrategyInBo.setAssessZeroFuseTotal(assessZeroFuseTotal);
            accessStrategyInBo.setAssessSixFuseTotal(assessSixFuseTotal);
            log.info("accessStrategyInBo = {}", JSON.toJSONString(accessStrategyInBo));
        }
    }

}
