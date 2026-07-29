package cn.caijiajia.channelcore.service.processor.bizflow.credit;

import java.util.Map;

import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditApplyServiceImpl;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import lombok.extern.slf4j.Slf4j;

/**
 * @author xun.wang
 * @description HasApiCreditProcess
 * @date 2020/09/28
 */
@Slf4j
@Component
public class HasApiCreditProcess extends ChannelCoreBizflowProcess {

    @Autowired
    private CreditApplyServiceImpl creditApplyServiceImpl;

    @Override
    public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {
        Map<String,Object> facts=processContext.getFacts();
        String uid=(String)facts.get("uid");
        return creditApplyServiceImpl.hasApiCredit(uid);
    }

    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.CREDIT_EXIST;
    }

    @Override
    public String getName() {
        return "hasApiCreditProcess";
    }
}
