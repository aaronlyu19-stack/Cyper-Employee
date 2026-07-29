package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.zhongan.conver.lend.ZhonganLendTrialConvert;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.validation.Validator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganLendTrialConvertTest extends PowerMockBaseTest {
    @InjectMocks
    private ZhonganLendTrialConvert zhonganLendTrialConvert;

    @Mock
    private Validator validator;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Test
    public void convertorToRequest() throws Exception{

        UserApply userApply = new UserApply();
        when(userApplyWrapMapper, "getUserApplyPassByCuid", any(),any()).thenReturn(userApply);
        zhonganLendTrialConvert.convertorToRequest("{\"apiName\":\"loanTrial\",\"totalInstallmentNo\":12,\"repayWay\":\"20\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 19:25:35\",\"outerCreditApplyNo\":\"HB202205261810040470847091\",\"reqNo\":\"3f43d194-a0de-4d31-a2f3-2bb5e6e82ffe\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_210892131\",\"loanAmount\":4300}");
    }

    @Test
    public void convertToDto() throws Exception{
        HttpReqContextLocal.creation();

        LendTrialResp trialResp =new LendTrialResp();
        List<LendTrialResp.PlanResp> plans =new ArrayList<>();
        LendTrialResp.PlanResp planResp=new LendTrialResp.PlanResp();
        planResp.setRepaymentDate(DateUtil.getNewDate().getTime());
        planResp.setPrincipal(12);
        planResp.setFee(21);
        planResp.setWarrantyFee(21);
        plans.add(planResp);
        trialResp.setPlanResps(plans);
        trialResp.setRealAnnualFeeRate(BigDecimal.ONE);
        HttpReqContextLocal.getArgs().put("serviceData",trialResp);

        JSONObject channelParam = new JSONObject();
        when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);


        zhonganLendTrialConvert.convertToDto(null);
    }
}