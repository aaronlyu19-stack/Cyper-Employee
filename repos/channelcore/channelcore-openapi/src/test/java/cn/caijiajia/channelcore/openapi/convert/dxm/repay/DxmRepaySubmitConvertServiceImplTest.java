package cn.caijiajia.channelcore.openapi.convert.dxm.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmResponse;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmRepayService;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 10:20
 */
public class DxmRepaySubmitConvertServiceImplTest {

    @InjectMocks
    private DxmRepaySubmitConvertServiceImpl dxmRepaySubmitConvertService;

    @Mock
    private DxmRepayService dxmRepayService;

    @Mock
    private CardBasicServiceImpl cardBasicService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(dxmRepayService.getRepayPeriodNos(Mockito.any(),Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> "1");

        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    BindCard bindCard = new BindCard();
                    bindCard.setCardId("1111");
                    bindCard.setBankCardNo("222222");
                    bindCard.setIdNo("33333");
                    bindCard.setMobile("44444");
                    return bindCard;
                });
    }

    @Test
    public void convertorToRequest() {
        // Arrange
        Object req = new Object();
        RepaySubmitRequest requestBody = new RepaySubmitRequest();
        String thirdOrderNo = "12345";
        requestBody.setThirdOrderNo(thirdOrderNo);

        // Act
        RepaySubmitRequest result = (RepaySubmitRequest) dxmRepaySubmitConvertService.convertorToRequest(req, requestBody);

        System.out.println(JSON.toJSONString(result));

    }

    @Test
    public void testRealRepayAmt() {
        String request = "{\"data\":{\"reqSn\":\"111112\",\"timestamp\":\"22222\",\"bizMsg\":{\"repayOrderId\":\"0c51cf3e-dcb8-469c-8868-faae8442e0db\",\"instLoanId\":\"loan20241108180601\",\"customerId\":202308311050001,\"repaymentType\":1,\"realRepaymentAmount\":18459,\"serialNo\":\"111111\",\"period\":2,\"bankcardInfo\":{\"bankcard\":\"6222023605477761780\",\"bankName\":\"工商银行\",\"name\":\"曹欣慧\"}}}}";
        JSONObject jsonObject = JSONObject.parseObject(request);
        RepaySubmitRequest requestBody = new RepaySubmitRequest();
        String thirdOrderNo = "12345";
        requestBody.setThirdOrderNo(thirdOrderNo);
        RepaySubmitRequest result = (RepaySubmitRequest) dxmRepaySubmitConvertService.convertorToRequest(jsonObject, requestBody);

        System.out.println(JSON.toJSONString(result));
    }

    @Test
    public void convertToDto() {
    }

    @Test
    public void exceptionConvert() {
        // given
        Throwable throwable = new ServiceException("test error message", "test error code");
        Request request = new RepaySubmitRequest();

        // when
        DxmResponse response = (DxmResponse) dxmRepaySubmitConvertService.exceptionConvert(throwable, request);

        Assert.assertEquals(DxmResCode.WRONG_ERROR.getCode(), response.getData().getRespCode());
        Assert.assertEquals("系统错误", response.getData().getRespMsg());

        // then
        System.out.println(JSON.toJSONString(response));

        response = (DxmResponse) dxmRepaySubmitConvertService.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.REPAY_FRONT_CHECK_ERROR.getCode(), "您的还款交易正在处理中，稍后可以通过“还款记录”查询结果～"),request);
        System.out.println(JSON.toJSONString(response));
    }
}