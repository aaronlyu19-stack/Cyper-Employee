package cn.caijiajia.fundcore.job.util.hxb;

import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
@JobInfo
public class FuqiHxbUpdateOfflineStatusJob  extends FundcoreJobExecutor{
    @Autowired
    private TransLogService transLogService;
    @Override
    protected void executeInternal(String externalData) {
        JSONObject jsonObject = JSONObject.parseObject(externalData);
        String bizSerial = jsonObject.getString("bizSerial");
        Integer status = jsonObject.getInteger("status");
        TransLog updateTrans=new TransLog();
        updateTrans.setTryNo(status==1?"DONE":"EXEC");
        transLogService.updateTransLogByBizSerial(updateTrans,bizSerial);
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FUQIHXB.toString());
        return externalData;
    }
}
