package cn.caijiajia.channelcoreapi.processor.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.repay.RepayApplyResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.service.repay.RepayResultService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.sunline.common.StringUtils;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 还款结果查询
 *
 * @author wuqingwu
 * @create 2025/02/13 19:26
 */
@Service
public class RepayResultQueryProcess extends BaseRepaySubmitProcess {

    @Autowired
    private RepayResultService repayResultService;

    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        String repaySerial = bizData.getRepaySerial();
        final List<RepayRecordBO> repayRecordList = repaySubmitService.queryListRepayRecordByRepaySerial(repaySerial);
        ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(repayRecordList), "还款记录不存在");
        //已经终态不处理
        if(repayRecordList.stream().allMatch(item -> item.getRepayStatus().isFinishedStatus())){
            return createSuccessProcessResult();
        }

        for (RepayRecordBO repayRecordBO : repayRecordList) {
            // 还款结果查询
            RepayQueryResultBO repayQueryResultBO = repayResultService.queryApplyResult(repayRecordBO);
            if (repayQueryResultBO == null || !repayQueryResultBO.getRepayStatus().isFinishedStatus()) {
                return createPausedProcessResult("结果查询未返回终态");
            }
            repayRecordBO.setIncomeAmount(repayQueryResultBO.getRepaySuccessAmount());
            repayRecordBO.setRepayStatus(repayQueryResultBO.getRepayStatus());
            repayRecordBO.setCode(ResponseEnum.SUCCESS);
            repayRecordBO.setMessage(StringUtils.isNotEmpty(repayQueryResultBO.getRepayDesc()) ? repayQueryResultBO.getRepayDesc() : repayQueryResultBO.getRepayStatus().getMessage());
            repayRecordBO.setRepayResult(RepayMapping.INSTANCE.convertRepayApplyResultBO(repayQueryResultBO));
            repaySubmitService.repayUpdate(repayRecordBO);
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "还款结果查询";
    }

    /**
     * 是否重试
     * 目前bizflow无法获取是否最后一次重试,如果使用bziflow自带的重试,最后一次执行完之后会自动中断bizflow,导致业务数据仍然处理中
     * 需要业务系统判断是否重试,bizflow配置一直重试,直到业务系统判断不需要重试再中断
     * 节点自定义重试配置,调度任务每分钟重试一次,重试半小时后指定次数后自动退出
     *
     * @param processContext 业务流上下文
     * @param bizData        业务数据
     * @param exception      异常
     * @return 是否重试
     */
    @Override
    protected boolean retryOnException(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData, Exception exception) {
        return true;
    }

    @Override
    protected void handException(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData, Exception exception) {

    }
}
