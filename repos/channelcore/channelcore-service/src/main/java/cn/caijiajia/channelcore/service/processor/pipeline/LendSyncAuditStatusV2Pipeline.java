package cn.caijiajia.channelcore.service.processor.pipeline;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.mqdto.LendAuditStatusRabbitMqRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.annotation.PipelineProcessor;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@PipelineProcessor(name = "LendSyncAuditStatusV2Pipeline", maxTimes = 30, isAlarm = true)
public class LendSyncAuditStatusV2Pipeline implements PipelineProcess {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private LendFeignClient lendFeignClient;
    @Autowired
    private LendSyncResultPipeline lendSyncResultPipeline;
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private ChannelcoreProductImpl channelcoreProduct;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Resource
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Override
    public PipelineProcessResponse pipelineProcess(PipelineProcessRequest processReq) {
        LendParams lendParams = JSON.parseObject(processReq.getFacts(), LendParams.class);
        String innerSerial = lendParams.getInnerSerial();
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByInnerSerial(innerSerial);
        ParameterThreadLocal.setRequestChannel(lendParams.getChannel());
        try {
            Map<String, String> req = new HashMap<>();
            //此处用le的bizSerial获取状态
            req.put("bizSerial", lendParams.getBizSerial());
            GetLendResultResp getLendResultResp = lendFeignClient.getLendResult(req);
            if (null == getLendResultResp) {
                logger.warn("没有借款提交记录, {} ,innerSerial: {}", innerSerial);
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
            }

            /**
             * 真实放款状态
             *     init("初始"),
             *     confirmed("已确认"),
             *     canceled("已取消"),
             *     audited("审核通过"),
             *     rejected("审核拒绝"),
             *     auditing("审核中"),
             *     lent("已放款"),
             *     lending("放款中"),
             *     lendFailed("放款失败"),
             *     pushHold("推单hold帐"),
             *     lendHold("借款hold帐")
             */
            String realLendStatus = getLendResultResp.getRealLendStatus();

            switch (realLendStatus) {
                case "audited":
                case "lent":
                case "lending":
                case "lendFailed":
                case "pushHold":
                case "lendHold":

                    lendOrderWrapMapper.updateAuditStatusByOrderNo(lendOrderExt.getOrderNo(), "audited");
                    channelcoreProduct.sendRouterEventExceedMsg(lendOrderExt.getChannel(), "channelcore.queue.lendAuditStatus",
                            LendAuditStatusRabbitMqRequest.builder()
                                    .serial(lendOrderExt.getSerial())
                                    .channel(lendOrderExt.getChannel())
                                    .orderNo(lendOrderExt.getOrderNo())
                                    .auditStatus("audited")
                                    .build());

                    return PipelineProcessResponse.builder()
                            .nextProcess(lendSyncResultPipeline)
                            .processExecStatus(PipelineExecStatus.DONE)
                            .resultParam(processReq.getContextParam())
                            .build();

                case "canceled":
                case "rejected":
                    lendOrderWrapMapper.updateAuditStatusByOrderNo(lendOrderExt.getOrderNo(), "rejected");
                    channelcoreProduct.sendRouterEventExceedMsg(lendOrderExt.getChannel(), "channelcore.queue.lendAuditStatus",
                            LendAuditStatusRabbitMqRequest.builder()
                                    .serial(lendOrderExt.getSerial())
                                    .channel(lendOrderExt.getChannel())
                                    .orderNo(lendOrderExt.getOrderNo())
                                    .auditStatus("rejected")
                                    .build());

                    return PipelineProcessResponse.builder()
                            .nextProcess(lendSyncResultPipeline)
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
            logger.error(String.format("同步借款审核结果失败,innerSerial: %s", innerSerial), e);
            return PipelineProcessResponse.builder()
                    .processExecStatus(PipelineExecStatus.PAUSED)
                    .resultParam(processReq.getContextParam())
                    .build();
        }


    }
}
