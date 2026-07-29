package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * @author wuxiaoxing
 * @date 2022/11/2 17:33
 */
@Slf4j
@Component("lendResultHandleProcess008")
public class LendResultHandleProcess008 extends BaseChannelProcess {

    @Autowired
    private List<ILendResultService> lendResultServiceList;

    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Autowired
    private LendFeignClient lendFeignClient;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        String processHandleSource = FactsUtils.getFactsString(processContext.getFacts(), BizFact.PROCESS_HANDLE_SOURCE.getCode());
        if (StringUtils.isBlank(processHandleSource)) {
            return createCallbackProcessResult("流程请求来源非设定来源，callback");
        }

        LendParams lendParams = bizContext.getLendParams();
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByInnerSerial(lendParams.getInnerSerial());
        if (!LendOrderExtStatusEnum.PROCESSING.name().equals(lendOrderExt.getStatus())) {
            return createSuccessProcessResult();
        }
        String requestStr = FactsUtils.getFactsString(processContext.getFacts(), BizFact.LEND_RESULT_RABBIT_MQ_REQUEST.getCode());

        LendResultRabbitMqRequest request = getLendResultResp(lendParams, requestStr, lendOrderExt);
        if (Objects.isNull(request)) {
            return callbackProcessAndRemoveSource(processContext, "借款状态非终态，稍后重试");
        }
        request.setInnerSerial(lendOrderExt.getInnerSerial());
        request.setBizSerial(lendParams.getBizSerial());


        ILendResultService lendResultService = getILendResultService(lendOrderExt.getChannel());
        if (Objects.isNull(lendResultService)) {
            log.warn("未获取借款结果实现类，{} ,innerSerial: {}", request.getInnerSerial(), request.getInnerSerial());
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
        }

        lendResultService.dealLendResult(request);
        if (BooleanUtils.isTrue(lendStatusIsFinal(request.getLendStatus()))) {
            return createSuccessProcessResult();
        } else {
            return callbackProcessAndRemoveSource(processContext, "借款状态非终态，稍后重试");
        }
    }

    private Boolean lendStatusIsFinal(LendStatusCode lendStatus) {
        return LendStatusCode.lendFailed.equals(lendStatus) || LendStatusCode.rejected.equals(lendStatus) || LendStatusCode.lent.equals(lendStatus);
    }

    private LendResultRabbitMqRequest getLendResultResp(LendParams lendParams, String requestStr, LendOrderExt lendOrderExt) {
        if (StringUtils.isNotBlank(requestStr)) {
            return JSON.parseObject(requestStr, LendResultRabbitMqRequest.class);
        }
        try {

            Map<String, String> req = new HashMap<>();
            //此处用le的bizSerial获取状态
            req.put("bizSerial", lendParams.getBizSerial());
            req.put("submitBizSerial", lendParams.getBizSerial());
            GetLendResultV2Resp getLendResultV2Resp = lendFeignClient.getLendResultV2(req);
            if (null == getLendResultV2Resp) {
                log.warn("没有借款提交记录, {} ,innerSerial: {}", lendParams.getInnerSerial());
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
            }
            log.info("主动拉取放款结果：{}", JSON.toJSON(getLendResultV2Resp));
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
            lendResult.setLendTime(lendOrderExt.getUpdatedAt());
            //包装消息根据轮询结果为准
            lendResult.setLendResultTime(new Date());
            lendResult.setAssetBank(getLendResultV2Resp.getAssetBank());
            lendResult.setAssetProductId(getLendResultV2Resp.getAssetProductId());

            switch (lendStatus) {
                case "lent":
                    lendResult.setLendStatus(LendStatusCode.lent);
                    lendResult.setLendFeeRate(new BigDecimal("35.99"));
                    lendResult.setCustomerIRR(new BigDecimal("35.99"));
                    log.info("主动拉取放款结果后发送消息：{}", JSON.toJSON(lendResult));
                    return lendResult;
                case "lendFailed":
                case "rejected":
                    lendResult.setLendStatus(LendStatusCode.valueOf(lendStatus));
                    lendResult.setFailedReason(getLendResultV2Resp.getStatusDesc());
                    log.info("主动拉取放款结果后发送消息：{}", JSON.toJSON(lendResult));
                    return lendResult;
                default:
                    // 等待最终结果
                    return null;
            }
        } catch (Exception e) {
            log.error(String.format("同步借款结果失败,innerSerial: %s", lendParams.getInnerSerial()), e);
            return null;
        }
    }


    @Override
    public String getName() {
        return "借款结果处理";
    }

    private ILendResultService getILendResultService(String channel) {
        for (int i = 0; (lendResultServiceList != null && i < lendResultServiceList.size()); i++) {
            if (channel.equals(lendResultServiceList.get(i).getCreditChannel())) {
                return lendResultServiceList.get(i);
            }
        }
        return null;
    }
}
