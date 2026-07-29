package cn.caijiajia.channelcore.difference.defaults.bizflow.process.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.repay.RepaySubmitReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.common.repay.IRepaySubmitService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/5 18:03
 */
@Slf4j
@Component("repaySubmitProcess005")
public class RepaySubmitProcess005 extends BaseChannelProcess {

    @Resource
    private IRepayBasicService repayBasicService;

    @Autowired
    private List<IRepaySubmitService> iRepaySubmitServiceList;

    @Autowired
    private List<IRepayResultService> repayResultServiceList;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        String processHandleSource = FactsUtils.getFactsString(processContext.getFacts(), BizFact.PROCESS_HANDLE_SOURCE.getCode());
        if (StringUtils.isBlank(processHandleSource)) {
            return createCallbackProcessResult("流程请求来源非设定来源，callback");
        }
        String asynHandle = FactsUtils.getFactsString(processContext.getFacts(), BizFact.ASYN_HANDLE.getCode());
        if ("Y".equals(asynHandle)) {
            processContext.getFacts().put(BizFact.ASYN_HANDLE.getCode(), "N");
            return createSuccessProcessResult();
        }
        RepaySubmitRequest request = bizContext.getRepaySubmitRequest();
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        RepayModeEnum repayMode = RepayModeEnum.valueOf(FactsUtils.getFactsString(processContext.getFacts(), BizFact.REPAY_MODE.getCode()));
        RepaySubmitReq repaySubmitReq = bizContext.getRepaySubmitReq();
        try {
            IRepaySubmitService repaySubmitService = getIRepaySubmitService(repayMode);
            if (Objects.isNull(repaySubmitService)) {
                log.warn("未获取还款提交实现类，{} ,RepaySubmitRequest: {}", JSON.toJSONString(request));
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
            }
            repaySubmitService.repaySubmit(repaySubmitReq, bizContext.getRepayTrialResp());
            repayBasicService.updateStatusAndMessageBySerialAndChannelAndOrderNo(repaySubmitReq.getRepaymentId(), repaySubmitReq.getChannel(), repaySubmitReq.getOrderNo(), RepayOrderStatusEnum.PROCESSING.name(), null);
            return callbackProcessAndRemoveSource(processContext, "还款提交成功，转异步");
        } catch (ServiceException e) {
            log.warn("还款提交失败", e);
            repayBasicService.updateStatusAndMessageBySerialAndChannelAndOrderNo(request.getRepaymentId(), channel, repaySubmitReq.getOrderNo(), RepayOrderStatusEnum.SUBMIT_FAIL.name(), e.getMessage());
            repayResultNotify(request.getRepaymentId(), channel, repaySubmitReq.getOrderNo());
            throw e;
        } catch (Exception e) {
            log.warn("还款提交失败", e);
            repayBasicService.updateStatusAndMessageBySerialAndChannelAndOrderNo(request.getRepaymentId(), channel, repaySubmitReq.getOrderNo(), RepayOrderStatusEnum.SUBMIT_FAIL.name(), e.getMessage());
            repayResultNotify(request.getRepaymentId(), channel, repaySubmitReq.getOrderNo());
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_TRIAL_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_TRIAL_FAIL.getMsg());
        }
    }

    private void repayResultNotify(String serial, String channel, String orderNo) {
        IRepayResultService repayResultService = getIRepayResultService(channel);
        if (Objects.nonNull(repayResultService)) {
            RepayOrder repayOrder = repayBasicService.queryBySerialAndChannelAndOrderNo(serial, channel, orderNo);
            repayResultService.repayResultNotify(repayOrder);
        }
    }


    @Override
    public String getName() {
        return "还款提交";
    }

    private IRepaySubmitService getIRepaySubmitService(RepayModeEnum repayMode) {
        for (int i = 0; (iRepaySubmitServiceList != null
                && i < iRepaySubmitServiceList.size()); i++) {
            if (repayMode.equals(iRepaySubmitServiceList.get(i).repayMode())) {
                return iRepaySubmitServiceList.get(i);
            }
        }
        return null;
    }

    private IRepayResultService getIRepayResultService(String channel) {
        for (int i = 0; (repayResultServiceList != null
                && i < repayResultServiceList.size()); i++) {
            if (channel.equals(repayResultServiceList.get(i).getCreditChannel())) {
                return repayResultServiceList.get(i);
            }
        }
        return null;
    }
}
