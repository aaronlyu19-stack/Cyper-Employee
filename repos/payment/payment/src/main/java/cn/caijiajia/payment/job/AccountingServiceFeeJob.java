package cn.caijiajia.payment.job;

import cn.caijiajia.payment.bo.AccountingServiceFeeJobParams;
import cn.caijiajia.payment.service.repository.paychannelreconciliation.IPayChannelReconciliationRepository;
import cn.caijiajia.payment.service.repository.paychannelreconciliation.bo.DataLoadBo;
import cn.caijiajia.payment.service.repository.paychannelreconciliation.bo.PayChannelReconciliation;
import cn.caijiajia.payment.service.repository.servicefeesynclog.IServiceFeeSyncLogRepository;
import cn.caijiajia.payment.service.repository.servicefeesynclog.ServiceFeeSyncLog;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.util.MoneyUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2019-08-08 16:39
 */
@JobInfo(jobName = "accountingServiceFeeJob")
public class AccountingServiceFeeJob extends JobExecutor {

    @Autowired
    private IServiceFeeSyncLogRepository serviceFeeSyncLogRepository;

    @Autowired
    private IPayChannelReconciliationRepository payChannelReconciliationRepository;

    @Autowired
    private ITransLogRepository transLogRepository;

    @Override
    public JobResult execute(String externalData) {
        AccountingServiceFeeJobParams accountingServiceFeeJobParams =new AccountingServiceFeeJobParams();
        if(StringUtils.isNotBlank(externalData)){
            accountingServiceFeeJobParams= JSONObject.parseObject(externalData,AccountingServiceFeeJobParams.class);
        }
        ServiceFeeSyncLog serviceFeeSyncLog = serviceFeeSyncLogRepository.getTodayLastLog();
        DataLoadBo dataLoadBo = getPayChannelReconciliation(
                serviceFeeSyncLog,
                accountingServiceFeeJobParams.getLimit(),
                accountingServiceFeeJobParams.getDealTime());
        while (Objects.nonNull(dataLoadBo) && CollectionUtils.isNotEmpty(dataLoadBo.getPayChannelReconciliationList())) {
            serviceFeeSyncLog = handleDataLoadBo(dataLoadBo);
            dataLoadBo = getPayChannelReconciliation(
                    serviceFeeSyncLog,
                    accountingServiceFeeJobParams.getLimit(),
                    accountingServiceFeeJobParams.getDealTime());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }

    /**
     * 更新 transLog 并新增 servicefeesynclog
     */
    private ServiceFeeSyncLog handleDataLoadBo(DataLoadBo dataLoadBo) {
        ServiceFeeSyncLog serviceFeeSyncLog = ServiceFeeSyncLog.builder()
                .dataInsertTime(dataLoadBo.getDateInsertTime())
                .dealTime(dataLoadBo.getDealTime())
                .lastId(dataLoadBo.getLastId())
                .build();
        transLogRepository.batchUpdateFeeByMerchSerial(ConvertUtils.convert(dataLoadBo.getPayChannelReconciliationList(), payChannelReconciliation ->{
                if("KUAIQIANPAY".equals(payChannelReconciliation.getPayCha())){
                    return TransLogInfo.builder()
                            .merchSerial(payChannelReconciliation.getMerSer())
                            .fee(MoneyUtil.fenLong2YuanBigDecimal(payChannelReconciliation.getFee()))
                            .build();
                }else{
                    return null;
                }
            }
        ));
        serviceFeeSyncLogRepository.insertServiceFeeSyncLog(serviceFeeSyncLog);
        return serviceFeeSyncLog;
    }

    /**
     * 获取对账数据
     */
    private DataLoadBo getPayChannelReconciliation(ServiceFeeSyncLog serviceFeeSyncLog, Integer limit,Date dealTime) {
        long etlId = 0;
        if (Objects.nonNull(serviceFeeSyncLog)) {
            PayChannelReconciliation payChannelReconciliation = payChannelReconciliationRepository.getByEtlId(serviceFeeSyncLog.getLastId());
            if (Objects.nonNull(payChannelReconciliation) && DateUtils.isSameInstant(payChannelReconciliation.getEtlCrtTim(), serviceFeeSyncLog.getDataInsertTime())) {
                etlId = serviceFeeSyncLog.getLastId();
                dealTime = serviceFeeSyncLog.getDealTime();
            }
        }
        return payChannelReconciliationRepository.getPayChannelReconciliation(etlId, limit, dealTime);
    }

}
