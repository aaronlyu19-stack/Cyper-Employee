package cn.caijiajia.channelcore.components.service.repay;


import cn.caijiajia.channelcore.components.base.BaseMockTest;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayResultBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.RepayOrder;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderRepo;
import cn.caijiajia.channelcore.repository.settlerule.RepayOrderRepo;
import cn.caijiajia.channelcore.vo.StageOrderVO;
import cn.caijiajia.channelcore.vo.SubStageOrderInfo;
import cn.caijiajia.channelcore.vo.SubStageOrderVO;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;


/**
 * 还款动作-校验相关服务测试
 */
public class RepayCheckServiceTest extends BaseMockTest {

    @InjectMocks
    public RepayCheckService repayCheckService;

    @Spy
    private RepayDbService repayDbService;

    @Spy
    private RepayApplyBoConvert repayApplyBoConvert;

    @Mock
    private RepayOrderRepo repayOrderRepo;

    @Mock
    private LendOrderRepo lendOrderRepo;

    @Before
    public void init() {
        super.init();

        ReflectionTestUtils.setField(repayDbService, "repayOrderRepo", repayOrderRepo);
        ReflectionTestUtils.setField(repayDbService, "repayApplyBoConvert", repayApplyBoConvert);
    }

    @Test
    public void repayTrialResultTest() {
        // build
        RepayApplyBo repayApplyBo = buildRepayApplyBo();
        RepayTrialBo repayTrialBo = buildRepayTrialBo();

        // invoke
        repayCheckService.repayTrialResult(repayApplyBo, repayTrialBo);
    }

    @Test
    public void repaySubmitLendOrderErrorTest() {
        // build
        RepayApplyBo repayApplyBo = buildRepayApplyBo();
        LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus(LendSubmitStatusEnum.LEND_FAILED.name());
        List<LendOrder> lendOrderList = Lists.newArrayList(lendOrder);

        // mock
        Mockito.when(lendOrderRepo.listChannelOrderNoList(Mockito.anyString(), Mockito.anyListOf(String.class))).thenReturn(lendOrderList);

        // invoke && valid
        Assert.assertThrows(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg(), CjjServerException.class, () -> repayCheckService.repaySubmit(repayApplyBo));

    }

    @Test
    public void repaySubmitTest() {
        // build
        RepayApplyBo repayApplyBo = buildRepayApplyBo();
        LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus(LendSubmitStatusEnum.LEND_SUCCESS.name());
        List<LendOrder> lendOrderList = Lists.newArrayList(lendOrder);

        // mock
        Mockito.when(lendOrderRepo.listChannelOrderNoList(Mockito.anyString(), Mockito.anyListOf(String.class))).thenReturn(lendOrderList);

        // invoke
        repayCheckService.repaySubmit(repayApplyBo);
    }

    @Test
    public void repaySubmitIdempotentTest() {
        // build
        RepayApplyBo repayApplyBo = buildSubmitIdempotentRepayApplyBo();

        // mock
        Mockito.when(repayOrderRepo.listByChannelSerial(Mockito.anyString(), Mockito.anyString())).thenReturn(null);

        // invoke
        repayCheckService.repaySubmitIdempotent(repayApplyBo);
    }

    @Test
    public void repaySubmitIdempotentExceptionTest() {
        // build
        RepayApplyBo repayApplyBo = buildSubmitIdempotentRepayApplyBo();
        List<RepayOrder> repayOrderList = buildSubmitIdempotentDBData();

        // mock
        Mockito.when(repayOrderRepo.listByChannelSerial(Mockito.anyString(), Mockito.anyString())).thenReturn(repayOrderList);

        // invoke, assert
        Assert.assertThrows(ChannelBusinessErrorEnum.REPEAT_REPAY.getMsg(), CjjServerException.class, () -> repayCheckService.repaySubmitIdempotent(repayApplyBo));
    }

    /**
     * 测试 repaySyncIdempotent - 参数为null时返回null
     */
    @Test
    public void repaySyncIdempotent_NullParameter_ReturnsNull() {
        // invoke
        RepayResultBo result = repayCheckService.repaySyncIdempotent(null);

        // assert
        Assert.assertNull("参数为null时应该返回null", result);
    }

    /**
     * 测试 repaySyncIdempotent - 查询不到还款订单时返回null
     */
    @Test
    public void repaySyncIdempotent_NoRepayOrder_ReturnsNull() {
        // build
        RepayApplyBo repayApplyBo = buildSubmitIdempotentRepayApplyBo();

        // mock - 返回空列表
        Mockito.when(repayOrderRepo.listByChannelSerial(Mockito.anyString(), Mockito.anyString())).thenReturn(Lists.newArrayList());

        // invoke
        RepayResultBo result = repayCheckService.repaySyncIdempotent(repayApplyBo);

        // assert
        Assert.assertNull("查询不到还款订单时应该返回null", result);
    }

