package cn.caijiajia.channelcoreapi.processor.repay.multiple;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO.RepayOrderStagePlanBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.service.repay.RepaySubmitService;
import cn.hutool.core.util.StrUtil;

/**
 * 还款流程基础处理器
 *
 * @author wuqingwu
 * @create 2025/02/13 11:42
 */
@Component
public abstract class BaseRepayMultipleSubmitProcess extends BaseProcess<RepayMultipleSubmitContext> {

    @Autowired
    protected RepaySubmitService repaySubmitService;
    @Autowired
    protected ChannelConfigService channelConfigService;
    @Autowired
    protected RepayPlanQueryService repayPlanQueryService;

    /**
     * 异常处理
     * 通用异常处理，更新数据库为失败，记录code及msg
     * 特殊节点自行处理。
     *
     * @param processContext 流程对象
     * @param bizData        业务数据
     * @param exception      异常
     */
    @Override
    protected void handException(ProcessContext<RepayMultipleSubmitContext> processContext, RepayMultipleSubmitContext bizData, Exception exception) {
        // 业务流结束
        processContext.getFacts().put(BizFactConstant.END_FLAG.getCode(), Indicator.Y.name());
        RepayMultipleSubmitBO repayMultipleSubmitBO = bizData.getRepayMultipleSubmitBO();
        repayMultipleSubmitBO.setCode(ResponseEnum.REPAY_SUBMIT_ERROR);
        repayMultipleSubmitBO.setMsg(StringUtils.isNotBlank(exception.getMessage()) ? exception.getMessage() : RepayStatusEnum.SUBMIT_FAILED.getMessage());
        repayMultipleSubmitBO.setRepayStatus(RepayStatusEnum.SUBMIT_FAILED);

        if (exception instanceof ApiBizException) {
            ApiBizException apiBizException = (ApiBizException) exception;
            repayMultipleSubmitBO.setCode(ResponseEnum.getErrorResponseEnum(apiBizException.getErrorCode()));
            repayMultipleSubmitBO.setMsg(StringUtils.isNotBlank(apiBizException.getErrorMsg()) ? repayMultipleSubmitBO.getCode().getMsg() + "-" + apiBizException.getErrorMsg() : repayMultipleSubmitBO.getCode().getMsg());
        }
        repaySubmitService.repayUpRepayStatus(repayMultipleSubmitBO);
    }

    /**
     * 上下文加载检查
     * 异步任务提交或节点重启场景下重新执行processor前置检查
     *
     * @param repaySubmitContext 上下文对象
     */
    protected void loadCheck(RepayMultipleSubmitContext repayMultipleSubmitContext) {
        if (repayMultipleSubmitContext.getRepayMultipleSubmitBO() == null) {
            List<RepayRecordBO> repayRecordBO = repaySubmitService
                    .queryRepayMultipleSubmitRecordByChannelRepaySerial(repayMultipleSubmitContext.getChannel(), 
                            repayMultipleSubmitContext.getChannelRepaySerial());
            repayMultipleSubmitContext.setRepayMultipleSubmitBO(RepayMapping.INSTANCE.convertRepayRecordBOList2RepayMultipleSubmitBO(repayRecordBO));;
        }
        if (repayMultipleSubmitContext.getRepayConfig() == null) {
            repayMultipleSubmitContext.setRepayConfig(channelConfigService.getRepayConfig(repayMultipleSubmitContext.getChannel()));
        }
        if (repayMultipleSubmitContext.getStageOrderBO() == null) {
            String uid = Optional.ofNullable(repayMultipleSubmitContext.getRepayMultipleSubmitBO()).map(RepayMultipleSubmitBO::getUid).orElse(null);
            if (StrUtil.isNotBlank(uid) && Indicator.isTrue(repayMultipleSubmitContext.getRepayMultipleSubmitBO().getQueryStageOrder())
                    ) {
              repayMultipleSubmitContext.setStageOrderBO( repayMultipleSubmitContext.getRepayMultipleSubmitBO().getRepayMultipleOrder().stream()
                    .map(orderBO -> {
                        List<Integer> stages = Optional.ofNullable(orderBO.getStages()).map(stagesList-> {
                            if (CollectionUtils.isEmpty(stagesList)) return null;
                            return stagesList.stream().filter(plan -> plan.getStageNo() != null).map(RepayOrderStagePlanBO::getStageNo).collect(Collectors.toList());
                        }).orElse(null);
                        StageOrderBO stageOrderBO = repayPlanQueryService.stageOrderQuery(uid, orderBO.getOrderNo(), stages);
                        return stageOrderBO;
              }).collect(Collectors.toList()));
            }
           
        }

    }

}
