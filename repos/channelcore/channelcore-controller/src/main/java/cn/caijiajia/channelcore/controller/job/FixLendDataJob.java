package cn.caijiajia.channelcore.controller.job;


import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.channelcore.components.bizflow.lend.submit.HandleContractProcess;
import cn.caijiajia.channelcore.components.bizflow.lend.submit.LendBindCardProcess;
import cn.caijiajia.channelcore.components.bizflow.lend.submit.SyncAuditResultProcess;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendContext;
import cn.caijiajia.channelcore.components.domain.lend.LendSyncAuditResultBO;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.enums.*;
import cn.caijiajia.channelcore.repository.JobCommonBo;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderExtRepo;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

/**
 * ares批量接口处理
 * @author xiayu
 */
@Slf4j
@JobInfo(jobName = "fixLendDataJob")
public class FixLendDataJob extends BaseJob<LendOrderExt> {
    @Autowired
    private LendOrderExtRepo lendOrderExtRepo;

    @Autowired
    private LendBindCardProcess lendBindCardProcess;
    @Autowired
    private HandleContractProcess handleContractProcess;

    @Autowired
    private SyncAuditResultProcess syncAuditResultProcess;
    @Autowired
    private LendDbService lendDbService;

    @Autowired
    private BizFlowEngineService bizFlowEngineService;
    /**
     * 查询需要处理的数据
     *
     * @param shardingTotal 总分区
     * @param shardingItem  当前分区
     * @param limit         条数
     * @param externalData externalData
     * @return 要处理的批次号
     */
    @Override
    public List<LendOrderExt> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit, String externalData) {
        String bizSerial = Optional.ofNullable(externalData).map(JSON::parseObject).map(e -> e.getString("bizSerial")).orElse(null);
        JobCommonBo jobCommonBo = JobCommonBo.builder()
                .shardingTotal(shardingTotal)
                .shardingItem(shardingItem)
                .limtCnt(limit).build();
        return lendOrderExtRepo.queryHandleData(jobCommonBo, LendSubmitStatusEnum.DENIED.name(),
                ContractStatusEnum.PROCESSING.name(),
                TradeModel.FBP.name(), bizSerial);
    }

    @Override
    protected String distributedLockKey(LendOrderExt lendOrderExt) {
        return "xdchannelcore:or:fixLendDataJob:" + lendOrderExt.getSerial();
    }

    /**
     * 处理
     * @param lendOrderExt 文件请求
     */
    @Override
    public void process(LendOrderExt lendOrderExt) {
        log.info("开始处理fixLendDataJob, serial{}", lendOrderExt.getSerial());
        fixData(lendOrderExt);
        log.info("处理结束, fixLendDataJob{}", lendOrderExt.getSerial());
    }




    /**
     * 修复数据
     * @param lendOrderExt lendOrderExt
     */
    private void fixData(LendOrderExt lendOrderExt) {
        String innerSerial = lendOrderExt.getInnerSerial();
        try {
            BfFlowInfo bfFlowInfo = bizFlowEngineService.findBizFlowTaskByBizSerial(innerSerial);
            log.info("fixLendDataJob, serial {}, bfFlowInfo {}", innerSerial, JSON.toJSON(bfFlowInfo));
            LendContext lendContext = Optional.ofNullable(bfFlowInfo).map(BfFlowInfo::getRequestParam)
                    .map(JSON::parseObject)
                    .map(e -> e.getString("value"))
                    .map(e -> JSON.parseObject(e, LendContext.class)).orElse(null);
            refresh(lendContext, bfFlowInfo, lendOrderExt);
            // 绑卡
            lendBindCardProcess.process(null, lendContext);
            // 协议
            handleContractProcess.process(null, lendContext);
            // 同步结果
            syncAuditResultProcess.process(null, lendContext);
        } catch (Exception e) {
            log.info("fixLendDataJob error, innerSerial {}]", innerSerial, e);
        }


    }

    private void refresh(LendContext lendContext, BfFlowInfo bfFlowInfo, LendOrderExt lendOrderExt) {
        lendContext.setChannel(Constants.HB_ROUTENAME);
        lendContext.getLendApplyInfoBo().setChannel(Constants.HB_ROUTENAME);
        LendApplyInfoBo lendApplyInfoBo = lendContext.getLendApplyInfoBo();
        LendSyncAuditResultBO lendSyncAuditResultBO = lendApplyInfoBo.getLendSyncAuditResultBO();
        if (lendSyncAuditResultBO == null) {
            lendSyncAuditResultBO = Optional.ofNullable(bfFlowInfo).map(BfFlowInfo::getFacts)
                    .map(JSON::parseObject)
                    .map(e -> e.getString("syncResultRequest"))
                    .map(e -> JSON.parseObject(e, LendSyncAuditResultBO.class)).orElse(null);
            if (lendSyncAuditResultBO == null) {
                lendDbService.updateLendOrderInfoStatus(lendOrderExt.getSerial(), lendOrderExt.getChannel(), null, LendSubmitStatusEnum.AUDITING, null, null);
                lendDbService.updateContractStatus(lendOrderExt.getSerial(), lendOrderExt.getChannel(), null, ContractStatusEnum.SYNC_FAILURE);
            }
            lendContext.setChannel(Constants.HB_ROUTENAME);
        }
        lendApplyInfoBo.setUserCardInfo(lendSyncAuditResultBO.getUserCardInfo());
        lendApplyInfoBo.setContractSnapshots(lendSyncAuditResultBO.getContractSnapshots());
        lendApplyInfoBo.setSceneCode(Constants.LOAN_STEP);
        lendApplyInfoBo.setScenePeriod(ScenePeriod.CREDIT_PRODUCT.name());
        lendSyncAuditResultBO.setChannel(Constants.HB_ROUTENAME);
        lendApplyInfoBo.setLendSerial(lendSyncAuditResultBO.getLendSerial());
        lendApplyInfoBo.setLendSyncAuditResultBO(lendSyncAuditResultBO);
        lendApplyInfoBo.setSubmitStatus(LendSubmitStatusEnum.DENIED);
    }
}
