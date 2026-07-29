package cn.caijiajia.channelcore.controller.job;


import cn.caijiajia.channelcore.components.common.datafix.impl.HBUserMigrationService;
import cn.caijiajia.channelcore.components.domain.user.UserFixInfoBO;
import cn.caijiajia.channelcore.components.service.credit.CreditConverter;
import cn.caijiajia.channelcore.components.service.user.UserConverter;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.controller.BaseSpringTest;
import cn.caijiajia.channelcore.controller.controller.CreditController;
import cn.caijiajia.channelcore.repository.entity.DataMigrateDetail;
import cn.caijiajia.channelcore.repository.entity.UserApply;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.repository.settlerule.UserApplyRepo;
import cn.caijiajia.channelcore.repository.settlerule.UserRepo;
import cn.caijiajia.channelcore.req.ChannelRequest;
import cn.caijiajia.channelcore.resp.BaseResp;
import cn.caijiajia.channelcore.resp.ChannelResp;
import cn.caijiajia.channelcore.resp.CreditApplyResponse;
import cn.caijiajia.channelcore.resp.QueryCreditResponse;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.redisson.client.RedisConnection.getFrom;

/**
 * @author xiayu
 */
@Ignore
public class DataJobTest extends BaseSpringTest {
    public static final String PATH = "job";

    @Autowired
    private HBUserMigrationService hbUserMigrationService;
    @Autowired
    private UserRepo userRepo;

    @Autowired
    private UserApplyRepo userApplyRepo;

    @Test
    public void applyTest() {
        DataMigrateDetail dataMigrateDetail = loadTestObj(PATH, "dataMigarage.json", DataMigrateDetail.class);
        hbUserMigrationService.doFix(dataMigrateDetail);
        String dynamicFields = dataMigrateDetail.getDynamicFields();
        UserFixInfoBO userFixInfoBO = hbUserMigrationService.getFrom(dynamicFields);
        UserInfo userInfo = userRepo.findOneByOpenIdChannelMobile(userFixInfoBO.getOpenId(), Constants.HB_ROUTENAME, userFixInfoBO.getMobile());
        Assert.assertNotNull(userInfo);
        // 插入授信表
        // 2.检查记录是否存在
        UserApply userApplyExt = userApplyRepo.findByUidAndChannel(userFixInfoBO.getChannel(), userFixInfoBO.getUid());
        Assert.assertNotNull(userApplyExt);

    }

}