package cn.caijiajia.channelcore.difference.ppd.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class PPdLendQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private PPdLendQueryConvert ppdLendQueryConvert;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ILendBasicService lendBasicService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("11111");
        lendOrder.setStage(3);
        lendOrder.setAmount(100000L);
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setUpdatedAt(new Date());
        lendOrder.setLendDate(new Date());
        lendOrder.setLentTime(new Date());

        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(lendOrder);
        when(userApplyWrapMapper, "getUserApplyPass", any(), any()).thenReturn(new UserApply());
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        ppdLendQueryConvert.convertorToRequest(JSONObject.parseObject("{\"loan_no\":\"PP01SUB1460052683807330304226\",\"order_no\":\"PP011417423742861119488360\"} "));
        HttpReqContextLocal.getArgs().put("serviceDataOrder", lendOrder);
        LendQueryResponse lendQueryResponse=new LendQueryResponse();
        lendQueryResponse.setResult("P");
        ppdLendQueryConvert.convertToDto(lendQueryResponse);

        //公共异常处理
        ServiceException serviceException=new ServiceException("Error message");
        ppdLendQueryConvert.exceptionConvert(serviceException);
        ppdLendQueryConvert.exceptionConvert(new BizException("Error message"));
        ppdLendQueryConvert.exceptionConvert(new TerminationException(PPdOutDTO.builder()
                .code(RespPPdSysCode.ERROR_400.getCode())
                .msg("error")
                .build()));

    }


}
