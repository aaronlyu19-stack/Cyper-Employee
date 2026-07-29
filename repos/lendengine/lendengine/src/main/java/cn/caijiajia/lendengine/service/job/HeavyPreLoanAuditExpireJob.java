package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.common.constant.PreLoanConstant;
import cn.caijiajia.lendengine.common.preloan.*;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.PRE_LOAN_AUDIT_EXPIRE_JOB_PARAM_ERROR;


/**
 * 预借款审核过期任务
 *
 * @author: 郭永康
 * @date 2024-04-23 17:48
 */
@Slf4j
@JobInfo(jobName = "preLoanAuditExpireJob")
public class HeavyPreLoanAuditExpireJob extends JobExecutor {

    @Autowired
    private LendengineProducer lendengineProducer;

    @Autowired
    private Configs configs;

    @Autowired
    private PendingLendRequestService pendingLendRequestService;


    /**
     * 执行几天前尚未通过授信的预借款订单置为失败
     *
     * @param s
     * @return
     */
    @Override
    public JobResult execute(String s) {
        try {
            //执行几天前尚未通过授信的预借款订单置为失败
            expirePreLoan();
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("execute preLoanAuditExpireJob fail", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }


    /**
     * 过期预借款处理。
     * 该方法查询所有超过期限的预借款请求，并将这些请求的状态更新为拒绝（授信失败）。同时，向相关的前置系统发送预借款处理失败的消息，
     * 并在状态更新成功的情况下向用户发送预贷款审核失败的消息。
     */
    private void expirePreLoan() {
        // 获取所有过期的预借款信息
        List<PendingLendRequest> preLoanInfoList = getExpirePreLoanInfos();

        // 遍历并处理每个过期的预借款请求
        for (PendingLendRequest pendingLendRequest : preLoanInfoList) {
            String uid = pendingLendRequest.getUid();
            log.info("授信失败，取消预借款,uid=" + uid);

            // 更新预借款状态为授信失败，失败原因为过期
            int res = pendingLendRequestService.updatePreLoan(pendingLendRequest, PreLoanStatus.LEND_FAILED, PreLoanFailReason.FAILED_BY_EXPIRE);

            // 发送预借款处理失败的消息给前置系统
            lendengineProducer.sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                    .loanLifeToken(pendingLendRequest.getLendToken())
                    .reasonCode(PreLoanConstant.PRE_LOAN_LEND_FAIL_EXPIRE_CODE)
                    .reasonDesc(PreLoanConstant.PRE_LOAN_LEND_FAIL_EXPIRE_MESSAGE)
                    .build());
            // 若状态更新成功，则发送短信通知用户预贷款审核失败
            if (res != 0) {
                lendengineProducer.sendHeavyPreLoanMsg(uid, PreLoanMsgTypeEnum.PRE_LOAN_AUDIT_FAILED);
            }
        }
    }


    /**
     * 获取即将过期的预借信息列表。
     * 此方法不接受任何参数，但会根据配置检查预借信息是否即将过期。
     * 首先，它会从配置中读取预借过期天数和创建时间间隔小时数，
     * 如果这些值为负数，则抛出一个服务器异常。
     * 然后，根据这些配置计算出过期开始日期和结束日期，
     * 并查询在该时间范围内的所有预借请求。
     *
     * @return List<PendingLendRequest> 返回一个即将过期的预借请求列表。
     */
    public List<PendingLendRequest> getExpirePreLoanInfos() {
        PreLendExpireConfigBo preLendExpireConfig = configs.getPreLendExpireConfig();

        // 读取并检查预借过期天数和创建时间间隔是否为负数
        Integer preLoanExpireDay = preLendExpireConfig.getPreLoanExpireDay();
        Integer intervalHour = preLendExpireConfig.getPreLoanCreatedAtIntervalHour();
        if (preLoanExpireDay < 0 || intervalHour < 0) {
            throw ExceptionUtils.newServerException(PRE_LOAN_AUDIT_EXPIRE_JOB_PARAM_ERROR);
        }
        // 根据过期天数计算过期结束日期，并据此计算过期开始日期
        Date expireEndDate = DateUtils.addDays(new Date(), -preLoanExpireDay);
        Date expireStartDate = DateUtils.addHours(expireEndDate, -intervalHour);
        // 查询并返回在指定时间范围内的预借请求
        return pendingLendRequestService.queryExpirePreLoanInfo(expireStartDate, expireEndDate, LendTypeCode.PRELOAN);
    }


}
