package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.zhongan.conver.lend.ZhonganLendQueryConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static cn.caijiajia.channelcore.enums.LendOrderStatusEnum.LEND_SUCCESS;

public class ZhonganLendQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganLendQueryConvert zhonganLendQueryConvert;

    @Mock
    private ILendBasicService lendBasicServiceImpl;


    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        zhonganLendQueryConvert.convertorToRequest("{\"apiName\":\"loanQuery\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 18:00:15\",\"loanOuterNo\":\"HBJDZADPA21087192420220526175727578\",\"outerCreditApplyNo\":\"HB202205261726120460349049\",\"reqNo\":\"e5f31668-0a6d-4bae-be16-d80f974e5378\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_210871924\"}");
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        LendQueryResponse resp=new LendQueryResponse();

        OrdersInfo ordersInfo = new OrdersInfo();
        ordersInfo.setAnnualFeeRate(BigDecimal.ONE);
        LendOrder lendOrder =new LendOrder();
        lendOrder.setLoanStatus(LEND_SUCCESS.name());
        lendOrder.setAmount(121211000L);
        lendOrder.setCreatedAt(DateUtil.getNewDate());
        lendOrder.setLentTime(DateUtil.getNewDate());

        HttpReqContextLocal.getArgs().put("serviceData",ordersInfo);
        HttpReqContextLocal.getArgs().put("serviceDataOrder",lendOrder);
        zhonganLendQueryConvert.convertToDto(resp);
    }

    @Test
    public void convertToDto01() {
        HttpReqContextLocal.creation();
        LendQueryResponse resp=new LendQueryResponse();

        OrdersInfo ordersInfo = new OrdersInfo();
        ordersInfo.setAnnualFeeRate(BigDecimal.ONE);
        LendOrder lendOrder =new LendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.SUBMIT_FAIL.name());
        lendOrder.setAmount(121211000L);
        lendOrder.setCreatedAt(DateUtil.getNewDate());
        lendOrder.setLentTime(DateUtil.getNewDate());

        HttpReqContextLocal.getArgs().put("serviceData",ordersInfo);
        HttpReqContextLocal.getArgs().put("serviceDataOrder",lendOrder);
        zhonganLendQueryConvert.convertToDto(resp);
    }

    @Test
    public void exceptionConvert01() {
        zhonganLendQueryConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST));
    }

    @Test
    public void exceptionConvert02() {
        zhonganLendQueryConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.CONTRACT_PAGE_ERROR_CODE));
    }

    @Test
    public void exceptionConvert03() {
        zhonganLendQueryConvert.exceptionConvert(new BizException());
    }
}