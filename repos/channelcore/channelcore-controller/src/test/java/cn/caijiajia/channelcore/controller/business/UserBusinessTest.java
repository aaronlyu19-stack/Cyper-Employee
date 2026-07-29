package cn.caijiajia.channelcore.controller.business;


import cn.caijiajia.channelcore.controller.BaseSpringTest;
import cn.caijiajia.channelcore.controller.controller.LimitController;
import cn.caijiajia.channelcore.controller.controller.UserController;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.repository.settlerule.UserRepo;
import cn.caijiajia.channelcore.req.ChannelRequest;
import cn.caijiajia.channelcore.resp.BaseResp;
import cn.caijiajia.channelcore.resp.ChannelResp;
import cn.caijiajia.channelcore.resp.RepayPlanResp;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author xiayu
 */
@Ignore
public class UserBusinessTest extends BaseSpringTest {
    public static final String PATH = "user";

    @Autowired
    private UserController userController;

    @Autowired
    private UserRepo userRepo;
    @Test
    public void accountAdjustApplyTest() {
        ChannelRequest channelRequest = loadTestObj(PATH, "changeMobile.json", ChannelRequest.class);
        userController.changeRegisterInfo(channelRequest);
        UserInfo userInfo = userRepo.findOneByUid( "HB", "e76a0347-975c-41b8-892a-9efa2bb8010f");
        Assert.assertEquals("13482121976", userInfo.getMobile());
    }

}