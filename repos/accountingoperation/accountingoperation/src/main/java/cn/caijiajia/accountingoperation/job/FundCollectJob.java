package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.configuration.FundCollectConfig;
import cn.caijiajia.accountingoperation.log.LogMonitorUtils;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.payment.common.req.account.GetCmbcTransInfoReq;
import cn.caijiajia.payment.common.req.account.GetCmbcTransInfoResp;
import cn.caijiajia.payment.feignclient.AccountFeignClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 资金归集监控Job
 * @author : wangzhicheng
 * @create 2023/3/6 11:33 AM
 */
@Slf4j
@JobInfo
public class FundCollectJob extends JobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private AccountFeignClient accountFeignClient;

    private static final String BANK_NO = "bankNo_";

    private static final String D = "D";

    private static final String FUND_COLLECT_LOG_KEY = "cmb_account_empty";
    private static final String FUND_COLLECT_LOG_DESC = "数禾账户在规定时间内无出金记录_";

    @Override
    public JobResult execute(String externalData) {

        log.info("fundCollectJob start");
        try {
            FundCollectConfig fundCollectConfig = configs.getFundCollectConfig();
            if (CollectionUtils.isNotEmpty(fundCollectConfig.getFundCollectBankInfoList())){
                fundCollectConfig.getFundCollectBankInfoList().forEach(bankInfo -> {
                    // 查询资金归集记录
                    GetCmbcTransInfoResp payTransInfo = getPayTransInfo(bankInfo.getAccountNo(), bankInfo.getBankNo());
                    // 日志监控
                    monitorAccount(payTransInfo, bankInfo.getLogAccount());
                });
            }
        }catch (Exception ex){
            log.warn("fundCollect error", ex);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 日志告警
     * @param payTransInfo payTransInfo
     * @param logAccount logAccount
     */
    private void monitorAccount(GetCmbcTransInfoResp payTransInfo, String logAccount){
        String logBizKey = StringUtils.join(FUND_COLLECT_LOG_KEY, logAccount);
        String logDesc = StringUtils.join(FUND_COLLECT_LOG_DESC, logAccount);

        if (Objects.isNull(payTransInfo) || CollectionUtils.isEmpty(payTransInfo.getNtstllstzList())){
            LogMonitorUtils.logMonitor(logBizKey, logDesc);
            return;
        }
        Date now = new Date();
        // 开始时间
        String startTime = DateUtil.convert2Str(DateUtil.getHourDate(now), DateUtil.HMS);
        // 结束时间
        Date endDate = DateUtil.addDateMinute(DateUtil.getHourDate(now), configs.getFundCollectConfig().getCollectRange());
        String endTime = DateUtil.convert2Str(endDate, DateUtil.HMS);

        List<GetCmbcTransInfoResp.AccountTansInfoRespNtqtsinfz> amtCdrList = payTransInfo.getNtstllstzList().stream()
                .filter(it -> D.equals(it.getAmtCdr()) && StringUtils.compare(startTime, it.getEtyTim()) <= 0
                        && StringUtils.compare(endTime, it.getEtyTim()) >= 0).collect(Collectors.toList());
        log.info("monitorAccount startTime:{} endTime:{} amtCdrList:{}", startTime, endTime, JSON.toJSONString(amtCdrList));
        if (CollectionUtils.isEmpty(amtCdrList)){
            LogMonitorUtils.logMonitor(logBizKey, logDesc);
        }
    }

    private GetCmbcTransInfoResp getPayTransInfo(String publicAccountNo, String bankNo){
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        Date startTime = calendar.getTime();

        Calendar calendar2 = Calendar.getInstance();
        calendar2.set(Calendar.MINUTE, configs.getFundCollectConfig().getCollectRange());
        calendar2.set(Calendar.SECOND, 0);
        Date endTime = calendar2.getTime();
        GetCmbcTransInfoReq getCmbcTransInfoReq = GetCmbcTransInfoReq.builder().accnbr(publicAccountNo)
                .bbknbr(bankNo).bgndAt(startTime).enddAt(endTime).build();

        return accountFeignClient.getCmbcPayTransInfo(getCmbcTransInfoReq);
    }
}
