package cn.caijiajia.fundcore.job.esign;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ESignRechargeService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 回灌之前缺失的协议
 *
 * @Author 胡彪
 * @Date 2019-12-10 20:59
 * @Version 1.0
 **/
@Slf4j
@JobInfo(jobName = "downMissSignJob")
public class DownMissSignJob extends FundcoreJobExecutor {

    @Autowired
    private ESignRechargeService eSignRechargeService;

    /**
     * @param externalData
     */
    @Override

    protected void executeInternal(String externalData) {
        try {

            Date startDt;
            String[] split = externalData.split(",");
            if (split.length > 1) {
                startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
            } else {
                startDt = DateTime.now().plusDays(-1).toDate();
            }
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            eSignRechargeService.queryMissEsignStageOrderFromContractSignLog(startDt).forEach(stageOrderNo -> eSignRechargeService.recharge(stageOrderNo, bank, startDt));
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Esign回灌文件失败", e);
            throw new CjjServerException(ErrorResponse.ESIGN_SECOND_ERR_CODE, ErrorResponse.ESIGN_SECOND_ERR_MSG);
        }
    }

}
