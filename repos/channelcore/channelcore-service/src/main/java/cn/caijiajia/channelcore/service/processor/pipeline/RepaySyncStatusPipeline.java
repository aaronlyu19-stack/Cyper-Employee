package cn.caijiajia.channelcore.service.processor.pipeline;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.annotation.PipelineProcessor;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@PipelineProcessor(name = "RepaySyncStatusPipeline", maxTimes = 30, isAlarm = true)
public class RepaySyncStatusPipeline implements PipelineProcess {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private TerminalProcessService terminalProcessService;
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private ChannelcoreProductImpl channelcoreProduct;
    @Autowired
    private RepayengineFeignClient repayFeignClient;
    @Resource
    private Configs configs;

    @Override
    public PipelineProcessResponse pipelineProcess(PipelineProcessRequest processReq) {
        String bizSerial = JSON.parseObject(processReq.getFacts()).getString("innerSerial");
        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(bizSerial);
        try {
            Map<String,String> params=new HashMap<>();
            params.put("bizSerial",bizSerial);
            RepayApplyResultResp repayApplyResultResp = repayFeignClient.queryApplyResult(params);

            if (null == repayApplyResultResp) {
                logger.warn("没有还款提交记录, {} ,bizSerial: {}", bizSerial);
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
            }
            RepayStatus tradeStatus = repayApplyResultResp.getStatus();
            //针对沃易贷客诉问题新增单独判断逻辑
            //通过配置参数获取特殊处理uid
            List<String> channelcoreRepayPartSuccessUids = configs.getChannelcoreRepayPartSuccessUids();
            if(channelcoreRepayPartSuccessUids.contains(repayOrder.getUid())&&tradeStatus==RepayStatus.PART_SUCCESS) {
                logger.warn("沃易贷此用户部分还款成功当做成功处理,uid:{}", repayOrder.getUid());
                RepayResultRabbitMqRequest successToRepayResultMsg = buildRepayResultRabbitMqRequest(repayOrder, repayApplyResultResp, RepayOrderStatusEnum.REPAY_SUCCESS.name());
                repayBasicService.updateStatusAndMessageByInnerSerial(bizSerial, RepayOrderStatusEnum.REPAY_SUCCESS.name(), null);
                //更入账结果结果
                repayBasicService.updateResultInfoByInnerSerial(bizSerial, JSON.toJSONString(repayApplyResultResp));
                channelcoreProduct.sendRouterEventExceedMsg(repayOrder.getChannel(), "channelcore.queue.repayResult", successToRepayResultMsg);

                return PipelineProcessResponse.builder()
                        .nextProcess(terminalProcessService)
                        .processExecStatus(PipelineExecStatus.DONE)
                        .resultParam(processReq.getContextParam())
                        .build();
            }
            switch (tradeStatus) {
                case FAILURE:
                case INIT_ABORT:
                case PART_SUCCESS:

                    RepayResultRabbitMqRequest failedToRepayResultMsg = buildRepayResultRabbitMqRequest(repayOrder, repayApplyResultResp, RepayOrderStatusEnum.REPAY_FAIL.name());
                    repayBasicService.updateStatusAndMessageByInnerSerial(bizSerial, RepayOrderStatusEnum.REPAY_FAIL.name(), repayApplyResultResp.getMessage());
                    //更入账结果结果
                    repayBasicService.updateResultInfoByInnerSerial(bizSerial,JSON.toJSONString(repayApplyResultResp));
                    channelcoreProduct.sendRouterEventExceedMsg(repayOrder.getChannel(), "channelcore.queue.repayResult", failedToRepayResultMsg);

                    return PipelineProcessResponse.builder()
                            .nextProcess(terminalProcessService)
                            .processExecStatus(PipelineExecStatus.DONE)
                            .resultParam(processReq.getContextParam())
                            .build();
                case SUCCESS:
                    RepayResultRabbitMqRequest successToRepayResultMsg = buildRepayResultRabbitMqRequest(repayOrder, repayApplyResultResp, RepayOrderStatusEnum.REPAY_SUCCESS.name());
                    repayBasicService.updateStatusAndMessageByInnerSerial(bizSerial, RepayOrderStatusEnum.REPAY_SUCCESS.name(), null);
                    //更入账结果结果
                    repayBasicService.updateResultInfoByInnerSerial(bizSerial,JSON.toJSONString(repayApplyResultResp));
                    channelcoreProduct.sendRouterEventExceedMsg(repayOrder.getChannel(), "channelcore.queue.repayResult", successToRepayResultMsg);

                    return PipelineProcessResponse.builder()
                            .nextProcess(terminalProcessService)
                            .processExecStatus(PipelineExecStatus.DONE)
                            .resultParam(processReq.getContextParam())
                            .build();
                default:
                    // 等待最终结果
                    return PipelineProcessResponse.builder()
                            .processExecStatus(PipelineExecStatus.PAUSED)
                            .resultParam(processReq.getContextParam())
                            .build();
            }


        } catch (Exception e) {
            logger.error(String.format("同步TO还款结果失败,bizSerial: %s", bizSerial), e);
            return PipelineProcessResponse.builder()
                    .processExecStatus(PipelineExecStatus.PAUSED)
                    .resultParam(processReq.getContextParam())
                    .build();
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

}
