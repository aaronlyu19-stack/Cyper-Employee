package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.repay.message.zyxfbank.ZyxfbankRepayService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

@Slf4j
@JobInfo(jobName = "zyxfBankRepayFixJob")
public class ZyxfBankRepayFixJob extends FundcoreJobExecutor {
    @Autowired
    private ZyxfbankRepayService zyxfbankRepayService;
    @Autowired
    private Configs configs;

    @Override
    protected void executeInternal(String externalData) {
        if (!StringUtils.isEmpty(externalData)) {
            Map<String, Object> zyxfBankInfo = configs.getBankProperties().get(BankEnum.ZYXFBANK.name());
            if (zyxfBankInfo.containsKey("setRepayInfo") && zyxfBankInfo.get("setRepayInfo").equals("T")) {
                if (zyxfBankInfo.containsKey(externalData)) {
                    if (zyxfBankInfo.containsKey("multiterm") && zyxfBankInfo.get("multiterm").equals("T")) {
                        JSONObject repayResultJson = JSONObject.parseObject(zyxfBankInfo.get(externalData).toString());
                        RepayResult repayResult = JSONObject.parseObject(repayResultJson.toJSONString(), RepayResult.class);
                        log.info("zyxfBankRepayFixJob更新明细订单数据：{}", JSONObject.toJSONString(repayResult));
                        zyxfbankRepayService.repayNotify(repayResult);
                    }
                }
            }
        }
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYXFBANK.name());
        return externalData;
    }
}
