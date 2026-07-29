package cn.caijiajia.fundcore.job.esign.snbank;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.config.job.SnbankJobActive;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 苏宁银行，T+1日批量上传T日放款成功订单（个人贷款委托担保合同）
 */
@Slf4j
@SnbankJobActive
@JobInfo(jobName = "snbankEsignPushJob")
public class SnbankEsignPushJob extends FundcoreJobExecutor {

    @Autowired
    private SnbankEsignPushService snbankEsignPushService;

    @Override
    protected void executeInternal(String externalData) {

        try {
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();

            if (Strings.isNotEmpty(externalData)) {
                JSONObject jsonObject = JSONObject.parseObject(externalData);
                if (jsonObject.containsKey("ossPath")) {
                    snbankEsignPushService.pushGuaranteeContractByOssPath(bank, jsonObject);
                    return;
                }
                if (jsonObject.containsKey("dayList")) {
                    processBatchUpload(bank, jsonObject.getString("dayList"));
                    return;
                }
                if (jsonObject.containsKey("day")) {
                    //协议上传
                    snbankEsignPushService.generateFile(bank, DateUtils.stringToDate(jsonObject.getString("day"), DateStyle.YYYYMMDD));
                }
                return;
            }
            //协议上传
            snbankEsignPushService.generateFile(bank, DateTime.now().plusDays(-1).toDate());
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("苏宁银行上传协议文件异常", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, ErrorResponse.CONTRACT_UPLOAD_ERR_MSG);
        }
    }

    /**
     * 批量上传日期范围内的协议文件
     *
     * @param bank 银行标识
     * @param days 日期范围，格式：yyyyMMdd:yyyyMMdd
     */
    private void processBatchUpload(String bank, String days) {
        String[] dateStrAry = days.split(":");
        Date beginDate = DateUtils.stringToDate(dateStrAry[0], DateStyle.YYYYMMDD);
        Date endDate = DateUtils.stringToDate(dateStrAry[1], DateStyle.YYYYMMDD);
        while (beginDate.compareTo(endDate) <= 0) {
            //协议上传
            snbankEsignPushService.generateFile(bank, beginDate);
            beginDate = new DateTime(beginDate).plusDays(1).toDate();
        }
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SNBANK.name());
        return externalData;
    }
}
