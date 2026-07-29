package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.applycenter.common.constant.AccountStatusEnum;
import cn.caijiajia.applycenter.common.resp.ApplySubmitRecordResp;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditResultSyncParams;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.credit.CreditApplyResultService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.degradation.impl.ApiDegradationServiceImpl;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

/**
 * 重资产授信结果同步
 *
 * @author wuxiaoxing
 * @date 2024/11/14 18:11
 */
@Slf4j
@JobInfo
public class HeavyAssetCreditResultSyncJob extends JobExecutor {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ApplycenterFeignClient applycenterFeignClient;
    @Autowired
    private BusinessTypeBindUtil businessTypeBindUtil;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private BizFlowClient bizFlowClient;
    @Resource
    private ICreditResultService creditResultService;
    @Autowired
    private ApiDegradationServiceImpl apiDegradationService;
    @Resource
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private CreditApplyResultService creditApplyResultNotify;

    private static final List<String> AUDIT_FINAL_STATUS = Lists.newArrayList("ACCEPTED", "DENIED", "REAL_NAME_AUTH_REJECT", "CHECK_DENIED", "CHECK_FAIL");
    private static final List<String> BF_STATUS = Lists.newArrayList("PAUSED", "CALLBACK");

    /**
     * 重资产授信结果同步
     *
     * @param externalData job参数
     * @return 无异常则成功
     */
    @Override
    public JobResult execute(String externalData) {
        CreditResultSyncParams creditResultSyncParams = JSON.parseObject(externalData, CreditResultSyncParams.class);
        if (CollectionUtils.isNotEmpty(creditResultSyncParams.getLawIds())) {
            //按lawid传参处理
            queryAndDealByLawIds(creditResultSyncParams.getLawIds());
        } else {
            //查询卡单记录并处理
            queryAndDeal(creditResultSyncParams.getStartTime(), creditResultSyncParams.getEndTime(), 0L, creditResultSyncParams.getLimits(), creditResultSyncParams.getChannel());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void queryAndDealByLawIds(List<String> lawIds) {
        List<UserApply> userApplyList = userApplyWrapMapper.queryAuditingUserApplys(0L, null, null, null, StringUtils.join(lawIds, ","), null);
        if (CollectionUtils.isNotEmpty(userApplyList)) {
            // 同步授信状态
            syncCreditStatus(userApplyList);
        }
    }

    private void queryAndDeal(Date beginTime, Date endTime, Long startId, Integer limits, String channel) {
        List<UserApply> userApplyList = userApplyWrapMapper.queryAuditingUserApplys(startId, beginTime, endTime, limits, null, channel);
        log.info("查询到卡件的授信记录数目：{}", userApplyList.size());
        if (CollectionUtils.isNotEmpty(userApplyList)) {
            // 同步授信状态
            syncCreditStatus(userApplyList);
            // 继续下一批次
            queryAndDeal(beginTime, endTime, userApplyList.get(userApplyList.size() - 1).getId(), limits, channel);
        }
    }

    // 同步授信状态
    private void syncCreditStatus(List<UserApply> userApplyList) {
        for (UserApply userApply : userApplyList) {
            if (!CreditStatusEnum.isAuditing(userApply.getStatus())) {
                log.warn("{} 授信非审批中，忽略同步!", userApply.getLawid());
                continue;
            }
            ApplySubmitRecordResp applySubmitRecord = applycenterFeignClient.getApplySubmitRecord(userApply.getUid(), userApply.getLawid());
            //查询ac同步终态记录，终态则处理
            if (Objects.nonNull(applySubmitRecord) && AUDIT_FINAL_STATUS.contains(applySubmitRecord.getAuditStatus())) {
                CreditAssetResultRabbitMqRequest creditAssetResultRabbitMqRequest = new CreditAssetResultRabbitMqRequest();
                creditAssetResultRabbitMqRequest.setUid(userApply.getUid());
                creditAssetResultRabbitMqRequest.setLawId(userApply.getLawid());
                creditAssetResultRabbitMqRequest.setChannel(userApply.getChannel());
                List<CreditAssetResultRabbitMqRequest.AuditResultDetail> auditResultDetailList = Lists.newArrayList();
                CreditAssetResultRabbitMqRequest.AuditResultDetail auditResultDetail = new CreditAssetResultRabbitMqRequest.AuditResultDetail();
                auditResultDetail.setAssetType(AccountStatusEnum.HEAVY_ASSET.name());
                if (!CreditStatusEnum.ACCEPTED.name().equals(applySubmitRecord.getAuditStatus())) {
                    // 重资产授信拒绝
                    creditAssetResultRabbitMqRequest.setResult(CreditStatusEnum.DENIED.name());
                    auditResultDetail.setStatus(CreditStatusEnum.DENIED.name());
                } else {
                    creditAssetResultRabbitMqRequest.setResult(CreditStatusEnum.ACCEPTED.name());
                    // 授信通过，查询重资产账户
                    String businessType = businessTypeBindUtil.bindHeavyBusinessType(BusinessTypeEnum.API_ASSET.name(), userApply.getChannel());
                    GetLimitReq getLimitReq = new GetLimitReq();
                    getLimitReq.setUid(userApply.getUid());
                    getLimitReq.setBusinessTypes(Lists.newArrayList(businessType));
                    List<GetLimitResp> getLimitResps = creditAccountFeignClient.listLimitsV1(getLimitReq);
                    if (CollectionUtils.isEmpty(getLimitResps)) {
                        log.warn("{} 授信通过，但无重资产账户，忽略同步!", userApply.getLawid());
                        continue;
                    }
                    // 重资产授信通过
                    auditResultDetail.setStatus(CreditStatusEnum.ACCEPTED.name());
                }
                auditResultDetailList.add(auditResultDetail);
                creditAssetResultRabbitMqRequest.setAuditResultDetail(auditResultDetailList);

                if (SystemChannel.contain(userApply.getChannel())) {
                    // 新渠道走拉起bizflow流程
                    dealCreditResult(userApply, creditAssetResultRabbitMqRequest);
                } else {
                    // 老渠道走消费消息流程
                    HttpReqContextLocal.creation();
                    HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, userApply.getChannel());
                    creditApplyResultNotify.dealResultAndNotify(creditAssetResultRabbitMqRequest);
                }

            }
        }
    }

    /**
     * 优先拉起 bizflow，无可执行 bizflow 则更新和通知
     *
     * @param userApply                        授信记录
     * @param creditAssetResultRabbitMqRequest 授信结果消息
     */
    private void dealCreditResult(UserApply userApply, CreditAssetResultRabbitMqRequest creditAssetResultRabbitMqRequest) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(userApply.getLawid())
                .andExecStatusIn(BF_STATUS);
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);

