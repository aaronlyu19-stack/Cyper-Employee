package cn.caijiajia.channelcore.difference.bairong.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.difference.bairong.service.BairongCreditQueryService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongCreditQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private BairongQueryCreditConvert bairongCreditQueryConvert;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private BairongCreditQueryService bairongCreditQueryService;

    @Test
    public void test() throws Exception {

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(),Mockito.anyString()))
                        .thenReturn(new UserApply());

        HttpReqContextLocal.creation();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("bryc_hello_id","30481");
        jsonObject.put("bryc_zhuanzhuan_id", Lists.newArrayList(3));
        jsonObject.put("stageList",Lists.newArrayList(3));
        when(configsUtil, "getChannelParam", any()).thenReturn(jsonObject);
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        Mockito.when(bairongCreditQueryService.blockExpireDate(Mockito.anyString()))
                        .thenReturn(new Date().getTime());

        bairongCreditQueryConvert.convertorToRequest(JSONObject.parseObject("{\"applyId\":2011668482}  "));

        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setUserId("");
        queryCreditResponse.setApplyNo("");
        queryCreditResponse.setLawId("");
        queryCreditResponse.setMaxAmount(0);
        queryCreditResponse.setLimit(0);
        queryCreditResponse.setMinAmount(0);
        queryCreditResponse.setRangeAmount(0);
        queryCreditResponse.setLoanUnit(0);
        queryCreditResponse.setLoanTerm(Lists.newArrayList(1));
        queryCreditResponse.setLoanRate(Lists.newArrayList(0.36f));
        queryCreditResponse.setLoanDayRate(Lists.newArrayList());
        queryCreditResponse.setApprovalTime(0L);
        queryCreditResponse.setUserApplyPrimaryId(0L);
        queryCreditResponse.setAccountStatus("");
        queryCreditResponse.setExpiryTime(new Date());
        queryCreditResponse.setResult("S");
        queryCreditResponse.setReasonCode("");
        queryCreditResponse.setReasonMsg("");
        bairongCreditQueryConvert.convertToDto(queryCreditResponse);

        //公共异常处理
        bairongCreditQueryConvert.exceptionConvert(new ServiceException());
        bairongCreditQueryConvert.exceptionConvert(new BizException());
        bairongCreditQueryConvert.exceptionConvert(new TerminationException(BairongOutDTO.builder()
                .code(RespBairongSysCode.ERROR_API.getCode())
                .msg("error")
                .build()));

    }


}
