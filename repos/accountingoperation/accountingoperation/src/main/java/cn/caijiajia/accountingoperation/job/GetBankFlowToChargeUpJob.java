package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.HashMap;

/**
 * 银企直连挂帐job
 */
@Slf4j
@JobInfo
public class GetBankFlowToChargeUpJob extends JobExecutor {

    @Autowired
    private ChargeUpService chargeUpService;

    /**
     * 获取银行流水自动挂帐
     * @param externalData 入参数格式：{"channel":"SHUHE_CMB_ACCOUNT","date":"20211123 170000-20211123 270000"}
     *                     channel：渠道必传，date：自定义日期非必传
     *                     如果入参不传，则默认走0402的对公账户拉取流水
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        log.info("获取银行流水自动挂帐开始！{} 参数：{}", DateUtil.convert2Str(new Date(), DateUtil.PATTERN_ALL), externalData);
        HashMap<String, String> hashMap = splitParam(externalData);
        log.info("GetBankFlowToChargeUpJob 拆分后 = {}", JSON.toJSONString(hashMap));
        chargeUpService.getBankFlowToChargeUp(hashMap.get("channel"), hashMap.get("date"), ChargeSubTypeEnum.BANK_DIRECT);
        log.info("获取银行流水自动挂帐结束！{}", DateUtil.convert2Str(new Date(), DateUtil.PATTERN_ALL));
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    /**
     * 分割参数
     * @param externalData 格式要求：{"channel":"SHUHE_CMB_ACCOUNT","date":"20211123 170000-20211123 270000"}
     *                     channel：渠道必传，date：自定义日期非必传
     */
    private HashMap<String, String> splitParam(String externalData){
        HashMap<String, String> hashMap = new HashMap<>();
        if(StringUtils.isBlank(externalData)){
            return hashMap;
        }
        JSONObject jsonObject = JSONObject.parseObject(externalData);
        // 渠道
        String channel = jsonObject.getString("channel");
        // 日期
        String date = jsonObject.getString("date");
        hashMap.put("channel", channel);
        hashMap.put("date", date);
        return hashMap;
    }


}
