package cn.caijiajia.fundcore.job.flow.restore;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.FunctionGraySwitchKeyEnum;
import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.flow.BizFlowJobBsKeyService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.bizflow.BizFlowService;
import cn.caijiajia.fundcore.service.fundcore.batch.FundCoreFlowRestoreService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.util.FunctionGraySwitchUtil;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import de.danielbechler.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.BIZ_FLOW_RESTORE_REDIS_SUFFIX;

/**
 * 重试补偿任务
 *
 * @author wangjingyuan
 * @date 2019-05-14
 */
@Slf4j
@JobInfo
public class FundCoreNonBusinessFlowRestoreJob extends FundcoreJobExecutor {

    @Autowired
    private FundCoreFlowRestoreService fundCoreFlowRestoreService;

    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowService bizFlowService;

    @Autowired
    private RedisSerivce redisSerivce;

    @Autowired
    private RedisSerivce redisService;

    @Autowired
    private BfFlowService flowService;

    @Autowired
    private BizFlowJobBsKeyService bizFlowJobBsKeyService;

    @Override
    protected void executeInternal(String externalData) {

        if (jobTempCancelInterceptor.intercept()) {
            return;
        }

        AtomicLong removeBizFlowCount = new AtomicLong(0L);
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        if (configs.getNonBusinessFlowConf() != null && CollectionUtils.isNotEmpty(configs.getNonBusinessFlowConf().get(bank))) {
            log.info("查询非业务相关业务流key：{}, bank {}", bizFlowJobBsKeyService.queryNonBusinessBizFlowBizKey(bank), bank);
            List<BfFlowInfo> bfFlowInfoList;
            if (FunctionGraySwitchUtil.isSwitchOn(FunctionGraySwitchKeyEnum.GET_BIZ_FLOW_BY_NEW_FUNCTION, bank, configs.getFunGrayConfig())) {
                bfFlowInfoList = fundCoreFlowRestoreService.getInitBfFlowListByDynamicParams(bizFlowJobBsKeyService.queryNonBusinessBizFlowBizKey(bank));
            } else {
                bfFlowInfoList = fundCoreFlowRestoreService.getInitBfFlowList(bizFlowJobBsKeyService.queryNonBusinessBizFlowBizKey(bank));
            }

            removeInconformityBank(bfFlowInfoList, bank, removeBizFlowCount);
            log.info("process init flow count is {} remove count is {} current bank is {}", CollectionUtils.isEmpty(bfFlowInfoList) ? 0 : bfFlowInfoList.size(), removeBizFlowCount.get(), bank);
            fundCoreFlowRestoreService.processTask(bfFlowInfoList, bank);
            if (FunctionGraySwitchUtil.isSwitchOn(FunctionGraySwitchKeyEnum.GET_BIZ_FLOW_BY_NEW_FUNCTION, bank, configs.getFunGrayConfig())) {
                bfFlowInfoList = fundCoreFlowRestoreService.getPausedBfFlowListByDynamicParams(bizFlowJobBsKeyService.queryNonBusinessBizFlowBizKey(bank));
            } else {
                bfFlowInfoList = fundCoreFlowRestoreService.getPausedBfFlowList(bizFlowJobBsKeyService.queryNonBusinessBizFlowBizKey(bank));
            }

            removeBizFlowCount.set(0L);
            removeInconformityBank(bfFlowInfoList, bank, removeBizFlowCount);
            log.info("process paused flow count is {} remove count is {} current bank is {}", CollectionUtils.isEmpty(bfFlowInfoList) ? 0 : bfFlowInfoList.size(), removeBizFlowCount.get(), bank);
            fundCoreFlowRestoreService.processTask(bfFlowInfoList, bank);
        }
    }

    private void removeInconformityBank(List<BfFlowInfo> bfFlowInfoList, String bank, AtomicLong removeBizFlowCount) {
        if (CollectionUtils.isEmpty(bfFlowInfoList)) {
            return;
        }

        Iterator<BfFlowInfo> iterator = bfFlowInfoList.iterator();
        while (iterator.hasNext()) {
            BfFlowInfo info = iterator.next();
            if (info == null || info.getRequestParam() == null || info.getExecStatus() == null) {
                continue;
            }
            JSONObject jsonObject = JSONObject.parseObject(JSONObject.parseObject(info.getRequestParam()).getString("value"));
            if (jsonObject.containsKey("bank") && !bank.equals(jsonObject.getString("bank"))) {
                iterator.remove();
                removeBizFlowCount.incrementAndGet();
                if (BizFlowStatus.PAUSED.name().equals(info.getExecStatus())) {
                    addBizSerialToRedis(jsonObject.getString("bank"), info.getBizSerial());
                }
            } else {
                BfFlowInfo updateFlowInfo = new BfFlowInfo();
                updateFlowInfo.setUpdatedAt(new Date());
                updateFlowInfo.setId(info.getId());
                bizFlowService.updateBizFlowByKeySelective(updateFlowInfo);
            }
        }
        log.info("fundcore restore job from db after filter count is {}, bank {}", bfFlowInfoList.size(), bank);

        // 数据很小，小于一定比例，从缓存取
        if (bfFlowInfoList.size() < shouldRestoreTotalCnt()) {
            log.info("fundcore restore job from db count less should count {}", bfFlowInfoList.size(), shouldRestoreTotalCnt());
            List<BfFlowInfo> bfFlowInfosFromRedis = getBizFowBizSerialFormRedis(bank);
            if (!CollectionUtils.isEmpty(bfFlowInfosFromRedis)) {
                bfFlowInfoList.addAll(bfFlowInfosFromRedis);
            }
        } else {
            deleteRedis(buildRedisKey(bank));
        }

        log.info("fundcore restore job final handler count is {}, bank {}", bfFlowInfoList.size(), bank);
    }


    private List<BfFlowInfo> getBizFowBizSerialFormRedis(String bank) {
        try {
            String redisKey = buildRedisKey(bank);
            Set<String> bizSerials = redisService.getSet(redisKey, 500L);
            List<BfFlowInfo> bfFlowInfoList = flowService.queryBizFlowInfoList(new ArrayList<>(bizSerials), Lists.newArrayList(BizFlowStatus.PAUSED.name()));
            log.info("从缓存中获取需要当前资方匹配的bizSerial为{}, 资方 {}, 查询数据库符合条件笔数 {}", bizSerials, bank, Collections.isEmpty(bfFlowInfoList) ? 0 : bfFlowInfoList.size());
            deleteRedis(redisKey);
            if (!Collections.isEmpty(bfFlowInfoList)) {
                return bfFlowInfoList;
            }
        } catch (Exception e) {
            log.info("get restore bizflow error.");
        }

        return null;
    }


    private void addBizSerialToRedis(String bank, String bizSerial) {
        redisSerivce.setSetKeyValue(buildRedisKey(bank), bizSerial);
    }

    private Integer getFlowRestoreSize() {
        try {
            return Optional.ofNullable(configs.getFlowRestoreSize()).orElse(500);
        } catch (Exception e) {
            return 500;
        }
    }

    private Integer shouldRestoreTotalCnt() {
        return getFlowRestoreSize() / 4;
    }

    private String buildRedisKey(String bank) {
        return String.join("_", bank, BIZ_FLOW_RESTORE_REDIS_SUFFIX);
    }

    private void deleteRedis(String redisKey) {
        try {
            redisService.delete(new String[]{redisKey});
        } catch (Exception e) {
            log.warn("delete redis error, key {}", redisKey, e);
        }
    }
}
