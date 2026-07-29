package cn.caijiajia.channelcoreapi.api.job.fix;

import cn.caijiajia.channelcoreapi.api.job.BaseJob;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.fix.SmsProcessingFixData;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * <pre>
 * 借款短信验证失败卡单修复任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/8/12
 */
@Slf4j
@JobInfo(jobName = "lendOrderSmsProcessingFixJob")
public class LendOrderSmsProcessingFixJob extends BaseJob<LendRecord> {

    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private BizFlowService bizFlowService;

    @Override
    protected List<LendRecord> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit, String externalData) {
        final SmsProcessingFixData smsProcessingFixData = JSON.parseObject(externalData, SmsProcessingFixData.class);
        ValidateUtil.validate(smsProcessingFixData);
        // 查询待修复的数据
        return lendRecordService.querySmsProcessingRecord(smsProcessingFixData.getChannel(), limit, shardingTotal, shardingItem,
                smsProcessingFixData.getStartDiff(), smsProcessingFixData.getEndDiff(), smsProcessingFixData.getUnit());
    }

    @Override
    protected String distributedLockKey(LendRecord bo) {
        return "CC:api:lendOrderSmsProcessingFix:" + bo.getId();
    }

    @Override
    protected void process(LendRecord bo) {
        // 业务表修为提交失败
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setCode(ResponseEnum.LEND_SMS_CHECK_ERROR);
        lendSubmitBO.setMsg(ResponseEnum.LEND_SMS_CHECK_ERROR.getMsg());
        lendSubmitBO.setLendStatus(LendStatus.SUBMIT_FAIL);
        lendRecordService.updateLendRecord(bo.getChannel(), bo.getLendSerial(), lendSubmitBO);
        // 经营计划设置为失败状态
        bizFlowService.setErrorStatus(bo.getLendSerial());
    }
}
