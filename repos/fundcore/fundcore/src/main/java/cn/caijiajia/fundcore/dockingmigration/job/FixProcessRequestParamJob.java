package cn.caijiajia.fundcore.dockingmigration.job;

import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.dockingmigration.bo.FixProcessRequestParam;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 修改业务流请求参数
 * @author zengxiaojie
 */
@Slf4j
@JobInfo
public class FixProcessRequestParamJob extends JobExecutor {

    /**
     * 设置放款结果
     */
    private static final String FILE_TYPE_LEND_RESULT = "lendResult";
    /**
     * 交易类型：放款
     */
    private static final String LEND_BUSINESS_TYPE = "lend";

    @Autowired
    private BfFlowService bfFlowService;

    @Override
    public JobResult execute(String externalData) {
        List<FixProcessRequestParam> fixProcessRequestParams = JSON.parseArray(externalData, FixProcessRequestParam.class);

        for (FixProcessRequestParam param : fixProcessRequestParams) {
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(param.getBank());
                BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(param.getBizSerial(), null);
                switch (param.getBusinessType()) {
                    case LEND_BUSINESS_TYPE:
                        fixLendLendRequestParam(param, bfFlowInfo);
                        break;
                    default:
                        break;
                }
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }
        }


        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }

    /**
     * 修改放款业务流上下文参数
     *
     * @param fixProcessRequestParam
     * @param bfFlowInfo
     */
    private void fixLendLendRequestParam(FixProcessRequestParam fixProcessRequestParam, BfFlowInfo bfFlowInfo) {
        LendTransBo lendTransBo = JSON.parseObject(JSONObject.parseObject(bfFlowInfo.getRequestParam()).getString("value"), LendTransBo.class);
        if (FILE_TYPE_LEND_RESULT.equals(fixProcessRequestParam.getFixFileType())) {
            QuotaHandleResult lendResult = Optional.ofNullable(fixProcessRequestParam.getValue())
                    .map(v -> StringEscapeUtils.unescapeJava(v))
                    .map(v -> JSON.parseObject(v, QuotaHandleResult.class)).orElseGet(QuotaHandleResult::new);
            lendTransBo.getLendProcess().setLendResult(lendResult);

            BfFlowInfo updateBfFlowInfo = new BfFlowInfo();
            updateBfFlowInfo.setId(bfFlowInfo.getId());

            Map requestParam = new HashMap<>(2);
            requestParam.put("class", JSONObject.parseObject(bfFlowInfo.getRequestParam()).getString("class"));
            requestParam.put("value", JSON.toJSONString(lendTransBo));
            updateBfFlowInfo.setRequestParam(JSON.toJSONString(requestParam));
            log.info("update request param is {}", JSON.toJSONString(updateBfFlowInfo));
            bfFlowService.updateBfFlowInfoById(updateBfFlowInfo);
        }
    }
}
