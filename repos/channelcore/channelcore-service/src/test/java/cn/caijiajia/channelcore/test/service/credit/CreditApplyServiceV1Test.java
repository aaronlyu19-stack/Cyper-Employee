package cn.caijiajia.channelcore.test.service.credit;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.integration.http.feign.productbase.ProductBaseFeignClient;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditApplyServiceImpl;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditApplyServiceImplV1;
import cn.caijiajia.channelcore.service.common.track.action.TrackActionUploadService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.localized.UserApplyLocalService;
import cn.caijiajia.channelcore.service.localized.UserApplyLogLocalService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:27
*/
@Ignore
public class CreditApplyServiceV1Test extends PowerMockBaseTest {
    @InjectMocks
    private CreditApplyServiceImplV1 creditApplyServiceImpl;

    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private UserApplyLocalService userApplyLocalService;
    @Mock
    private UserApplyLogLocalService userApplyLogLocalService;
    @Mock
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Mock
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ChannelcoreProductImpl channelcoreProductImpl;
    @Mock
    private ProductBaseFeignClient productBaseFeignClient;
    @Mock
    private TrackActionUploadService trackActionUploadService;
    @Mock
    private ICreditResultService creditResultService;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private UserApplyLogMapper userApplyLogMapper;
    @Mock
    private CreditApplyServiceImplV1 creditApplyServiceImplV1;
//    @Test
//    public void startCreditApplyBizFlow() throws Exception {
//        JSONObject channelParam=new JSONObject();
//        channelParam.put("accessTypeList", Lists.newArrayList());
//        channelParam.put("bindCardBizFlowNo","1111");
//        channelParam.put("test",channelParam);
//
//        when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);
//        creditApplyServiceImplV1.startCreditApplyBizFlow("test",Maps.newHashMap(),Lists.newArrayList());
//    }
    @Test
    public void creditApply() throws Exception {
        CreditApplyRequest applyRequest=new CreditApplyRequest();
        applyRequest.setApplyNo("111");

        when(userInfoWrapMapper,"queryByUidAndChannel",any(),any()).thenReturn(new UserInfo()).thenReturn(new UserInfo());

        JSONObject channelParam=new JSONObject();
        channelParam.put("accessTypeList", Lists.newArrayList());
        channelParam.put("creditTemplate","creditId");
        channelParam.put("applyChannel","channel");
        channelParam.put("test",channelParam);
        when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);
        when(userApplyWrapMapper,"getUserApplyBySerial",any(),any()).thenReturn(null);

        ApplyResp applyResp=new ApplyResp();
        applyResp.setSuccess(true);
        when(applyCenterFeignClient,"channelApply",any()).thenReturn(applyResp);
//
        when(userApplyWrapMapper,"getUserApply",any(),any()).thenReturn(null);

        creditApplyServiceImpl.creditApply("1212","","",applyRequest);
    }
    @Test
    public void hasApiCredit() throws Exception {
        creditApplyServiceImpl.hasApiCredit("");
    }
}

