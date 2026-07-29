package cn.caijiajia.channelcore.service.processor.bizflow.credit;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditApplyServiceImpl;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author xun.wang
 * @description AccessProcess
 * @date 2020/7/15 10:59 上午
 */
@Slf4j
@Component
public class CreditApplyProcess extends ChannelCoreBizflowProcess {

    @Autowired
    private CreditApplyServiceImpl creditApplyServiceImpl;

    @Override
    public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {
        Map<String,Object> facts=processContext.getFacts();
        CreditApplyRequest applyRequest=request.getCreditApplyRequest();
        String uid=(String)facts.get("uid");
        String channel=(String)facts.get("channel");
        String lawId =(String)facts.get("lawId");
        //注册用户
        ApplyResp applyResp=creditApplyServiceImpl.creditApply(uid,lawId,channel,applyRequest);
        facts.put("applyResp",applyResp);
        return true;
    }

    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.SUBMIT_FAIL;
    }
    @Override
    public String getName() {
        return "creditApplyProcess";
    }
}
