package cn.caijiajia.fundcore.job.buyback.sdictktrust;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.config.job.SdictktrustJobActive;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonBuyBackService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.fundcore.util.ThreadLocalUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 国投回购打标job
 *
 * @author admin
 */
@Slf4j
@SdictktrustJobActive
@JobInfo(jobName = "sdictktrustBuybackMarkingJob")
public class SdictktrustBuybackMarkingJob extends BatchHandleTaskExecutor {

    @Autowired
    private Configs configs;
    @Autowired
    private List<CommonBuyBackService> commonBuyBackServiceList;

    @Override
    public void handleTaskByDate(Date date) {
        Map<String, Map<String, String>> trustAssetIdEndTime = configs.getTrustAssetIdEndTime();
        if (MapUtils.isEmpty(trustAssetIdEndTime)) {
            log.info("无信托资金包结束时间配置，job不执行");
            return;
        }
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        Map<String, String> sdictktrustMap = trustAssetIdEndTime.get(bank);
        if (MapUtils.isEmpty(sdictktrustMap)) {
            log.info("国投无信托资金包结束时间配置，job不执行");
            return;
        }
        CommonBuyBackService concreteBuyBackService = ServiceSupportUtils
                .getAnalysisService(commonBuyBackServiceList, BankEnum.valueOf(bank));
        Date now = DateTime.now().withTimeAtStartOfDay().toDate();
        // key:assetId; value:项目结束时间(yyyyMMdd)
        for (Map.Entry<String, String> entry : sdictktrustMap.entrySet()) {
            try {
                String assetId = entry.getKey();
                String endTimeString = entry.getValue();
                if (StringUtils.isBlank(assetId) || StringUtils.isBlank(endTimeString)) {
                    continue;
                }
                Date endTime = DateUtils.stringToDate(endTimeString, DateStyle.YYYYMMDD);
                if (now.after(endTime)) {
                    ThreadLocalUtils.setProperties(assetId);
                    concreteBuyBackService.handleTaskByDate(date);
                }
            } catch (Exception e) {
                log.warn("国投回购打标执行失败", e);
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "国投回购打标执行失败");
            } finally {
                ThreadLocalUtils.cleanProperties();
            }
        }
    }
}
