package cn.caijiajia.channelcore.openapi.job.dxm;

import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.config.DxmFixDataConfig;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Map;


/**
 * @author wuxiaoxing
 * @date 2024/8/1 16:34
 */
@Ignore
public class DxmLendingNationFixJobTest {

    @InjectMocks
    private DxmLendingNationFixJob job;

    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Mock
    private CustomerCenterGrayService customerCenterGrayService;

    @Mock
    private Configs configs;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private ApplyCenterDelegator applyCenterDelegator;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void testExecuteWithEmptyExternalData() {
        String externalData = "";
        JobResult result = job.execute(externalData);

        Assert.assertEquals((int) JobCodeMessages.SUCCESS_CODE, result.getCode());
        Assert.assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());

    }

    @Test
    public void testExecuteWithFixByPage() {
        Mockito.when(lendOrderWrapMapper.queryLendOrdersByChannel(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<LendOrder> lendOrderList = Lists.newArrayList();
                    LendOrder lendOrder = new LendOrder();
                    lendOrder.setUid("1111");
                    lendOrderList.add(lendOrder);

                    LendOrder lendOrder1 = new LendOrder();
                    lendOrder.setUid("2222");
                    lendOrderList.add(lendOrder1);
                    return lendOrderList;
                }).thenAnswer(invocationOnMock -> Lists.newArrayList());

        Mockito.when(customerCenterGrayService.getUserApplyInfo(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApplyInfoResp> userApplyInfoResps = Lists.newArrayList();
                    UserApplyInfoResp userApplyInfoResp = new UserApplyInfoResp();
                    userApplyInfoResp.setNation("CHN");
                    userApplyInfoResps.add(userApplyInfoResp);
                    return userApplyInfoResps;
                });

        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByUidLatest(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApplyLog userApplyLog = new UserApplyLog();
                    JSONObject jsonObject = new JSONObject();
                    JSONPath.set(jsonObject,"$.extendData.originRequest.data.bizMsg.expanding.dcOCREthnicity","汉");
                    userApplyLog.setApplyInfo(jsonObject.toJSONString());
                    return userApplyLog;
                })
                .thenAnswer(invocationOnMock -> {
                    UserApplyLog userApplyLog = new UserApplyLog();
                    JSONObject jsonObject = new JSONObject();
                    JSONPath.set(jsonObject,"$.extendData.originRequest.data.bizMsg.expanding.dcOCREthnicity","-9999");
                    userApplyLog.setApplyInfo(jsonObject.toJSONString());
                    return userApplyLog;
                });
        String externalData = "{\"type\":\"fixByPage\",\"pageNum\":1,\"pageSize\":10}";
        JobResult result = job.execute(externalData);

        Assert.assertEquals((int) JobCodeMessages.SUCCESS_CODE, result.getCode());
        Assert.assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
    }

    @Test
    public void testExecuteWithFixByConfig() {
        String externalData = "{\"type\":\"fixByConfig\"}";

        Mockito.when(configs.getDxmFixDataConfig())
                .thenAnswer(invocationOnMock -> {
                    DxmFixDataConfig dxmFixDataConfig = new DxmFixDataConfig();
                    DxmFixDataConfig.FixNation fixNation = new DxmFixDataConfig.FixNation();

                    Map<String,String> nationMap = Maps.newHashMap();
                    nationMap.put("key1","汉");
                    fixNation.setNationMap(nationMap);

                    Map<String, List<String>> uidListMap = Maps.newHashMap();
                    uidListMap.put("key1",Lists.newArrayList("11111","22222"));
                    fixNation.setUidListMap(uidListMap);

                    Map<String, List<String>> cuidListMap = Maps.newHashMap();
                    cuidListMap.put("key1",Lists.newArrayList("11111","22222"));
                    fixNation.setCuidListMap(cuidListMap);

                    dxmFixDataConfig.setFixNation(fixNation);

                    return dxmFixDataConfig;
                });

        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApply userApply = new UserApply();
                    return userApply;
                });

        JobResult result = job.execute(externalData);

        Assert.assertEquals((int) JobCodeMessages.SUCCESS_CODE, result.getCode());
        Assert.assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
    }


}
