package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * @desc ：修复线上转线下
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixDCPRepayPlanFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private RedisSerivce redisSerivce;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FundLimitRateService fundLimitRateService;
    @Autowired
    private Configs configs;
    @Resource(name = "commonThreadPoolExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Override
    public void fix(FixRepayPlanContext<CommFixRepayPlanReq> context) {
        threadPoolTaskExecutor.execute(() -> {
            syncPlan(context.getBizData());
        });
    }

    public void syncPlan(CommFixRepayPlanReq bizData) {
        try {
            String stageOrderNo = bizData.getStageOrderNo();
            String bizSerial = bizData.getExtraParams();
            String redisKey = bizSerial + "-" + stageOrderNo;
            DbKeyThreadlocalStore.setBankThreadLocal(bizData.getBank());

            RepayPlanStoreResult repayPlanStoreResult;
            if (!redisSerivce.cacheContain(redisKey)) {
                while (true) {
                    if (configs.getBankAssetidList().containsKey("skip_aibank_dcp")) {
                        break;
                    }
                    StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
                    Random random = new Random();
                    Thread.sleep(random.nextInt(10) * 1000);
                    log.info("FixDCPRepayPlanFixer,开始获取资方还款计划：{}", redisKey);
                    repayPlanStoreResult = fundGatewayAdaptor.sendMsg(bizData.getBank(), TransCodeEnum.REPAY_PLAN_QUERY, JSON.toJSONString(order), RepayPlanStoreResult.class);
                    if (repayPlanStoreResult == null || !StatusEnum.SUCCESS.equals(repayPlanStoreResult.getStatus())) {
                        log.info("FixDCPRepayPlanFixer,未获取到还款计划,缓存 key：{}", redisKey);
                        continue;
                    }
                    Integer timeout = 60;
                    redisSerivce.set(redisKey, JSONObject.toJSONString(repayPlanStoreResult), timeout, TimeUnit.MINUTES);
                    break;
                }
            }
        } catch (Exception e) {
            log.warn("FixDCPRepayPlanFixer,异常", e);
        }
    }


    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.FIX_DCP_REPAY_PLAN.equals(context.getFixRepayPlanScene());
    }
}