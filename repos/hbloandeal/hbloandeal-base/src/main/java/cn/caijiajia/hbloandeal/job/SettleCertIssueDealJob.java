package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.enums.SettleCertTypeEnums;
import cn.caijiajia.hbloandeal.common.enums.SettleIssueStatusEnums;
import cn.caijiajia.hbloandeal.domain.SettleCertInfo;
import cn.caijiajia.hbloandeal.domain.SettleCertIssueLog;
import cn.caijiajia.hbloandeal.mapper.SettleCertInfoMapper;
import cn.caijiajia.hbloandeal.mapper.SettleCertIssueLogMapper;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.SettleCertInfoService;
import cn.caijiajia.hbloandeal.service.SettleCertIssueLogService;
import cn.caijiajia.hbloandeal.service.repay.SettleCertificateService;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.hbloandeal.service.repay.SettleCertificateService.SETTLE_CERTIFICATE_SEND_SUCCESS;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.job
 * @BelongsProject: hbloandeal
 * @Description：结清证明开具处理job
 * @date 6/28/23 6:24 PM
 * @Version 1.0
 */
@JobInfo(jobName = "settleCertIssueDealJob")
@Slf4j
public class SettleCertIssueDealJob extends JobExecutor {

    @Autowired
    private SettleCertInfoService settleCertInfoService;

    @Autowired
    private SettleCertIssueLogService settleCertIssueLogService;

    @Autowired
    private SettleCertificateService settleCertificateService;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private SettleCertInfoMapper settleCertInfoMapper;

    @Autowired
    private SettleCertIssueLogMapper settleCertIssueLogMapper;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Override
    public JobResult execute(String s) {
        try {
            // 查询需要处理的凭证申请
            List<SettleCertIssueLog> settleCertIssueLogList = settleCertIssueLogService.queryIssueLogByStatus(SettleIssueStatusEnums.PROCESSING.name());
            if (CollectionUtils.isEmpty(settleCertIssueLogList)) {
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            // 数据处理
            settleCertIssueLogList.forEach(settleCertIssueLog -> issueSettleCert(settleCertIssueLog));
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("execute SettleCertIssueDealJob fail", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }

    /**
     * 结清正常开具
     *
     * @param settleCertIssueLog
     */
    private void issueSettleCert(SettleCertIssueLog settleCertIssueLog) {
        ParameterThreadLocal.setUid(settleCertIssueLog.getUid());
        //只需处理平台开具版， 机构开具版本走客服系统，不做处理。后续若有其他开具方式，可在这里扩展
        if (SettleCertTypeEnums.PLATFORM.name().equals(settleCertIssueLog.getSettleCertType())) {

            // 查询待开具的订单
            List<SettleCertInfo> certInfoList = settleCertInfoService.queryIssueInfos(settleCertIssueLog.getBizSerial(), Arrays.asList(SettleIssueStatusEnums.FAILED.name(), SettleIssueStatusEnums.INIT.name()));
            if (CollectionUtils.isEmpty(certInfoList)) {
                return;
            }
            // 客户中心sdk迁移
            List<UserApplyInfoResp> userApplyInfoList = customerSdk.getUserApplyInfo(UserApplyInfoReq.builder().uid(settleCertIssueLog.getUid()).build());
            if (CollectionUtils.isEmpty(userApplyInfoList)) {
                return;
            }

            // 开具凭证
            handleSettleCertIssue(settleCertIssueLog, certInfoList, userApplyInfoList);

            // 更新表数据(先查询当前批次是否全开具成功)
            List<SettleCertInfo> settleCertInfoList = settleCertInfoService.queryIssueInfos(settleCertIssueLog.getBizSerial(), Arrays.asList(SettleIssueStatusEnums.FAILED.name(), SettleIssueStatusEnums.INIT.name()));
            if (CollectionUtils.isEmpty(settleCertInfoList)) {
                settleCertIssueLog.setIssueStatus(SettleIssueStatusEnums.SUCCESS.name());
                settleCertIssueLog.setUpdatedAt(new Date());
            }
            settleCertIssueLogMapper.updateByPrimaryKeySelective(settleCertIssueLog);

            // 发送开具成功消息
            settleCertificateService.sendSettleCertificateStepMsg(SETTLE_CERTIFICATE_SEND_SUCCESS);
        }
    }

    /**
     * 开具凭证
     *
     * @param settleCertIssueLog
     * @param certInfoList
     * @param userApplyInfoList
     */
    private void handleSettleCertIssue(SettleCertIssueLog settleCertIssueLog, List<SettleCertInfo> certInfoList, List<UserApplyInfoResp> userApplyInfoList) {
        UserApplyInfoResp userApplyInfo = userApplyInfoList.get(0);
        certInfoList.stream().forEach(settleCertInfo -> {
            try {
                // 获取订单详情信息
                StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(ParameterThreadLocal.getUid(), null, Lists.newArrayList(settleCertInfo.getOrderNo()), null, false, false);
                if (Objects.nonNull(ordersInfo) && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
                    settleCertificateService.buildSettleCertificate(userApplyInfo, ordersInfo.getOrdersInfoList().get(0), settleCertIssueLog.getEmail());
                }
                settleCertInfo.setIssueStatus(SettleIssueStatusEnums.SUCCESS.name());
            } catch (Exception e) {
                log.warn("结清证明开具失败：{}", JSON.toJSONString(settleCertIssueLog), e);
                // 状态更新为失败，后续重新拉取
                settleCertInfo.setIssueStatus(SettleIssueStatusEnums.FAILED.name());
            }
            settleCertInfo.setUpdatedAt(new Date());
            settleCertInfoMapper.updateByPrimaryKeySelective(settleCertInfo);
        });
    }
}
