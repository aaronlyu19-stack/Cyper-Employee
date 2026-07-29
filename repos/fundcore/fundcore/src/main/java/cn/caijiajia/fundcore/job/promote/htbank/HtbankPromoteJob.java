package cn.caijiajia.fundcore.job.promote.htbank;


import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.htbank.HtbankbankPromoteAndTransferService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @ Author: zhanghua
 * @ Description: to华通银行用户授信额度
 * @ Date: 2020/12/29
 * @ Version: 1.0
 */
@Slf4j
@JobInfo(jobName = "htbankPromoteJob")
public class HtbankPromoteJob extends FundcoreJobExecutor {
    @Autowired
    private HtbankbankPromoteAndTransferService htbankbankJPromoteAndTransferService;

    @Override
    protected void executeInternal(String externalData) {
        // nothing to do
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

    @Override
    protected void createRecon(String externalData) {


        try {
            if (Strings.isNotEmpty(externalData)) {
                htbankbankJPromoteAndTransferService.genAndTransfer(externalData, BankEnum.HTBANK.name(), FileGenTypeEnum.PROMOTELIMIT);
            }
        } catch (Exception e) {
            log.warn("执行job异常", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "提额处理失败");
        }
    }
}
