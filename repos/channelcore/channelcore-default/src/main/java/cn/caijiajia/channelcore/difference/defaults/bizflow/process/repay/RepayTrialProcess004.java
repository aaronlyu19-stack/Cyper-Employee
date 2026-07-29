package cn.caijiajia.channelcore.difference.defaults.bizflow.process.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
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
import cn.caijiajia.channelcore.service.common.repay.IRepaySubmitService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 15:41
 */
@Slf4j
@Component("repayTrialProcess004")
public class RepayTrialProcess004 extends BaseChannelProcess {

    @Resource
    private IRepayBasicService repayBasicService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private List<IRepaySubmitService> iRepaySubmitServiceList;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        RepaySubmitRequest request = bizContext.getRepaySubmitRequest();
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        LendOrder lendOrder = bizContext.getLendOrder();
        List<Integer> stages = bizContext.getStages();
        RepayModeEnum repayMode = RepayModeEnum.valueOf(FactsUtils.getFactsString(processContext.getFacts(), BizFact.REPAY_MODE.getCode()));
        //保存还款请求记录
        saveOrUpdateRepayOrder(request, lendOrder, stages, repayMode.name());
        //调用公共还款逻辑
        RepaySubmitReq repaySubmitReq = RepaySubmitReq.builder()
                .channel(channel)
                .stages(stages)
                .thirdOrderNo(request.getThirdOrderNo())
                .repayMode(repayMode)
                .repaymentId(request.getRepaymentId())
                .cardNo(request.getCardNo())
                .authCode(request.getAuthCode())
                .repayFrom(request.getRepayFrom() != null ? request.getRepayFrom() : RepayWay.MANUAL_REPAY)
                .innerSerial(processContext.getBizSerial())
                .build();
        IRepaySubmitService repaySubmitService = getIRepaySubmitService(repayMode);
        if (null != repaySubmitService) {
            RepayTrialResp repayTrialResp = repaySubmitService.repayTrial(repaySubmitReq);
            //度小满渠道校验还款申请金额是否小于试算金额
            if(configsUtil.commonInGray(CommonGraySwitch.REPAY_SUBMIT_CHECK_AMOUNT,channel,null)){
                if(Objects.nonNull(repayTrialResp) && repayTrialResp.getRepayAmount() > request.getRealRepaymentAmount()){
                    throw new ServiceException(ChannelBusinessErrorEnum.REPAY_TRIAL_ERROR_AMOUNT_REPAY_LESS_TRIAL.getCode(),ChannelBusinessErrorEnum.REPAY_TRIAL_ERROR_AMOUNT_REPAY_LESS_TRIAL.getMsg());
                }
            }
            processContext.getRequestParam().setRepaySubmitReq(repaySubmitReq);
            processContext.getRequestParam().setRepayTrialResp(repayTrialResp);
            return createSuccessProcessResult();
        } else {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getCode(), ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getMsg());
        }
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        RepaySubmitRequest request = bizContext.getRepaySubmitRequest();
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        LendOrder lendOrder = bizContext.getLendOrder();
        repayBasicService.updateStatusAndMessageBySerialAndChannelAndOrderNo(request.getRepaymentId(), channel, lendOrder.getOrderNo(), RepayOrderStatusEnum.SUBMIT_FAIL.name(), e.getMessage());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "还款试算";
    }

    private void saveOrUpdateRepayOrder(RepaySubmitRequest request, LendOrder lendOrder, List<Integer> stages, String repayType) {
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannelAndOrderNo(request.getRepaymentId(), lendOrder.getChannel(), lendOrder.getOrderNo());
        if (Objects.isNull(repayOrder)) {
            repayOrder = new RepayOrder();
        }
        repayOrder.setSerial(request.getRepaymentId());
        repayOrder.setChannel(lendOrder.getChannel());
        repayOrder.setCuid(request.getUserId());
        repayOrder.setUid(lendOrder.getUid());
        repayOrder.setOrderNo(lendOrder.getOrderNo());
        repayOrder.setStages(JSON.toJSONString(stages));
        repayOrder.setRepayType(repayType);
        repayOrder.setStatus(RepayOrderStatusEnum.CREATED.name());
        //还款来源如果不传递默认主动还款
        repayOrder.setRepayFrom(request.getRepayFrom() != null ? request.getRepayFrom().name() : RepayWay.MANUAL_REPAY.name());
        repayOrder.setExtInfo(request.getExtInfo());
        repayBasicService.saveOrUpdateRepayOrder(repayOrder);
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
}
