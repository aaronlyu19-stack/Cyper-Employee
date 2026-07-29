package cn.caijiajia.channelcore.difference.defaults.bizflow.process.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 16:08
 */
@Slf4j
@Component("repayResultHandleProcess006")
public class RepayResultHandleProcess006 extends BaseChannelProcess {
    @Resource
    private IRepayBasicService repayBasicService;
    @Autowired
    private RepayengineFeignClient repayFeignClient;
    @Resource
    private Configs configs;
    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        String processHandleSource = FactsUtils.getFactsString(processContext.getFacts(), BizFact.PROCESS_HANDLE_SOURCE.getCode());
        if(StringUtils.isBlank(processHandleSource)){
            return createCallbackProcessResult("流程请求来源非设定来源，callback");
        }
        String bizSerial = processContext.getBizSerial();
        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(bizSerial);
        if(!RepayOrderStatusEnum.PROCESSING.name().equals(repayOrder.getStatus())){
            return createSuccessProcessResult();
        }
        try {
            Map<String,String> params=new HashMap<>();
            params.put("bizSerial",bizSerial);
            RepayApplyResultResp repayApplyResultResp = repayFeignClient.queryApplyResult(params);

            if (null == repayApplyResultResp) {
                log.warn("没有还款提交记录,bizSerial: {}", bizSerial);
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
            }
            RepayStatus tradeStatus = repayApplyResultResp.getStatus();
            //针对沃易贷客诉问题新增单独判断逻辑
            //通过配置参数获取特殊处理uid
            List<String> channelcoreRepayPartSuccessUids = configs.getChannelcoreRepayPartSuccessUids();
            if(channelcoreRepayPartSuccessUids.contains(repayOrder.getUid())&&tradeStatus==RepayStatus.PART_SUCCESS) {
                log.warn("沃易贷此用户部分还款成功当做成功处理,uid:{}", repayOrder.getUid());
                RepayResultRabbitMqRequest successToRepayResultMsg = buildRepayResultRabbitMqRequest(repayOrder, repayApplyResultResp, RepayOrderStatusEnum.REPAY_SUCCESS.name());
                repayBasicService.updateStatusAndMessageByInnerSerial(bizSerial, RepayOrderStatusEnum.REPAY_SUCCESS.name(), null);
                //更入账结果结果
                repayBasicService.updateResultInfoByInnerSerial(bizSerial, JSON.toJSONString(repayApplyResultResp));
                processContext.getRequestParam().setRepayResultRabbitMqRequest(successToRepayResultMsg);
                return createSuccessProcessResult();
            }
            switch (tradeStatus) {
                case FAILURE:
                case INIT_ABORT:
                case PART_SUCCESS:
                    RepayResultRabbitMqRequest failedToRepayResultMsg = buildRepayResultRabbitMqRequest(repayOrder, repayApplyResultResp, RepayOrderStatusEnum.REPAY_FAIL.name());
                    repayBasicService.updateStatusAndMessageByInnerSerial(bizSerial, RepayOrderStatusEnum.REPAY_FAIL.name(), repayApplyResultResp.getMessage());
                    //更入账结果结果
                    repayBasicService.updateResultInfoByInnerSerial(bizSerial,JSON.toJSONString(repayApplyResultResp));
                    processContext.getRequestParam().setRepayResultRabbitMqRequest(failedToRepayResultMsg);
                    return createSuccessProcessResult();
                case SUCCESS:
                    RepayResultRabbitMqRequest successToRepayResultMsg = buildRepayResultRabbitMqRequest(repayOrder, repayApplyResultResp, RepayOrderStatusEnum.REPAY_SUCCESS.name());
                    repayBasicService.updateStatusAndMessageByInnerSerial(bizSerial, RepayOrderStatusEnum.REPAY_SUCCESS.name(), null);
                    //更入账结果结果
                    repayBasicService.updateResultInfoByInnerSerial(bizSerial,JSON.toJSONString(repayApplyResultResp));
                    processContext.getRequestParam().setRepayResultRabbitMqRequest(successToRepayResultMsg);
                    return createSuccessProcessResult();
                default:
                    // 等待最终结果
                   return callbackProcessAndRemoveSource(processContext,"还款结果，稍后重试");
            }

        } catch (Exception e) {
            log.error(String.format("同步TO还款结果失败,bizSerial: %s", bizSerial), e);
            return callbackProcessAndRemoveSource(processContext,"还款结果获取失败，稍后重试");
        }
    }

    private RepayResultRabbitMqRequest buildRepayResultRabbitMqRequest(RepayOrder repayOrder, RepayApplyResultResp repayApplyResultResp, String result) {
        RepayResultRabbitMqRequest toRepayResultMsg = new RepayResultRabbitMqRequest();
        toRepayResultMsg.setUid(repayOrder.getUid());
        toRepayResultMsg.setResult(result);
        toRepayResultMsg.setChannel(repayOrder.getChannel());
        toRepayResultMsg.setOrderNo(repayOrder.getOrderNo());
        toRepayResultMsg.setPeriodNos(JSON.parseArray(repayOrder.getStages(), Integer.class));
        toRepayResultMsg.setRepaymentId(repayOrder.getSerial());
        toRepayResultMsg.setActualAmount(repayApplyResultResp.getSuccessAmount());
        toRepayResultMsg.setAmount(repayApplyResultResp.getRepayAmount());
        toRepayResultMsg.setHandleDesc(repayApplyResultResp.getMessage());
        if(repayApplyResultResp.getExtInfoMap()!=null){
            toRepayResultMsg.setSceneCode(repayApplyResultResp.getExtInfoMap().get("sceneCode"));
        }
        toRepayResultMsg.setRepayApplyResultResp(repayApplyResultResp);
        return toRepayResultMsg;
    }

    @Override
    public String getName() {
        return "还款结果处理";
    }
}
