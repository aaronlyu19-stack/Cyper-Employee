package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.repay.message.haiercfc.HaiercfcDeductService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Created by huangshimin on 2021-10-11.
 */
@JobInfo
public class HaiercfcRepayFixJob extends FundcoreJobExecutor {

    @Autowired
    private HaiercfcDeductService haiercfcDeductService;

    @Override
    protected void executeInternal(String externalData) {
        RepayResult repayResult = JSONObject.parseObject(externalData, RepayResult.class);
        haiercfcDeductService.deductHandle(repayResult);
    }


    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HAIERCFC.name());
        return externalData;
    }
}
