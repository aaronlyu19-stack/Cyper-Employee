package cn.caijiajia.fundcore.job.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogReq;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.flow.BizFlowConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.OperationLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 轻资产授信超时处理失败，专用
 * 外部参数设置: 5-3：开始时间-结束时间
 * 例子， 日期：2022.01.10
 * 从2022.01.05-2022.01.07。这三天授信未成功的全部置失败
 *
 * <p>
 * Created by huangshimin on 2022-09-02.
 */
@Slf4j
@JobInfo
public class LightFundCreditTimeOutToFailedJob extends FundcoreJobExecutor {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private BfFlowService bfFlowService;


    @Value("${spring.application.name}")
    private String fundcoreName;

    @Autowired
    private BankInfoConfigs configs;

    @Autowired
    private CreditInfoHandlerFactory creditInfoHandlerFactory;

    @Autowired
    private OperationLogService operationLogService;
    @Autowired
    private DistributedLock distributedLock;

    private static final List<String> CREDIT_FINALLY_STATUS = Lists.newArrayList(StatusEnum.SUCCESS.name(), StatusEnum.FAIL.name(), CreditStatusEnum.DENIED.name());

    @Override
    protected void executeInternal(String timeOutDay) {

        List<String> fundCoreNameList = currentFundCoreNameList();

        String[] split = timeOutDay.split("-");


        for (String fundName : fundCoreNameList) {
            try {
                log.info("当前处理授信超时的资方为:{}", fundName);
                DbKeyThreadlocalStore.setBankThreadLocal(fundName);

                handlerCreditTimeOut(split);

            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }
        }
    }

    private void handlerCreditTimeOut(String[] split) {
        List<CreditInfo> creditInfoList = creditInfoService.queryCreditTimeOutData(new DateTime().minusDays(Integer.valueOf(split[0])).toDate(), new DateTime().minusDays(Integer.valueOf(split[1])).toDate(), CREDIT_FINALLY_STATUS);

        log.info("当前处理授信超时的授信记录为:{},{}", creditInfoList, DbKeyThreadlocalStore.getBankThreadLocal());
        if (CollectionUtils.isNotEmpty(creditInfoList)) {
            creditInfoList.forEach(this::updateCreditStatus2Fail);

        }
    }

    public void updateCreditStatus2Fail(CreditInfo creditInfo) {
        LendForm lendForm = new LendForm();
        lendForm.setUid(creditInfo.getUid());
        lendForm.setBank(creditInfo.getChannel());

        // 需要获取调用资方授信申请时间，查询operate_log中时间，如果没有则默认为当前时间
        OperationLogDto operationLog = operationLogService.getOperationLog(OperationLogReq.builder()
                .uid(creditInfo.getUid())
                .fund(creditInfo.getChannel())
                .bizSerial(creditInfo.getRsv3())
                .bizType(OperationLogBizTypeEnum.CREDIT_APPLY.name())
                .afterValues(Lists.newArrayList(CreditStatusEnum.CREATED.name(), CreditStatusEnum.PROCESSING.name()))
                .greaterThanOperationDate(DateUtils.addDay(new Date(), -15))
                .build());
        log.info("当前处理授信超时的授信申请记录为:{},{}", operationLog, DbKeyThreadlocalStore.getBankThreadLocal());
        String bizSerial = creditInfo.getRsv3();
        String lockKey = String.format(BizFlowConstant.FLOW_LOCK_PREFIX, bizSerial);
        boolean isLocked = distributedLock.tryLock(lockKey);
        if (!isLocked) {
            log.warn("卡单置失败,分布式锁获取失败，执行出错,lockKey={}", lockKey);
            return;
        }
        try {
            Date applyDate = Optional.ofNullable(operationLog).map(OperationLogDto::getOperationDate).orElse(null);

            creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_FAILED).handler(CreditContext.builder()
                    .fund(creditInfo.getChannel()).uid(creditInfo.getUid()).lendTransBo(LendTransBo.builder()
                            .insideReject(true).lendForm(lendForm)
                            .lendProcess(LendProcessParam.builder().creditResult(CreditApplyResult.builder()
                                    .reason("授信超时自动置失败")
                                    .applyDate(applyDate)
                                    .build()).build()).build()).build());
            bfFlowService.updateFlowStatusToSuc(Lists.newArrayList(creditInfo.getRsv3()));
        } finally {
            distributedLock.unlock(lockKey);
        }

    }

    private List<String> currentFundCoreNameList() {
        Map<String, List<String>> supportBankConfig = configs.getSupportBankConfig();
        if (supportBankConfig == null
                || supportBankConfig.get(fundcoreName) == null) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, "应用支持资方信息未配置");
        }
        return supportBankConfig.get(fundcoreName);
    }
}