        if (CollectionUtils.isNotEmpty(bfFlowInfos)) {
            BfFlowInfo bfFlowInfo = bfFlowInfos.get(0);
            //拉起bizflow同步授信状态
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.CREDIT_RESULT.getCode(), Indicator.Y.name());
            facts.put(BizFact.CREDIT_RESULT_REQUEST.getCode(), creditAssetResultRabbitMqRequest);

            BizFlowReq<Object> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bfFlowInfo.getBizKey());
            executeReq.setBizSerial(userApply.getLawid());
            executeReq.setFacts(facts);
            bizFlowClient.callbackBizFlow(executeReq, null, "MERGE");
        } else {
            UserApplyLog userApplylog = userApplyLogWrapMapper.getUserApplyLogByUidLatest(userApply.getUid(), userApply.getChannel());
            // 更新授信结果和额度auditResultMqProcess
            UserApiAccountOutBo userApiAccountOutBo = creditResultService.auditResultMqProcess(creditAssetResultRabbitMqRequest, userApply);
            apiDegradationService.notify(creditAssetResultRabbitMqRequest.getResult(), userApiAccountOutBo, userApply, userApplylog, userApply.getChannel(), RestFulServices.CREDIT_APPLY_NOTIFY.getServiceId());
        }
    }

}
