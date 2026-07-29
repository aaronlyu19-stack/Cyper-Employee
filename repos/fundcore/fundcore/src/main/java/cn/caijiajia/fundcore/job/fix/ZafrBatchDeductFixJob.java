package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.repay.message.zafr.ZafrBatchDeductService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@JobInfo(jobName = "zafrBatchDeductFixJob")
public class ZafrBatchDeductFixJob extends FundcoreJobExecutor {
    @Autowired
    private ZafrBatchDeductService zafrBatchDeductService;
    @Autowired
    private Configs configs;

    @Override
    protected void executeInternal(String externalData) {
        if (!StringUtils.isEmpty(externalData)) {
            List<String> loanNos = getLoanNoList(externalData);
            Map<String, Object> zafrBankInfo = configs.getBankProperties().get(BankEnum.ZAFR.name());
            for (String loanNo : loanNos) {
                if (zafrBankInfo.containsKey("setRepayInfo") && zafrBankInfo.get("setRepayInfo").equals("T")) {
                    if (zafrBankInfo.containsKey(externalData)) {
                        JSONObject repayResultJson = JSONObject.parseObject(zafrBankInfo.get(loanNo).toString());
                        RepayResult repayResult = JSONObject.parseObject(repayResultJson.toJSONString(), RepayResult.class);
                        log.info("ZafrBatchDeductFixJob更新明细订单数据：{}", JSONObject.toJSONString(repayResult));
                        zafrBatchDeductService.repayNotify(repayResult);
                    }
                }
            }
        }
    }

    private List<String> getLoanNoList(String externalData) {
        List<String> loanNos = new ArrayList<>();
        if (externalData.contains(",")) {
            String[] params = externalData.split(",");
            for (String param : params) {
                loanNos.add(param);
            }
        } else {
            loanNos.add(externalData);
        }
        return loanNos;
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZAFR.name());
        return externalData;
    }
}
