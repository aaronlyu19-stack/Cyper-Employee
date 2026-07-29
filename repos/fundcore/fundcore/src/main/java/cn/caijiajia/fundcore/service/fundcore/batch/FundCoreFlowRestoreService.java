package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.bizflow.process.mapper.FundCoreBizFlowRestoreMapper;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BaseDbService;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class FundCoreFlowRestoreService {
    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Resource
    protected TaskExecutor taskExecutor;
    @Autowired
    protected DistributedLock distributedLock;
    @Autowired
    protected BizFlowClient bizFlowClient;
    @Autowired
    private FundCoreBizFlowRestoreMapper customizeBizFlowMapper;
    @Autowired
    private Configs configs;

    @Autowired
    private BaseDbService baseDbService;

    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;


    //: 根据bizKey，execStatus，bizSerial，查询INIT状态的决策流信息
    public List<BfFlowInfo> getAibankInitBfFlowList(List<String> bsKeyList, List<String> bizSerialList) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria()
                .andBizKeyIn(bsKeyList)
                .andExecStatusEqualTo(BizFlowStatus.INIT.toString())
                .andBizSerialIn(bizSerialList);
        bfFlowInfoExample.setOrderByClause("id limit 1000");
        //查询符合条件的信息
        return bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
    }

    //: 根据bizKey，execStatus，bizSerial，查询PAUSED状态的决策流信息
    public List<BfFlowInfo> getAibankPausedBfFlowList(List<String> bsKeyList, List<String> bizSerialList) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria()
                .andBizKeyIn(bsKeyList)
                .andBizSerialIn(bizSerialList)
                .andExecStatusEqualTo(BizFlowStatus.PAUSED.toString());
        bfFlowInfoExample.setOrderByClause("updated_at limit 1000");
        //查询符合条件的信息
        return bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
    }

    public List<BfFlowInfo> getInitBfFlowList(List<String> bsKeyList) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria()
                .andBizKeyIn(bsKeyList)
                .andExecStatusEqualTo(BizFlowStatus.INIT.toString())
                .andCreatedAtLessThan(new DateTime().minusMinutes(2).toDate());
        bfFlowInfoExample.setOrderByClause("id limit 1000");
        //查询符合条件的信息
        return bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
    }

    public List<BfFlowInfo> getInitBfFlowListByDynamicParams(List<String> bsKeyList) {
        Map<String, Object> paramMap = new HashMap<>(4);
        paramMap.put("endTime", new DateTime().minusMinutes(2).toDate());
        paramMap.put("execStatus", BizFlowStatus.INIT.toString());
        paramMap.put("bizKeyList", bsKeyList);
        paramMap.put("orderByClause", "updated_at");

        paramMap.put("limit", 1000);
        if (baseDbService.getCommonSwitch()) {
            //表存在大字段，切数据存在较频繁的清理删除，MySQL优化会偶发走错执行计划，使用idx_updated_at索引，导致慢查，该sql查询添加强制索引
            if(YesNoEnum.YES.name().equals(configs.getForceindexFlag())){
                paramMap.put("forceIndex", true);
            }
            paramMap.put("v_fund", DbKeyThreadlocalStore.getBankThreadLocal());
        }
        //查询符合条件的信息
        return customizeBizFlowMapper.getBfFlowInfos(paramMap);
    }

    public List<BfFlowInfo> getPausedBfFlowList(List<String> bsKeyList) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria()
                .andBizKeyIn(bsKeyList)
                .andExecStatusEqualTo(BizFlowStatus.PAUSED.toString());

        bfFlowInfoExample.setOrderByClause("updated_at limit " + getFlowRestoreSize().toString());
        //查询符合条件的信息
        return bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
    }

    public List<BfFlowInfo> getPausedBfFlowListByDynamicParams(List<String> bsKeyList) {
        Map<String, Object> paramMap = new HashMap<>(4);
        paramMap.put("execStatus", BizFlowStatus.PAUSED.toString());
        paramMap.put("bizKeyList", bsKeyList);
        paramMap.put("orderByClause", "updated_at");
        paramMap.put("limit", getFlowRestoreSize());

        if (baseDbService.getCommonSwitch()) {
            paramMap.put("v_fund", DbKeyThreadlocalStore.getBankThreadLocal());
            //表存在大字段，切数据存在较频繁的清理删除，MySQL优化会偶发走错执行计划，使用idx_updated_at索引，导致慢查，该sql查询添加强制索引
            if(YesNoEnum.YES.name().equals(configs.getForceindexFlag())){
                paramMap.put("forceIndex", true);
            }
        }

        log.info("query bf flow param is {}", paramMap);
        return customizeBizFlowMapper.getBfFlowInfos(paramMap);
    }


    private Integer getFlowRestoreSize() {
        try {
            return Optional.ofNullable(configs.getFlowRestoreSize()).orElse(500);
        } catch (Exception e) {
            return 500;
        }
    }

    public void processTask(List<BfFlowInfo> bizFlowReqs, String bank) {
        if (bizFlowReqs == null || bizFlowReqs.isEmpty()) {
            return;
        }
        ConcurrentLinkedQueue<BfFlowInfo> queue = new ConcurrentLinkedQueue<>(bizFlowReqs);

        int threadCount = Math.min(10, bizFlowReqs.size());
        CountDownLatch countDownLatch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            try {
                taskExecutor.execute(new BatchThread(queue, countDownLatch, bank));
            } catch (Exception e) {
                log.error("submit task error", e);
                countDownLatch.countDown();
            }
        }

        try {
            Integer timeOut = configs.getQueryTimeOutConfig().getOrDefault("BIZ_FLOW", 30);
            boolean finished = countDownLatch.await(timeOut, TimeUnit.MINUTES);
            if (!finished) {
                log.warn("业务流恢复任务等待超时，bank={}", bank);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("latch error", e);
        } catch (Exception e) {
            log.warn("latch error", e);
        }
    }



    class BatchThread implements Runnable {
        private ConcurrentLinkedQueue<BfFlowInfo> queue;
        private CountDownLatch countDownLatch;
        private String bank;

        BatchThread(ConcurrentLinkedQueue<BfFlowInfo> queue, CountDownLatch countDownLatch, String bank) {
            this.queue = queue;
            this.countDownLatch = countDownLatch;
            this.bank = bank;
        }

        @Override
        public void run() {
            BfFlowInfo bizFlowReq;
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                while ((bizFlowReq = queue.poll()) != null) {
                    boolean locked = false;
                    try {
                        locked = distributedLock.tryLock("docking trade:" + bizFlowReq.getBizSerial());
                        if (locked) {
                            log.info("恢复业务流：{}", bizFlowReq.getBizSerial());
                            if (bizFlowReq.getBizKey().startsWith("PF")) {
                                planBizSystemTriggerService.rerunSystemPlanV2(bizFlowReq.getBizKey(), bizFlowReq.getBizSerial(), true);
                            } else {
                                bizFlowClient.restoreBizFlow(bizFlowReq.getBizKey(), bizFlowReq.getBizSerial()).execute();
                            }
                        }
                    } catch (Exception ex) {
                        log.warn("fundcore pipeline error:" + bizFlowReq.getBizSerial(), ex);
                    } finally {
                        if (locked) {
                            distributedLock.unlock("docking trade:" + bizFlowReq.getBizSerial());
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("执行线下还款异常", e);
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
                countDownLatch.countDown();
            }
        }
    }
}
