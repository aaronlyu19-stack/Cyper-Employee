package cn.caijiajia.channelcore.controller.business;


import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.controller.BaseSpringTest;
import cn.caijiajia.channelcore.controller.controller.CreditController;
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
public class ApplyBusinessTest extends BaseSpringTest {
    public static final String PATH = "apply";

    @Autowired
    private CreditController creditController;

    @Test
    public void applyTest() {
        ChannelRequest channelRequest = loadTestObj(PATH, "apply.json", ChannelRequest.class);
        ChannelResp applyResp = creditController.apply(channelRequest);
        CreditApplyResponse creditApplyResponse = JSON.parseObject(applyResp.getData(), CreditApplyResponse.class);
        Assert.assertEquals(SubmitStatusEnum.INIT.name(), creditApplyResponse.getCreditStatus());
    }

    @Test
    public void queryCreditResponseTest() {
        ChannelRequest channelRequest = loadTestObj(PATH, "apply_result.json", ChannelRequest.class);
        ChannelResp applyResp = creditController.queryCreditResponse(channelRequest);
        QueryCreditResponse queryCreditResponse = JSON.parseObject(applyResp.getData(), QueryCreditResponse.class);
        Assert.assertNotNull(queryCreditResponse);
    }

    @Test
    public void supplementTest() {
        ChannelRequest channelRequest = loadTestObj(PATH, "supplement.json", ChannelRequest.class);
        ChannelResp applyResp = creditController.supplement(channelRequest);
        BaseResp resp = JSON.parseObject(applyResp.getData(), BaseResp.class);
        Assert.assertNotNull(resp);
    }
}