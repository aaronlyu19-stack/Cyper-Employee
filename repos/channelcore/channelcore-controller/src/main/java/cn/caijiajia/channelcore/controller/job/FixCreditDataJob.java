package cn.caijiajia.channelcore.controller.job;


import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.channelcore.components.bizflow.credit.HandleDeductResultProcess07;
import cn.caijiajia.channelcore.components.bizflow.lend.submit.HandleContractProcess;
import cn.caijiajia.channelcore.components.bizflow.lend.submit.LendBindCardProcess;
import cn.caijiajia.channelcore.components.bizflow.lend.submit.SyncAuditResultProcess;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditContext;
import cn.caijiajia.channelcore.components.domain.credit.SyncAuditResultBO;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendContext;
import cn.caijiajia.channelcore.components.domain.lend.LendSyncAuditResultBO;
import cn.caijiajia.channelcore.components.integration.tradeengine.TradeEngineProxy;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.credit.CreditDbService;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.constants.channelfront.BizFact;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.enums.ContractStatusEnum;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.constants.enums.ScenePeriod;
import cn.caijiajia.channelcore.constants.enums.TradeModel;
import cn.caijiajia.channelcore.repository.JobCommonBo;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.repository.entity.UserApplyLog;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderExtRepo;
import cn.caijiajia.channelcore.repository.settlerule.UserApplyLogRepo;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.tradengine.apply.common.resp.AccountSyncResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * ares批量接口处理
 * @author xiayu
 */
@Slf4j
@JobInfo(jobName = "fixApplyDataJob")
public class FixCreditDataJob extends BaseJob<UserApplyLog> {
    @Autowired
    private UserApplyLogRepo userApplyLogRepo;

    @Autowired
    private CreditDbService creditDbService;

    @Autowired
    private BizFlowEngineService bizFlowEngineService;

    @Autowired
    private TradeEngineProxy tradeEngineProxy;


    @Resource
    private ConfigIntegrationService configIntegrationService;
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
    public List<UserApplyLog> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit, String externalData) {
        String bizSerial = Optional.ofNullable(externalData).map(JSON::parseObject).map(e -> e.getString("bizSerial")).orElse(null);
        List<String> bizSerialList = null;
        if (StringUtils.isNotBlank(bizSerial)) {
            String[] split = bizSerial.split(",");
            bizSerialList = Arrays.asList(split);
        }
        JobCommonBo jobCommonBo = JobCommonBo.builder()
                .bizSerials(bizSerialList)
                .shardingTotal(shardingTotal)
                .shardingItem(shardingItem)
                .limtCnt(limit).build();
        return userApplyLogRepo.queryHandleData(jobCommonBo);
    }

    @Override
    protected String distributedLockKey(UserApplyLog userApplyLog) {
        return "xdchannelcore:or:fixCreditDataJob:" + userApplyLog.getSerial();
    }

    /**
     * 处理
     * @param userApplyLog 文件请求
     */
    @Override
    public void process(UserApplyLog userApplyLog) {
        log.info("开始处理fixCreditDataJob, serial{}", userApplyLog.getSerial());
        fixData(userApplyLog);
        log.info("处理结束, fixCreditDataJob{}", userApplyLog.getSerial());
    }




    /**
     * 修复数据
     * @param userApplyLog userApplyLog
     */
    private void fixData(UserApplyLog userApplyLog) {
        String innerSerial = userApplyLog.getLawId();
        try {
            BfFlowInfo bfFlowInfo = bizFlowEngineService.findBizFlowTaskByBizSerial(innerSerial);
            log.info("fixLendDataJob, serial {}, bfFlowInfo {}", innerSerial, JSON.toJSON(bfFlowInfo));
            CreditContext creditContext = Optional.ofNullable(bfFlowInfo).map(BfFlowInfo::getRequestParam)
                    .map(JSON::parseObject)
                    .map(e -> e.getString("value"))
                    .map(e -> JSON.parseObject(e, CreditContext.class)).orElse(null);
            refresh(creditContext, bfFlowInfo, userApplyLog);
            // 同步结果到ac
            AccountSyncResp accountSyncResp = tradeEngineProxy.syncAuditResult(creditContext.getCreditApplyInfoBo(), creditContext.getConfigBo());
            creditDbService.handleSyncResult(creditContext.getCreditApplyInfoBo(), accountSyncResp);

        } catch (Exception e) {
            log.info("fixLendDataJob error, innerSerial {}]", innerSerial, e);
        }


    }

    private void refresh(CreditContext creditContext, BfFlowInfo bfFlowInfo, UserApplyLog userApplyLog) {
        ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(creditContext.getChannel());
        creditContext.setConfigBo(channelConfigBo);
        creditContext.setChannel(Constants.HB_ROUTENAME);
        creditContext.getCreditApplyInfoBo().setChannel(Constants.HB_ROUTENAME);
        CreditApplyInfoBo creditApplyInfoBo = creditContext.getCreditApplyInfoBo();
        SyncAuditResultBO syncAuditResultBO = Optional.ofNullable(bfFlowInfo).map(BfFlowInfo::getFacts)
                    .map(JSON::parseObject)
                    .map(e -> e.getString(BizFact.SYNC_RESULT_REQUEST.getCode()))
                    .map(e -> JSON.parseObject(e, SyncAuditResultBO.class)).orElse(null);
        syncAuditResultBO.setChannel(Constants.HB_ROUTENAME);
        creditApplyInfoBo.setSyncAuditResultBO(syncAuditResultBO);

    }
}
