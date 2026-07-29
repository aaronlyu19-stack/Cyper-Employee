package cn.caijiajia.channelcore.service.common.credit;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.service.Credit;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;

import java.util.Map;

/**
 * @author xun.wang
 * @description ICreditApplyService
 * @date 2020/6/2 4:49 下午
 */
public interface ICreditApplyService extends Credit {

    /**
     * 授信申请
     * @param uid
     * @param channel
     * @param applyRequest
     */
    ApplyResp creditApply( String uid,String lawId,String channel, CreditApplyRequest applyRequest);

    /**
     * 开始授信流程
     * @param facts
     */
    BizflowResp<BizContext> startCreditApplyBizFlow(String channel, Map<String,Object> facts, BizContext requestParam,String bizSerial);

    /**
     * 存在api授信
     * @param uid
     * @return
     */
    boolean hasApiCredit(String uid);

}
