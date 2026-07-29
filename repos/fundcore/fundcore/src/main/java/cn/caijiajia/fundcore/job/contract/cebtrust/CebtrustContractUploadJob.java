package cn.caijiajia.fundcore.job.contract.cebtrust;

import cn.caijiajia.fundcore.job.contract.ContractUploadJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 光大信托合同上传
 *
 * @Author wangjingyuan
 * @Date 2019-07-10 14:31
 * @Version 1.0
 **/
@Deprecated
@Slf4j
@JobInfo(jobName = "cebtrustContractUploadJob")
public class CebtrustContractUploadJob extends ContractUploadJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CEBTRUST.name());
        return externalData;
    }

}
