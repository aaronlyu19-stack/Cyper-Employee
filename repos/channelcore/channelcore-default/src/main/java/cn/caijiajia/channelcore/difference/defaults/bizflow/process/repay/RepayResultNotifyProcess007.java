package cn.caijiajia.channelcore.difference.defaults.bizflow.process.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 16:17
 */
@Slf4j
@Component("repayResultNotifyProcess007")
public class RepayResultNotifyProcess007 extends BaseChannelProcess {
    @Autowired
    private List<IRepayResultService> repayResultServiceList;
    @Resource
    private IRepayBasicService repayBasicService;
    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        RepayResultRabbitMqRequest request = bizContext.getRepayResultRabbitMqRequest();
        String logJsonStr = JSON.toJSONString(request);
        log.info("接收还款结果消息 : {} " , logJsonStr);

        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannelAndOrderNo(request.getRepaymentId(), request.getChannel(),request.getOrderNo());

        IRepayResultService repayResultService = getIRepayResultService(FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode()));
        if(Objects.isNull(repayResultService)){
            log.warn("未获取借款结果实现类 ,serial: {}", request.getRepaymentId());
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
        }
        repayResultService.repayResultNotify(repayOrder);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "还款结果通知";
    }

    private IRepayResultService getIRepayResultService(String channel){
        for (int i = 0; (repayResultServiceList != null
                && i < repayResultServiceList.size()); i++) {
            if (channel.equals(repayResultServiceList.get(i).getCreditChannel())) {
                return repayResultServiceList.get(i);
            }
        }
        return null;
    }
}
