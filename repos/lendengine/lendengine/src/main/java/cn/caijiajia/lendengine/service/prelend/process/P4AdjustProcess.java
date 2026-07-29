package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.bo.CommonReqParams;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.preloan.PendingLendRequestBo;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.common.preloan.PreLendExecutionReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.HttpFuseUtils;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseConfig;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseResp;
import cn.caijiajia.lendengine.service.prelend.BizFlowPreLendService;
import cn.caijiajia.riskbizcore.common.req.PreLendAdjustReq;
import cn.caijiajia.riskbizcore.common.resp.PreLendAdjustResp;
import cn.caijiajia.riskbizcore.feignclient.LimitBizcoreFeignClinet;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.concurrent.*;

/**
 * 预借款-调额调价
 *
 * @author gyk
 * @date 2022/4/17 04:54 PM
 */
@Slf4j
@Service
public class P4AdjustProcess extends BizFlowPreLendService {

    @Autowired
    private LimitBizcoreFeignClinet bizCoreFeignClient;

    @Resource(name = "bizflowThreadPoolExecutor")
    private Executor threadPoolTaskExecutorForBizFlow;

    @Resource
    private Configs configs;


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public ProcessResult dealProcess(ProcessContext<PreLoanProcessContext> context) {

        // 获取请求和授信状态
        PreLendExecutionReq req = context.getRequestParam().getPreLendExecutionReq();
        PendingLendRequestBo pendingLendRequest = context.getRequestParam().getPendingLendRequestBo();
        // 构建参数
        PreLendAdjustReq preLendAdjustReq = buildAdjustParam(req.getUid(), req, pendingLendRequest.getCreatedAt());
        // 执行调额调价
        Integer adjustAsyncOpen = configs.getAdjustAsyncOpen();
        if (adjustAsyncOpen == 0) {
            callPreLendAdjustSync(preLendAdjustReq);
        } else {
            callPreLendAdjust(preLendAdjustReq);
        }

        return createSuccessProcessResult();
    }

    /**
     * 调额调价参数
     *
     * @param uid       用户ID
     * @param req       预借请求对象，包含借入金额、贷款生命令牌、阶段、还款方式等信息
     * @param createdAt 借款申请时间
     * @return PreLendAdjustReq 预借调整请求对象，封装了用户ID、借款金额、贷款序列号、阶段、还款方式、渠道信息及扩展参数
     */
    public PreLendAdjustReq buildAdjustParam(String uid, PreLendExecutionReq req, Date createdAt) {
        PreLendAdjustReq preLendAdjustReq = new PreLendAdjustReq();
        // 设置基本用户信息和借款信息
        preLendAdjustReq.setUid(uid);
        preLendAdjustReq.setAmount(req.getLendAmount());
        preLendAdjustReq.setSerialNo(req.getLoanLifeToken());
        preLendAdjustReq.setStage(req.getStage());
        preLendAdjustReq.setRepayWay(req.getRepaymentWayType());

        // 设置贷款来源，默认为APP，可从线程局部变量中获取请求渠道并大写化
        String lendSource = LendSourceCode.APP.name();
        if (StringUtils.isNotEmpty(ParameterThreadLocal.getRequestChannel())) {
            lendSource = ParameterThreadLocal.getRequestChannel().toUpperCase();
        }
        preLendAdjustReq.setChannel(lendSource);

        // 将预借请求对象转换为JSON，添加业务类型和预借款申请时间，存入扩展参数中
        JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(req,
                SerializerFeature.DisableCircularReferenceDetect));
        jsonObject.put("businessType", req.getBizType());
        jsonObject.put("preLoanApplyTime", createdAt);
        preLendAdjustReq.setExtendParams(jsonObject);

        return preLendAdjustReq;
    }


    /**
     * 执行调额调价接口
     *
     * @param preLendAdjustReq 额调价请求参数
     */
    private void callPreLendAdjust(PreLendAdjustReq preLendAdjustReq) {
        // 创建当前线程的通用请求参数
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        CompletableFuture<Void> voidCompletableFuture = CompletableFuture.runAsync(() -> {
            // 将通用请求参数应用到当前线程
            commonReqParams.applyToCurrentThread();
            bizCoreFeignClient.preLendAdjust(preLendAdjustReq);
        }, threadPoolTaskExecutorForBizFlow);
        voidCompletableFuture.exceptionally(throwable -> {
            // 捕获并处理异常
            Throwable cause = throwable.getCause();
            log.error("预借款调额调价异步任务发生异常", cause);
            return null;
        });
    }

    /**
     * 同步执行调额调价接口
     *
     * @param preLendAdjustReq 额调价请求参数
     */
    private void callPreLendAdjustSync(PreLendAdjustReq preLendAdjustReq) {
        HttpFuseResp<Object> fuseResp;
        fuseResp = HttpFuseUtils.doPostWithFuse(() -> bizCoreFeignClient.preLendAdjust(preLendAdjustReq),
                HttpFuseConfig.of(configs.getPreLendAdjustTimeOut(), true),
                () -> true);
        if (fuseResp.isFused()) {
            LELog.warn(log, null, () -> LogPayLoad.of("执行调额调价熔断", preLendAdjustReq));
        }
    }
}
