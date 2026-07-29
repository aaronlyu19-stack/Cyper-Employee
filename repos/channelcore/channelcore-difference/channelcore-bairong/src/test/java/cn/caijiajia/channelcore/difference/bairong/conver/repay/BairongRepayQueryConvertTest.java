package cn.caijiajia.channelcore.difference.bairong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongRepayQueryConvertTest extends PowerMockBaseTest {


    @InjectMocks
    private BairongRepayQueryConvert bairongRepayQueryConvert;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private IUserService userService;
    @Mock
    private ICardBasicService cardBasicService;

    @Mock
    private IRepayBasicService repayBasicService;


    @Test
    public void convertorToRequestTest() throws Exception {
        HttpReqContextLocal.creation();
        RepayOrder repayOrder = new RepayOrder() ;
        when(repayBasicService, "queryByInnerSerial", any()).thenReturn(repayOrder);
        bairongRepayQueryConvert.convertorToRequest(JSONObject.parseObject("{\"swiftNumber\":\"ca6c322f-5869-49eb-82b1-b7677fd9f0fa\",\"loanId\":2008904437} "));
    }

    @Test
    public void convertorToRequestTest01() throws Exception {
        HttpReqContextLocal.creation();
        RepayOrder repayOrder = new RepayOrder() ;
        when(repayBasicService, "queryByInnerSerial", any()).thenReturn(repayOrder);

        bairongRepayQueryConvert.convertorToRequest(JSONObject.parseObject("{\"swiftNumber\":\"ca6c322f-5869-49eb-82b1-b7677fd9f0fa\",\"loanId\":2008904437} "));
    }


    @Test
    public void convertToDtoTest01() throws Exception {
        RepayQueryResponse repayQueryResponse=new RepayQueryResponse();
        repayQueryResponse.setResult(RespChannelCoreCode.STATUS_P.getCode());
        bairongRepayQueryConvert.convertToDto(repayQueryResponse);
    }


    @Test
    public void convertToDtoTest02() throws Exception {
        RepayQueryResponse repayQueryResponse=new RepayQueryResponse();
        repayQueryResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        repayQueryResponse.setAmount(12);
        bairongRepayQueryConvert.convertToDto(repayQueryResponse);
    }



    @Test
    public void convertToDtoTest03() throws Exception {
        RepayQueryResponse repayQueryResponse=new RepayQueryResponse();
        bairongRepayQueryConvert.convertToDto(repayQueryResponse);
    }



    @Test
    public void exceptionConvertTest01() {
        try {
            bairongRepayQueryConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest02() {
        try {
            bairongRepayQueryConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST));
        } catch (Exception e) {
        }
    }



}
