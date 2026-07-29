package cn.caijiajia.fundcore.job.file.ajtrust;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.stereotype.Service;

/**
 * 爱建代偿还款文件生成&上传资方的Job
 *
 * @author yuboyang
 * @date 2022/12/27
 */
@Service
@JobInfo(jobName = "ajtrustRealRepayFileTransferJob")
public class AjtrustRealRepayFileTransferJob extends AbstractAjFileTransferJob {
    /**
     * *
     *
     * @return fileType 文件类型
     */
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }

}
