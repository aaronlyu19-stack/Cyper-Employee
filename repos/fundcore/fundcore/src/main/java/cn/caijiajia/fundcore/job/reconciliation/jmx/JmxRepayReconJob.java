package cn.caijiajia.fundcore.job.reconciliation.jmx;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.jmx.JmxRepayAndTransferService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.jmx.JmxRepayReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Description: 金美信还款对账
 * @Author: zhanghua
 * @CreateDate: 2019-09-03 14:47
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-09-03 14:47
 * @UpdateRemark:
 * @Version: 1.0
 */

@Slf4j
@JobInfo(jobName = "jmxRepayReconJob")
public class JmxRepayReconJob extends FundcoreJobExecutor {

    @Autowired
    public JmxRepayReconService jmxRepayReconService;
    @Autowired
    private JmxRepayAndTransferService jmxRepayAndTransferService;


    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        jmxRepayReconService.begin(date, ReconciliationConstant.TYPE_REPAY);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.JMX.name());
        return externalData;
    }

    /***
     *  创建对账后结果文件并上传到资方
     * @param externalData
     */
    @Override
    protected void createRecon(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        //1.获取文件
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(date);
        jmxRepayAndTransferService.genAndTransfer(dateStr, DbKeyThreadlocalStore.getBankThreadLocal(), FileGenTypeEnum.REPAYRECON);
    }
}
