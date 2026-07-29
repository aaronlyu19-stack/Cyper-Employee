package cn.caijiajia.fundcore.job.limitAdjust;

import cn.caijiajia.bankgateway.common.req.AdjustCreditLimitReq;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.infrustracture.mq.consumer.credit.CreditLimitChangesService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 额度批量调整任务
 * 支持两种执行模式：
 * 1. 指定用户UID列表调额
 * 2. 按用户创建时间范围调额（利用创建时间索引优化查询）
 *
 * @author liuhai
 * @date 2025年5月29日
 */
@Slf4j
@JobInfo(jobName = "fundStardandBatchLimitAdjustJob")
public class FundStardandBatchLimitAdjustJob extends JobExecutor {

    private final CreditLimitChangesService creditLimitChangesService;
    private final CreditInfoService creditInfoService;

    /**
     * 资金启动和批量限额调整作业
     *
     * @param creditLimitChangesService 信用额度变更服务
     * @param creditInfoService 信用信息服务
     */
    @Autowired
    public FundStardandBatchLimitAdjustJob(CreditLimitChangesService creditLimitChangesService,
                                           CreditInfoService creditInfoService) {
        this.creditLimitChangesService = creditLimitChangesService;
        this.creditInfoService = creditInfoService;
    }

    @Override
    public JobResult execute(String json) {
        try {
            LimitAdjustDto limitAdjustDto = parseInput(json);
            if (limitAdjustDto == null) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "Invalid input parameters");
            }
            DbKeyThreadlocalStore.setBankThreadLocal(limitAdjustDto.getBank());

            processLimitAdjustment(limitAdjustDto);

            return JobResult.success();
        } catch (Exception e) {
            log.error("Batch limit adjustment job failed", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "Batch limit adjustment job failed: " + e.getMessage());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    //入参json转换
    private LimitAdjustDto parseInput(String json) {
        try {
            return JSON.parseObject(json, LimitAdjustDto.class);
        } catch (Exception e) {
            log.error("Failed to parse input JSON", e);
            return null;
        }
    }

    private void processLimitAdjustment(LimitAdjustDto dto) {
        if (!CollectionUtils.isEmpty(dto.getUidList())) {
            processByUidList(dto);
        } else if (isValidDateRange(dto.getStartDate(), dto.getEndDate())) {
            processByDateRange(dto);
        } else {
            throw new IllegalArgumentException("Invalid adjustment criteria - must provide either UID list or valid date range");
        }
    }

    //通过指定uid集合处理调额
    private void processByUidList(LimitAdjustDto dto) {
        dto.getUidList().stream()
                .filter(Objects::nonNull)
                .forEach(uid -> adjustCreditLimit(dto.getBank(), uid));
    }


    //通过参数日期范围处理调额
    private void processByDateRange(LimitAdjustDto dto) {
        Date startDate = DateUtils.stringToDate(dto.getStartDate());
        Date endDate = DateUtils.stringToDate(dto.getEndDate());

        List<CreditInfo> creditInfoList ;
        //如果是需要分段查询的模式走分段查询
        if (dto.getSegmentDays() != null) {
            creditInfoList = creditInfoService.queryCreditInfoByCreatedDateSegmentDays(
                    startDate, endDate, CreditStatusEnum.SUCCESS, dto.getSegmentDays());
        } else {
            creditInfoList = creditInfoService.queryCreditInfoByCreatedDate(
                    startDate, endDate, CreditStatusEnum.SUCCESS);
        }
        creditInfoList.stream()
                .filter(Objects::nonNull)
                .forEach(creditInfo -> adjustCreditLimit(dto.getBank(), creditInfo.getUid()));
    }


    //处理调额流程
    private void adjustCreditLimit(String bank, String uid) {
        AdjustCreditLimitReq request = new AdjustCreditLimitReq();
        request.setBank(bank);
        request.setUid(uid);
        creditLimitChangesService.handAdjustCreditLimit(request);
    }

    //判断时间区间是否有效
    private boolean isValidDateRange(String startDate, String endDate) {
        return StringUtils.isNoneBlank(startDate, endDate);
    }
}