    /**
     * 测试 repaySyncIdempotent - 查询到还款订单且状态正常
     */
    @Test
    public void repaySyncIdempotent_WithValidStatus_ReturnsResult() {
        // build
        RepayApplyBo repayApplyBo = buildSubmitIdempotentRepayApplyBo();
        String expectedBizSerial = "test-uid-000000001";

        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setStatus(RepayOrderStatusEnum.REPAY_SUCCESS.name());
        repayOrder.setSerial(expectedBizSerial);
        List repayOrderList = Lists.newArrayList(repayOrder);

        // mock
        Mockito.when(repayOrderRepo.listByChannelSerial(Mockito.anyString(), Mockito.anyString())).thenReturn(repayOrderList);

        // invoke
        RepayResultBo result = repayCheckService.repaySyncIdempotent(repayApplyBo);

        // assert
        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertEquals("bizSerial应该匹配", expectedBizSerial, result.getBizSerial());
        Assert.assertEquals("状态应该匹配", RepayOrderStatusEnum.REPAY_SUCCESS, result.getRepayOrderStatusEnum());
    }

    /**
     * 测试 repaySyncIdempotent - 查询到还款订单但状态值无效
     */
    @Test
    public void repaySyncIdempotent_WithInvalidStatus_ReturnsDefaultStatus() {
        // build
        RepayApplyBo repayApplyBo = buildSubmitIdempotentRepayApplyBo();
        String expectedBizSerial = "test-uid-000000001";

        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setStatus("INVALID_STATUS_VALUE"); // 无效的状态值
        repayOrder.setSerial(expectedBizSerial);
        List repayOrderList = Lists.newArrayList(repayOrder);

        // mock
        Mockito.when(repayOrderRepo.listByChannelSerial(Mockito.anyString(), Mockito.anyString())).thenReturn(repayOrderList);

        // invoke
        RepayResultBo result = repayCheckService.repaySyncIdempotent(repayApplyBo);

        // assert
        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertEquals("bizSerial应该匹配", expectedBizSerial, result.getBizSerial());
        Assert.assertEquals("无效状态时应该返回默认的PROCESSING状态", RepayOrderStatusEnum.PROCESSING, result.getRepayOrderStatusEnum());
    }

    /**
     * 测试 repaySyncIdempotent - 状态为null的情况
     */
    @Test
    public void repaySyncIdempotent_WithNullStatus_ReturnsResultWithoutStatus() {
        // build
        RepayApplyBo repayApplyBo = buildSubmitIdempotentRepayApplyBo();
        String expectedBizSerial = "test-uid-000000001";

        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setStatus(null); // 状态为null
        repayOrder.setSerial(expectedBizSerial);
        List repayOrderList = Lists.newArrayList(repayOrder);

        // mock
        Mockito.when(repayOrderRepo.listByChannelSerial(Mockito.anyString(), Mockito.anyString())).thenReturn(repayOrderList);

        // invoke
        RepayResultBo result = repayCheckService.repaySyncIdempotent(repayApplyBo);

        // assert
        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertEquals("bizSerial应该匹配", expectedBizSerial, result.getBizSerial());
        Assert.assertNull("状态为null时，枚举也应该为null", result.getRepayOrderStatusEnum());
    }

    @Test
    public void testStageOrderVO(){
        StageOrderVO orderVO = new StageOrderVO();
        orderVO.setOrderNo("BT001");


        StageOrderVO subOrder = new StageOrderVO();
        subOrder.setOrderNo("SUB001");
        SubStageOrderVO sub = new SubStageOrderVO();
        sub.setSubStageOrderInfo(new SubStageOrderInfo());
        orderVO.setSubStageOrderVOList(Lists.newArrayList(sub));

        String json = JSON.toJSONString(orderVO);
        StageOrderVO parse = JSON.parseObject(json, StageOrderVO.class);
        Assert.assertNotNull(parse);
    }

    private RepayApplyBo buildSubmitIdempotentRepayApplyBo() {
        RepayApplyBo repayApplyBo = RepayApplyBo.builder()
                .bizSerial("test-uid-000000001")
                .build();
        repayApplyBo.setChannel(Constants.HB_ROUTENAME);
        return repayApplyBo;
    }

    private List<RepayOrder> buildSubmitIdempotentDBData() {
        return Lists.newArrayList(new RepayOrder());
    }

    private RepayApplyBo buildRepayApplyBo() {
        return toObject("repay/RepayApplyBo.json", RepayApplyBo.class);
    }

    private RepayTrialBo buildRepayTrialBo() {
        return toObject("repay/RepayTrialBo.json", RepayTrialBo.class);
    }
}
