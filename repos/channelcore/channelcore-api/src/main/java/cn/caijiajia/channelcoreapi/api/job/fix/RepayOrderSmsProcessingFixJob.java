package cn.caijiajia.channelcoreapi.api.job.fix;

import cn.caijiajia.channelcoreapi.api.job.BaseJob;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.fix.SmsProcessingFixData;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.repay.RepayRecordService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * <pre>
 * 还款短信验证失败卡单修复任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/8/12
 */
@Slf4j
@JobInfo(jobName = "repayOrderSmsProcessingFixJob")
public class RepayOrderSmsProcessingFixJob extends BaseJob<RepayRecord> {

    @Autowired
    private RepayRecordService repayRecordService;
    @Autowired
    private BizFlowService bizFlowService;

    @Override
    protected List<RepayRecord> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit, String externalData) {
        final SmsProcessingFixData smsProcessingFixData = JSON.parseObject(externalData, SmsProcessingFixData.class);
        ValidateUtil.validate(smsProcessingFixData);
        // 查询待修复的数据
        return repayRecordService.querySmsProcessingRecord(smsProcessingFixData.getChannel(), limit, shardingTotal, shardingItem,
                smsProcessingFixData.getStartDiff(), smsProcessingFixData.getEndDiff(), smsProcessingFixData.getUnit());
    }

    @Override
    protected String distributedLockKey(RepayRecord bo) {
        return "CC:api:repayOrderSmsProcessingFix:" + bo.getId();
    }

    @Override
    protected void process(RepayRecord bo) {
        // 业务表修为提交失败
        repayRecordService.repayStatusUpdate(bo.getChannel(), bo.getRepaySerial(), RepayStatusEnum.SUBMIT_FAILED, ResponseEnum.REPAY_SMS_CHECK_ERROR);
        // 经营计划设置为失败状态
        bizFlowService.setErrorStatus(bo.getRepaySerial());
    }
}
