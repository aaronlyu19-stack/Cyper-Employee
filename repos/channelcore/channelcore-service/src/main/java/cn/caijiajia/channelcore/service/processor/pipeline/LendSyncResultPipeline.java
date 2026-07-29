package cn.caijiajia.channelcore.service.processor.pipeline;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.annotation.PipelineProcessor;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcess;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@PipelineProcessor(name = "LendSyncResultPipeline", maxTimes = 30, isAlarm = true)
public class LendSyncResultPipeline implements PipelineProcess {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private LendFeignClient lendFeignClient;
    @Autowired
    private TerminalProcessService terminalProcessService;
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
            req.put("submitBizSerial", lendParams.getBizSerial());
            GetLendResultV2Resp getLendResultV2Resp = lendFeignClient.getLendResultV2(req);
            if (null == getLendResultV2Resp) {
                logger.warn("没有借款提交记录, {} ,innerSerial: {}", innerSerial);
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
            }
            logger.info("主动拉取放款结果：{}",JSON.toJSON(getLendResultV2Resp));

            /**
             * 放款状态
             *     rejected("审核拒绝"),
             *     lent("已放款"),
             *     lending("放款中"),
             *     lendFailed("放款失败"),
             */
            String lendStatus = getLendResultV2Resp.getLendStatus();
            //包装借款结果消息
            LendResultRabbitMqRequest lendResult = new LendResultRabbitMqRequest();
            lendResult.setUid(lendParams.getUid());
            lendResult.setLendAmount(getLendResultV2Resp.getRealLendAmount());
            lendResult.setStage(lendParams.getStage());
            lendResult.setOrderNo(getLendResultV2Resp.getOrderNo());
            lendResult.setFirstOrderNo(lendOrderExt.getOrderNo());
            lendResult.setLendTime(lendOrderExt.getCreatedAt());
            //包装消息根据轮询结果为准
            lendResult.setLendResultTime(new Date());
            lendResult.setAssetBank(getLendResultV2Resp.getAssetBank());
            lendResult.setAssetProductId(getLendResultV2Resp.getAssetProductId());

            switch (lendStatus) {
                case "lent":


                    lendResult.setLendStatus(LendStatusCode.lent);
                    lendResult.setLendFeeRate(new BigDecimal("35.99"));
                    lendResult.setCustomerIRR(new BigDecimal("35.99"));
                    logger.info("主动拉取放款结果后发送消息：{}",JSON.toJSON(lendResult));
                    channelcoreProduct.sendRouterEventExceedMsg(lendOrderExt.getChannel(), "channelcore.queue.lendResult", lendResult);
                    return PipelineProcessResponse.builder()
                            .nextProcess(terminalProcessService)
                            .processExecStatus(PipelineExecStatus.DONE)
                            .resultParam(processReq.getContextParam())
                            .build();

                case "lendFailed":
                case "rejected":
                    lendResult.setLendStatus(LendStatusCode.valueOf(lendStatus));
                    lendResult.setFailedReason(getLendResultV2Resp.getStatusDesc());
                    logger.info("主动拉取放款结果后发送消息：{}",JSON.toJSON(lendResult));
                    channelcoreProduct.sendRouterEventExceedMsg(lendOrderExt.getChannel(), "channelcore.queue.lendResult", lendResult);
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
            logger.error(String.format("同步借款结果失败,innerSerial: %s", innerSerial), e);
            return PipelineProcessResponse.builder()
                    .processExecStatus(PipelineExecStatus.PAUSED)
                    .resultParam(processReq.getContextParam())
                    .build();
        }


    }
}
