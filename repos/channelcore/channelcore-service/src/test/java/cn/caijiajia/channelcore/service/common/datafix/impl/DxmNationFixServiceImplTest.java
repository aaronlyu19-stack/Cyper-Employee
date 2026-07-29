package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/8/1 17:45
 */
public class DxmNationFixServiceImplTest {

    @InjectMocks
    private DxmNationFixServiceImpl dxmNationFixService;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Mock
    private ApplyCenterDelegator applyCenterDelegator;


    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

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


    }

    @Test
    public void fixType() {
        dxmNationFixService.fixType();
    }

    @Test
    public void fixByJob() {
        dxmNationFixService.fixByJob("{\"fixType\":\"FIX_DXM_LEND_NATION\",\"fixBy\":\"JOB\",\"fixData\":[{\"uid\":\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\",\"nation\":\"汉\"}]}");
    }

    @Test
    public void fix() {
        dxmNationFixService.fix("1111","2222");
        dxmNationFixService.fix("1111","");
    }

//    @Test
//    public void fixByDp() {
//        dxmNationFixService.fixByDp("{\"fixType\":\"FIX_DXM_LEND_NATION\",\"fixBy\":\"DP\",\"bucketName\":\"lattebank-bigdata-dp-ads-app-blacklst-sit\",\"filePath\":\"ads_app_custaccount.db/ads_app_custaccount_cas_s_api_dxm_nation_fix_oss/\",\"fieldList\":\"uid,nation\",\"ossAccount\":\"bigdata\",\"ossFileDelimiter\":\",\",\"nThread\":\"1\",\"maxWaitTaskCount\":\"10\"}");
//    }


}