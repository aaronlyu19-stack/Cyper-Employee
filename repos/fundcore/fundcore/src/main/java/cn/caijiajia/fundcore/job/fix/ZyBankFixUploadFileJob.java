package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.contract.upload.impl.ZyBankFileUploadService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Date;

/**
 * 中原银行新-文件重传
 */
@Slf4j
@JobInfo(jobName = "zyBankFixUploadFileJob")
public class ZyBankFixUploadFileJob extends FundcoreJobExecutor {

    private final static Logger logger = LoggerFactory.getLogger(ZyBankFixUploadFileJob.class);

    @Autowired
    protected ZyBankFileUploadService zyBankFileUploadService;

    private final static String SEPARATOR_1 = ";";
    private final static String SEPARATOR_2 = ",";
    @Override
    protected void executeInternal(String externalData) {
        // externalData
        // zyyh_jkht
        // zyyh_jkht;20200517
        // zyyh_jkht:BT20033432323432432
        Date startDt;
        if (Strings.isEmpty(externalData) && externalData.contains(SEPARATOR_1)) {
            logger.warn("zyBankFixUploadFileJob 参数配置错误！");
            return;
        }
        String[] params = externalData.split(SEPARATOR_1);
        String contractType = params[0];
        if (params.length == 2 && StringUtils.isNotEmpty(params[1])) {
            String orderOrDate = params[1];
            if (orderOrDate.contains(SEPARATOR_2)) {
                String[] orders = orderOrDate.split(SEPARATOR_2);
                Arrays.stream(orders).forEach(this::reFileUpLoadByOrder);
                return;
            } else {
                startDt = DateUtils.stringToDate(orderOrDate, "yyyyMMdd");
            }
        } else {
            startDt = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        zyBankFileUploadService.reFileUpLoadByDate(startDt,contractType);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYBANK.name());
        return externalData;
    }

    private void reFileUpLoadByOrder(String order) {
        zyBankFileUploadService.reFileUpLoadByOrder(order);
    }
}
