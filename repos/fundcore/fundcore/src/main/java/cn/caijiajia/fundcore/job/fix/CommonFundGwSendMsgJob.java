package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 通用报文请求Job
 * 通过Job参数动态指定bank、TransCodeEnum和请求报文，调用资方网关发送消息
 * <p>
 * 参数格式: {"bank":"ZBBANK","transCode":"CREDIT_ACCESS","req":"{...}"}
 * - bank: 银行编码
 * - transCode: TransCodeEnum枚举名称
 * - req: 发送给资方网关的请求JSON字符串
 */
@Slf4j
@JobInfo(jobName = "commonFundGwSendMsgJob")
public class CommonFundGwSendMsgJob extends JobExecutor {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public JobResult execute(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            log.warn("通用报文请求Job参数为空");
            return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        try {
            JSONObject params = JSONObject.parseObject(externalData);
            String bank = params.getString("bank");
            String transCodeName = params.getString("transCode");
            String req = params.getString("req");

            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            TransCodeEnum transCode = TransCodeEnum.valueOf(transCodeName);
            CommonResult result = fundGatewayAdaptor.sendMsg(bank, transCode, req, CommonResult.class);
            log.info("通用报文请求Job结束, bank={}, transCode={}, result={}", bank, transCode, JSONObject.toJSONString(result));
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("通用报文请求Job异常, externalData={}", externalData, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, e.getMessage());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
