package cn.caijiajia.channelcore.controller.business;


import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.controller.BaseSpringTest;
import cn.caijiajia.channelcore.controller.controller.LendController;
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

public class LendBusinessTest extends BaseSpringTest {
    public static final String PATH = "apply";

    @Autowired
    private LendController lendController;

    @Test
    public void applyTest() {
        ChannelRequest channelRequest = loadTestObj(PATH, "apply.json", ChannelRequest.class);
        ChannelResp applyResp = lendController.lendSubmit(channelRequest);
        LendAuditResponse lendAuditResponse = JSON.parseObject(applyResp.getData(), LendAuditResponse.class);
        Assert.assertEquals(LendSubmitStatusEnum.INIT.name(), lendAuditResponse.getLendStatus());
    }

    @Test
    public void lendResultTest() {
        ChannelRequest channelRequest = loadTestObj(PATH, "lend_result.json", ChannelRequest.class);
        ChannelResp applyResp = lendController.lendResult(channelRequest);
        LendResultResponse lendResultResponse = JSON.parseObject(applyResp.getData(), LendResultResponse.class);
        Assert.assertNotNull(lendResultResponse);
    }

    @Test
    public void getPlanListTest() {
        ChannelRequest channelRequest = loadTestObj(PATH, "lend_result.json", ChannelRequest.class);
        ChannelResp applyResp = lendController.getPlanList(channelRequest);
        RepayPlanResp resp = JSON.parseObject(applyResp.getData(), RepayPlanResp.class);
        Assert.assertNotNull(resp);
    }
}