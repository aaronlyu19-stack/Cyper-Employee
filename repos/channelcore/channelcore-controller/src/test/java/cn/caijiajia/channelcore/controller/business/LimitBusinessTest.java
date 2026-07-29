package cn.caijiajia.channelcore.controller.business;


import cn.caijiajia.channelcore.controller.BaseSpringTest;
import cn.caijiajia.channelcore.controller.controller.LimitController;
import cn.caijiajia.channelcore.req.ChannelRequest;
import cn.caijiajia.channelcore.resp.*;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author xiayu
 */
@Ignore
public class LimitBusinessTest extends BaseSpringTest {
    public static final String PATH = "apply";

    @Autowired
    private LimitController limitController;

    @Test
    public void accountAdjustApplyTest() {
        ChannelRequest channelRequest = loadTestObj(PATH, "accountAdjustApply.json", ChannelRequest.class);
        ChannelResp applyResp = limitController.accountAdjustApply(channelRequest);
        BaseResp resp = JSON.parseObject(applyResp.getData(), BaseResp.class);
        Assert.assertNotNull(resp);
    }

    @Test
    public void adjustCreditLimitsTest() {
        ChannelRequest channelRequest = loadTestObj(PATH, "accountAdjustApply2.json", ChannelRequest.class);
        ChannelResp applyResp = limitController.adjustCreditLimits(channelRequest);
        BaseResp resp = JSON.parseObject(applyResp.getData(), BaseResp.class);
        Assert.assertNotNull(resp);
    }

    @Test
    public void queryLimitTest() {
        ChannelRequest channelRequest = loadTestObj(PATH, "lend_result.json", ChannelRequest.class);
        ChannelResp applyResp = limitController.queryLimit(channelRequest);
        RepayPlanResp resp = JSON.parseObject(applyResp.getData(), RepayPlanResp.class);
        Assert.assertNotNull(resp);
    }
}