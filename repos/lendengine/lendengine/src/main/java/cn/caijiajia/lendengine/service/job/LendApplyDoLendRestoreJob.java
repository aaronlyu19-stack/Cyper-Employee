package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendSubmitModule;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 调用放款重试job
 * 使用场景：放款流程调用放款失败，资金未落入放款订单，需要重新调用资金的放款接口
 *
 * @author: 黄昊
 * @date: 2025/5/6 3:00 PM
 */
@Slf4j
@JobInfo(jobName = "lendApplyDoLendRestoreJob")
public class LendApplyDoLendRestoreJob extends JobExecutor {
    private static final String EXEC_STATUS_PAUSED = "PAUSED";
    @Resource
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private BfLendApplyBaseDoLendSubmitModule bfLendApplyBaseDoLendSubmitModule;

    @Override
    public JobResult execute(String param) {
        try {
            // 根据流水号获取放款bizflow流程参数上下文
            BfFlowInfoExample example = new BfFlowInfoExample();
            example.createCriteria().andBizSerialEqualTo(param);
            List<BfFlowInfo> bfFlowInfoList = bfFlowInfoMapper.selectByExample(example);
            if (CollectionUtils.isEmpty(bfFlowInfoList)) {
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            // bizflow状态非暂停状态，不重试
            BfFlowInfo bfFlowInfo = bfFlowInfoList.get(0);
            if (!EXEC_STATUS_PAUSED.equals(bfFlowInfo.getExecStatus())) {
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            // 获取bizflow执行上下文参数
            String reqParams = bfFlowInfo.getRequestParam();
            if (StringUtils.isBlank(reqParams)) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
            JSONObject paramsMap = JSON.parseObject(reqParams);
            String value = paramsMap.getString("value");
            LendApplyCommitContext context = JSON.parseObject(value, LendApplyCommitContext.class);

            // 获取执行放款参数信息
            LendApplyCommitInput input = context.getInput();
            LendApplyBo lendApplyBo = context.getLendApplyBo();

            // 移除异常数据字段，和下游确认过，部分字段会导致异常，且资金不需要
            Map<String, Object> extField = lendApplyBo.getExtField();
            extField.remove("goodsName");
            extField.remove("tradeDesc");
            lendApplyBo.setExtField(extField);

            // 执行放款
            bfLendApplyBaseDoLendSubmitModule.lend(input, lendApplyBo, null);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("execute lendApplyDoLendRestoreJob fail", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }
}
