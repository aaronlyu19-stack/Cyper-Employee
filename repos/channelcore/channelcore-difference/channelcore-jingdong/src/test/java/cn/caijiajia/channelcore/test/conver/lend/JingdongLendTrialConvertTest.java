package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.jingdong.conver.lend.JingdongLendTrialConvert;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongOutDTO;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class JingdongLendTrialConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private JingdongLendTrialConvert jingdongLendTrialConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private IBindCardService bindCardServiceImpl;
    @Mock
    private ICreditQueryService creditQueryService;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(null);
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject() {
        });
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(),any()).thenReturn(new UserApplyLog() {
        });
        when(bindCardServiceImpl,"idempCompelBindCard",any()).thenReturn(null);
        when(creditQueryService, "creditQuery", any(),any()).thenReturn(new QueryCreditResponse() {
        });
        jingdongLendTrialConvert.convertorToRequest(JSONObject.parseObject("{\n" +
                "\"userId\": \"6c9c55caf0b54ae787f33af923afe528\", \n" +
                "\"applyNo\": \"1220714451757597\",\n" +
                "\"productId\": \"1917980058\",  \n" +
                "\"paymentAmount\": \"100000\", \n" +
                "\"loanPeriod\": \"3\",\n" +
                "\"repaymentMethod\": \"EQUAL_PRINCIPAL_INTEREST\"\n" +
                "}"));
        HttpReqContextLocal.getArgs().put("serviceData", LendTrialResp.builder()
                .realAnnualFeeRate(new BigDecimal("0.2399"))
                .capitalIRRPreposition(new BigDecimal("0.07"))
                .planResps(Lists.newArrayList(LendTrialResp.PlanResp.builder().principal(0).warrantyFee(0).fee(0).period(1).repaymentDate(System.currentTimeMillis()).build())).build());
        JingdongLendTrialResponse lendTrialResponse = new JingdongLendTrialResponse();
        jingdongLendTrialConvert.convertToDto(lendTrialResponse);

        //公共异常处理
        ServiceException serviceException=new ServiceException();
        serviceException.setErrorCode("aaa");
        jingdongLendTrialConvert.exceptionConvert(serviceException);
        jingdongLendTrialConvert.exceptionConvert(new BizException());
        jingdongLendTrialConvert.exceptionConvert(new TerminationException(JingdongOutDTO.builder()
                .build()));

    }


}
