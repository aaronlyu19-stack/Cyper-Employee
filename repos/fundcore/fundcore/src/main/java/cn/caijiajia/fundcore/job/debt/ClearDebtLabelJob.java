package cn.caijiajia.fundcore.job.debt;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.debt.DebtOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * 抹除预债转标记
 */
@Slf4j
@JobInfo(jobName = "clearDebtLabelJob")
public class ClearDebtLabelJob extends JobExecutor {

    @Autowired
    private DebtOrderService debtOrderService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public JobResult execute(String externalData) {
        try {
            if (Strings.isNullOrEmpty(externalData)) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "参数不能为空");
            }

            // 外部传参，传入资方和资金包
            Map<String, Object> paramsMap = JSON.parseObject(externalData, Map.class);
            String bank = paramsMap.get("bank").toString();
            String date = Optional.ofNullable(paramsMap)
                    .filter(params -> params.containsKey("execDate"))
                    .map(params -> params.get("execDate").toString())
                    .orElse(null);

            List<String> clearLabelOrders = Optional.ofNullable(paramsMap)
                    .filter(params -> params.containsKey("clearLabelOrders"))
                    .map(params -> (List<String>) params.get("clearLabelOrders"))
                    .orElse(null);


            String clearLabel = DebtTransferLabelEnum.TRANSFER_PRE.name();

            DbKeyThreadlocalStore.setBankThreadLocal(bank);

            List<StageOrder> stageOrders = Optional.ofNullable(clearLabelOrders).map(orderNos -> stageOrderService.queryOrders(orderNos)).orElse(null);

            debtOrderService.clearMarked(date != null ? DateUtils.stringToDate(date, DateStyle.YYYY_MM_DD) : null, bank, clearLabel, stageOrders);

            return JobResult.success();
        } catch (Exception e) {
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "clear debt label error: " + e.getMessage());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }


}
