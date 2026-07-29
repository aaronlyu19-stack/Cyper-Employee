package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 14:44
 */
public class CreditApplyHandlerServiceImplTest {
    @InjectMocks
    private CreditApplyHandlerServiceImpl creditApplyHandlerService;
    @Mock
    private BizFlowExeService bizFlowExeService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void handle() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");

        // Arrange
        CreditApplyRequest creditApplyRequest = new CreditApplyRequest();
        creditApplyRequest.setCuid("123456");
        creditApplyRequest.setApplyNo("A001");
        creditApplyRequest.setChannelParams(new JSONObject());
        creditApplyRequest.setIdentificationInfoBO(new IdentificationInfoReq());

        BizflowResp<BizContext> bizflowResp = new BizflowResp<>();
        bizflowResp.setFacts(Maps.newHashMap());
        Mockito.when(bizFlowExeService.runBizFlow(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.anyMap()))
                .thenReturn(bizflowResp);
        UserApplyLog userApplyLog = new UserApplyLog();
        userApplyLog.setStatus(SubmitStatusEnum.SUBMIT_FAIL.name());

        Mockito.when(userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApplyLog);

        Mockito.when(userApplyWrapMapper.getUserApplyByCuidAndSerial(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(null);

        // Act
        DefaultResponseBody response = creditApplyHandlerService.handle(creditApplyRequest);

        System.out.println(JSON.toJSONString(response));

    }
}