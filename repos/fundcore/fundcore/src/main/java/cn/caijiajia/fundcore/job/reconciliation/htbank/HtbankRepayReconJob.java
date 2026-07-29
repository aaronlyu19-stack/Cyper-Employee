package cn.caijiajia.fundcore.job.reconciliation.htbank;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank.HtbankRepayReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**

* @Description:    华通还款对账

* @Author:         zhanghua

* @CreateDate:     2019/11/24 5:36 下午

* @UpdateUser:     zhanghua

* @UpdateDate:     2019/11/24 5:36 下午

* @UpdateRemark:

* @Version:        1.0

*/

@Slf4j
@JobInfo(jobName = "htbankRepayReconJob")
public class HtbankRepayReconJob extends FundcoreJobExecutor {

    @Autowired
    public HtbankRepayReconService htbankRepayReconService;


    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        htbankRepayReconService.begin(date, ReconciliationConstant.TYPE_REPAY);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HTBANK.name());
        return externalData;
    }

    /***
     *  创建对账后结果文件并上传到资方
     * @param externalData
     */
    @Override
    protected void createRecon(String externalData) {

    }
}
