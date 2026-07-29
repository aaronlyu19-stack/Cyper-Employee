package cn.caijiajia.channelcore.difference.bairong.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend.BairongLendTrialRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend.BairongLendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import javax.validation.Validator;

/**
 * @author wuxiaoxing
 * @date 2023/12/13 14:34
 */
public class BairongLendTrialConvertTest {

    @Mock
    private Validator validator;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @InjectMocks
    private BairongLendTrialConvert bairongLendTrialConvert;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        HttpReqContextLocal.creation();
    }

    @Test
    public void convertorToRequest() {

        BairongLendTrialRequest expectedRequest = new BairongLendTrialRequest();
        expectedRequest.setApplyId(1);
        expectedRequest.setLoanAmount(10000.0);
        expectedRequest.setLoanPeriod(3);

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(), Mockito.anyString())).thenReturn(new UserApply());

        Request result = bairongLendTrialConvert.convertorToRequest(JSON.toJSONString(expectedRequest));

    }

    @Test
    public void convertToDto() {
        LendTrialResponse lendTrialResponse = JSON.parseObject("{\"actualAmount\":100000,\"assetBank\":\"HTBANK\",\"bank\":\"HTBANK\",\"bankAreas\":[\"福建省/厦门市\",\"福建省/福州市\",\"福建市/泉州市\",\"福建其他城市\",\"以上都不是\"],\"rateDesc\":\"您的核批月利率为1.21%，每月等额本息还款。\",\"remark\":\"本金1000.0元，利息36.27元\",\"repayAmount\":103627,\"repayPlans\":[{\"amount\":34501,\"dueTime\":1678809600000,\"fee\":1772,\"periodNo\":1,\"principal\":32729,\"warrantyFee\":0},{\"amount\":34562,\"dueTime\":1681488000000,\"fee\":1233,\"periodNo\":2,\"principal\":33329,\"warrantyFee\":0},{\"amount\":34564,\"dueTime\":1684080000000,\"fee\":622,\"periodNo\":3,\"principal\":33942,\"warrantyFee\":0}],\"requestNo\":\"123456789555666\",\"result\":\"S\",\"userId\":\"2211327134266081285555112144\"}", LendTrialResponse.class);
        HttpReqContextLocal.get().getArguments().put("serviceData", JSON.parseObject("{\"actualAnnualFeeRate\":0.2199,\"assetBank\":\"HTBANK\",\"customerIRR\":21.99000,\"fee\":3627,\"feeRate\":0.0121,\"feeType\":\"MonthRate\",\"planResps\":[{\"amount\":34501,\"fee\":1772,\"period\":1,\"principal\":32729,\"repaymentDate\":1678809600000,\"warrantyFee\":0},{\"amount\":34562,\"fee\":1233,\"period\":2,\"principal\":33329,\"repaymentDate\":1681488000000,\"warrantyFee\":0},{\"amount\":34564,\"fee\":622,\"period\":3,\"principal\":33942,\"repaymentDate\":1684080000000,\"warrantyFee\":0}],\"realAnnualFeeRate\":0.2163,\"totalLendAmount\":100000,\"totalRepayAmount\":103627}", LendTrialResp.class));
        BairongLendTrialResponse actual = (BairongLendTrialResponse) bairongLendTrialConvert.convertToDto(lendTrialResponse);

        lendTrialResponse.setBankAreas(Lists.newArrayList());
        actual = (BairongLendTrialResponse) bairongLendTrialConvert.convertToDto(lendTrialResponse);
        Assert.assertNull(actual.getLoanAreas());
    }
}