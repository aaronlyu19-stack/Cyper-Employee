package cn.caijiajia.channelcore.openapi.convert.ksqb.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfoClosed;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbCreditContractState;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.CLOSED_USER_INFO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

/**
 * @author wuxiaoxing
 * @date 2024/9/19 15:31
 */
public class KsqbCreditLimitConvertServiceImplTest {


    @InjectMocks
    private KsqbCreditLimitConvertServiceImpl creditLimitConvertService;

    @Mock
    private UserFeignClient userFeignClient;

    @Mock
    private UserInfoHelper userInfoHelper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 默认mock userInfoHelper行为
        when(userInfoHelper.isUserCancelled(any(UserVo.class))).thenReturn(false);
    }

    @Test
    public void convertToDto() {

        String str = "{\"accoCreatedDate\":1716188691000,\"accoExpireDate\":1727107200000,\"accountStatus\":\"ACTIVE\",\"applyNo\":\"CA656583961241464893\",\"availableAmount\":88780.32,\"creditAmount\":100000.00,\"effectiveDate\":\"2024-05-20\",\"expireDate\":\"2024-09-24\",\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"cooperateFeeRate\":0.0,\"cooperateLateFeeRate\":0.0,\"discountRate\":0.0,\"feeRate\":0.0134,\"interestRate\":0.0,\"lateFeeRate\":0.0,\"stage\":3},{\"annualFeeRate\":0.2399,\"cooperateFeeRate\":0.0,\"cooperateLateFeeRate\":0.0,\"discountRate\":0.0,\"feeRate\":0.0118,\"interestRate\":0.0,\"lateFeeRate\":0.0,\"stage\":6},{\"annualFeeRate\":0.3599,\"cooperateFeeRate\":0.0,\"cooperateLateFeeRate\":0.0,\"discountRate\":0.0,\"feeRate\":0.0171,\"interestRate\":0.0,\"lateFeeRate\":0.0,\"stage\":12}],\"frozenAmount\":0.0,\"lawId\":\"71301be5-8647-4f2c-a34d-c010d4d26cb1\",\"maxLoanPeriods\":12,\"startLoanAmount\":500.00,\"status\":1,\"supportPeriods\":[3,6,12],\"uid\":\"173bb686-45eb-4680-a8b9-ca01d52452a5\",\"usedAmount\":10719.68,\"userId\":\"619fd11ac21eb4db2e861e6449831fc5\"}";
        CreditLimitResponse creditLimitResponse = JSON.parseObject(str, CreditLimitResponse.class);
        String resp = "{\"data\":{\"msg\":\"成功\",\"loan_apply_limit\":[{\"max_loan_apply_fen\":8878032,\"min_loan_apply_fen\":50000,\"loan_apply_fen_step\":10000,\"loan_period_limit\":[3,6,12]}],\"remain_limit_fen\":8878032,\"code\":\"SUCCESS\",\"credit_contract_state\":\"ACTIVE\",\"rate_list\":[{\"loan_rate_type\":\"YEARLY_360\",\"loan_rate\":\"0.2399\"}],\"expire_time\":1727107200000,\"credit_limit_fen\":10000000}}";

        CreditLimitRequest creditLimitRequest = new CreditLimitRequest();
        creditLimitConvertService.convertToDto(creditLimitResponse, JSON.parseObject(resp), creditLimitRequest);

        Mockito.when(userFeignClient.getUserInfo(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserVo userVo = new UserVo();
                    userVo.setStatus(Meta.Status.CLOSED);
                    userVo.setUpdatedAt(new Date());
                    return userVo;
                });
        creditLimitConvertService.convertToDto(creditLimitResponse, JSON.parseObject(resp), creditLimitRequest);

        Mockito.when(userFeignClient.getUserInfo(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserVo userVo = new UserVo();
                    userVo.setStatus(Meta.Status.NO_PASSWORD);
                    userVo.setUpdatedAt(new Date());
                    return userVo;
                });
        creditLimitConvertService.convertToDto(creditLimitResponse, JSON.parseObject(resp), creditLimitRequest);

    }

    @Test
    public void exceptionConvert() {

        UserInfoClosed userInfoClosed = new UserInfoClosed();
        userInfoClosed.setClosedAt(new Date());

        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshArgument(CLOSED_USER_INFO, userInfoClosed);
        String request = "{\"applyNo\":\"7193709238374651664\",\"userId\":\"2575716552648153764\"}";
        creditLimitConvertService.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getCode(),
                ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getMsg()), JSON.parseObject(request, CreditLimitRequest.class));
    }

    /**
     * TC01: 正常情况 - 有费率信息，用户未注销
     */
    @Test
    public void testConvertToDto_NormalFlow_WithFeeRate() {
        // Arrange
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        creditLimitResponse.setUid("testUid123");

        List<CreditLimitResponse.FeeRateResp> feeRateList = new ArrayList<>();
        feeRateList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate(0.2399f).build());
        feeRateList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate(0.3599f).build());
        feeRateList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate(0.1899f).build());
        creditLimitResponse.setFeeRateInfoList(feeRateList);

        JSONObject resp = new JSONObject();
        JSONPath.set(resp, "$.data.rate_list[0].loan_rate", 0.0f);

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);
        when(userFeignClient.getUserInfo("testUid123")).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        Object loanRateObj = JSONPath.read(output.toJSONString(), "$.data.rate_list[0].loan_rate");
        float loanRate = ((Number) loanRateObj).floatValue();
        assertThat(loanRate).isEqualTo(0.1899f, org.assertj.core.data.Offset.offset(0.0001f)); // 最小费率
    }

    /**
     * TC02: 费率信息列表为空
     */
    @Test
    public void testConvertToDto_EmptyFeeRateList() {
        // Arrange
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        creditLimitResponse.setUid("testUid456");
        creditLimitResponse.setFeeRateInfoList(new ArrayList<>());

        JSONObject resp = new JSONObject();
        JSONPath.set(resp, "$.data.rate_list[0].loan_rate", 0.5f);

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);
        when(userFeignClient.getUserInfo("testUid456")).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        Object loanRateObj = JSONPath.read(output.toJSONString(), "$.data.rate_list[0].loan_rate");
        float loanRate = ((Number) loanRateObj).floatValue();
        assertThat(loanRate).isEqualTo(0.5f, org.assertj.core.data.Offset.offset(0.0001f)); // 保持原值，未设置
    }

    /**
     * TC03: 用户已注销，有updatedAt时间
     */
    @Test
    public void testConvertToDto_UserCancelled_WithUpdatedAt() {
        // Arrange
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        creditLimitResponse.setUid("testUid789");

        List<CreditLimitResponse.FeeRateResp> feeRateList = new ArrayList<>();
        feeRateList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate(0.2399f).build());
        creditLimitResponse.setFeeRateInfoList(feeRateList);

        JSONObject resp = new JSONObject();
        JSONPath.set(resp, "$.data.rate_list[0].loan_rate", 0.0f);
        JSONPath.set(resp, "$.data.credit_contract_state", "ACTIVE");

        Date updatedDate = new Date(1716188691000L);
        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.CLOSED);
        userVo.setUpdatedAt(updatedDate);

        when(userFeignClient.getUserInfo("testUid789")).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(true);

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        String creditContractState = (String) JSONPath.read(output.toJSONString(), "$.data.credit_contract_state");
        Long expireTime = (Long) JSONPath.read(output.toJSONString(), "$.data.expire_time");

        assertThat(creditContractState).isEqualTo(KsqbCreditContractState.EXPIRED.name());
        assertThat(expireTime).isEqualTo(1716188691000L);
    }

    /**
     * TC04: 用户已注销，但updatedAt为null
     */
    @Test
    public void testConvertToDto_UserCancelled_WithoutUpdatedAt() {
        // Arrange
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        creditLimitResponse.setUid("testUid999");

        List<CreditLimitResponse.FeeRateResp> feeRateList = new ArrayList<>();
        feeRateList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate(0.2399f).build());
        creditLimitResponse.setFeeRateInfoList(feeRateList);

        JSONObject resp = new JSONObject();
        JSONPath.set(resp, "$.data.rate_list[0].loan_rate", 0.0f);
        JSONPath.set(resp, "$.data.credit_contract_state", "ACTIVE");

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.CLOSED);
        userVo.setUpdatedAt(null);

        when(userFeignClient.getUserInfo("testUid999")).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(true);

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        String creditContractState = (String) JSONPath.read(output.toJSONString(), "$.data.credit_contract_state");
        Object expireTime = JSONPath.read(output.toJSONString(), "$.data.expire_time");

        assertThat(creditContractState).isEqualTo(KsqbCreditContractState.EXPIRED.name());
        assertThat(expireTime).isNull(); // 未设置expire_time
    }

    /**
     * TC05: userFeignClient返回null
     */
    @Test
    public void testConvertToDto_UserVoIsNull() {
        // Arrange
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        creditLimitResponse.setUid("testUid888");

        List<CreditLimitResponse.FeeRateResp> feeRateList = new ArrayList<>();
        feeRateList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate(0.2399f).build());
        creditLimitResponse.setFeeRateInfoList(feeRateList);

        JSONObject resp = new JSONObject();
        JSONPath.set(resp, "$.data.rate_list[0].loan_rate", 0.0f);
        JSONPath.set(resp, "$.data.credit_contract_state", "ACTIVE");

        when(userFeignClient.getUserInfo("testUid888")).thenReturn(null);
        when(userInfoHelper.isUserCancelled(null)).thenReturn(false);

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        String creditContractState = (String) JSONPath.read(output.toJSONString(), "$.data.credit_contract_state");
        assertThat(creditContractState).isEqualTo("ACTIVE"); // 保持原状态
    }

    /**
     * TC06: 只有一个费率信息
     */
    @Test
    public void testConvertToDto_SingleFeeRate() {
        // Arrange
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        creditLimitResponse.setUid("testUid777");

        List<CreditLimitResponse.FeeRateResp> feeRateList = new ArrayList<>();
        feeRateList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate(0.2999f).build());
        creditLimitResponse.setFeeRateInfoList(feeRateList);

        JSONObject resp = new JSONObject();
        JSONPath.set(resp, "$.data.rate_list[0].loan_rate", 0.0f);

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);
        when(userFeignClient.getUserInfo("testUid777")).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        Object loanRateObj = JSONPath.read(output.toJSONString(), "$.data.rate_list[0].loan_rate");
        float loanRate = ((Number) loanRateObj).floatValue();
        assertThat(loanRate).isEqualTo(0.2999f, org.assertj.core.data.Offset.offset(0.0001f));
    }

    /**
     * TC07: 费率信息中有相同的值
     */
    @Test
    public void testConvertToDto_DuplicateFeeRates() {
        // Arrange
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        creditLimitResponse.setUid("testUid666");

        List<CreditLimitResponse.FeeRateResp> feeRateList = new ArrayList<>();
        feeRateList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate(0.2399f).build());
        feeRateList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate(0.2399f).build());
        feeRateList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate(0.3599f).build());
        creditLimitResponse.setFeeRateInfoList(feeRateList);

        JSONObject resp = new JSONObject();
        JSONPath.set(resp, "$.data.rate_list[0].loan_rate", 0.0f);

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);
        when(userFeignClient.getUserInfo("testUid666")).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        Object loanRateObj = JSONPath.read(output.toJSONString(), "$.data.rate_list[0].loan_rate");
        float loanRate = ((Number) loanRateObj).floatValue();
        assertThat(loanRate).isEqualTo(0.2399f, org.assertj.core.data.Offset.offset(0.0001f)); // 最小值
    }

    /**
     * TC08: userInfoHelper抛出异常
     */
    @Test
    public void testConvertToDto_UserInfoHelperThrowsException() {
        // Arrange
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        creditLimitResponse.setUid("testUid555");

        List<CreditLimitResponse.FeeRateResp> feeRateList = new ArrayList<>();
        feeRateList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate(0.2399f).build());
        creditLimitResponse.setFeeRateInfoList(feeRateList);

        JSONObject resp = new JSONObject();
        JSONPath.set(resp, "$.data.rate_list[0].loan_rate", 0.0f);
        JSONPath.set(resp, "$.data.credit_contract_state", "ACTIVE");

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);

        when(userFeignClient.getUserInfo("testUid555")).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenThrow(new RuntimeException("Helper error"));

        // Act - 应该抛出异常
        Exception exception = assertThrows(Exception.class, () -> creditLimitConvertService.convertToDto(creditLimitResponse, resp, null));

        assertEquals("Helper error", exception.getMessage());
    }
}