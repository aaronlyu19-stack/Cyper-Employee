package cn.caijiajia.hbloandeal.service.sparkling;


import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * sparking策略执行类
 *
 * @author gyk
 * @date 2021/10/25
 */
@Slf4j
@Service
public class SparklingService {

    @Autowired
    private Configs configs;

    @Resource
    private BizFlowStatelessClient bizFlowStatelessClient;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private PlanBizSystemTriggerService bizSystemTriggerService;

    @Resource(name = "lendV3Executor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    /**
     * sparking统一调度入口
     *
     * @param bizKey bizKey
     * @param facts  sparking入参
     * @param clazz  响应类
     */
    public <T> T runSparkingBizFlow(String bizKey, Map<String, Object> facts, Class<T> clazz, String scene, String uid, String loanLifeToken) {
        try {
            BizFlowReq executeReq = new BizFlowReq<>();
            String uuid = UUID.randomUUID().toString();
            //动态流程埋点
            hbloandealLoanMapService.commonTrackStrategy(uid, loanLifeToken, uuid);
            executeReq.setBizKey(bizKey);
            executeReq.setBizSerial(uuid);
            executeReq.setFacts(facts);
            BizflowResp bizflowResp = dealRunBizFlow(executeReq, scene);
            log.info("策略开始执行:uid-{},结果:{}", facts.get("uid"), JSON.toJSONString(bizflowResp));

            if (Objects.isNull(bizflowResp) || MapUtils.isEmpty(bizflowResp.getFacts())
                    || bizflowResp.getResult() == BizFlowStatus.ERROR) {
                log.warn("sparkling执行失败");
                throw new CjjClientException(ErrorResponseConstants.SPARKING_EXECUTE_FAILED_ERROR_CODE, ErrorResponseConstants.SPARKING_EXECUTE_FAILED_ERROR_MSG);
            }
            log.info("策略执行后的facts:{}", JSON.toJSONString(bizflowResp.getFacts()));
            // 组装响应
            if (switchConfigService.bizFlowUpgradeFactsFixSwitch()) {
                facts = bizflowResp.getFacts();
            }
            return buildSparkingResult(clazz, facts);
        } catch (Exception e) {
            log.warn("sparkling执行失败:{}", e.getMessage());
            throw new CjjClientException(ErrorResponseConstants.SPARKING_EXECUTE_FAILED_ERROR_CODE, ErrorResponseConstants.SPARKING_EXECUTE_FAILED_ERROR_MSG, e);
        }
    }


    /**
     * 构建执行结果
     *
     * @param clazz 响应clazz
     * @param facts 响应数据
     */
    private <T> T buildSparkingResult(Class<T> clazz, Map<String, Object> facts) {
        return JSON.parseObject(JSON.toJSONString(facts.get("OUTPUT"), SerializerFeature.DisableCircularReferenceDetect), clazz);

    }

    public BizflowResp dealRunBizFlow(BizFlowReq executeReq, String scene) {
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        Callable<BizflowResp> bizFlowRespCallable = () -> {
            commonReqParams.applyToCurrentThread();
            SystemPlanExecBo systemPlanExecBo = new SystemPlanExecBo();
            systemPlanExecBo.setBizSerial(executeReq.getBizSerial());
            systemPlanExecBo.setBizKey(configs.getLendProcessBizFlowV2().get(scene));
            systemPlanExecBo.setFacts(executeReq.getFacts());
            BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo);
            return bizSystemBo.getBizflowResp();
        };
        BizflowResp resp = null;
        try {
            Future<BizflowResp> bizFlowRespFuture = taskExecutor.submit(bizFlowRespCallable);
            resp = bizFlowRespFuture.get(configs.getLendCouponMarketV2SparklingTime(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            log.warn("借款营销优惠券调用sparkling超时:bizKey-{}", executeReq.getBizKey(), e);
        } catch (Exception e) {
            log.warn("借款营销优惠券调用sparkling异常:bizKey-{}", executeReq.getBizKey(), e);
        }
        return resp;
    }

}
