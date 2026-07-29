package cn.caijiajia.channelcore.difference.tckj.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.enums.LendAuditStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 19:07
 */
public class TckjRepayPlanServiceTest {

    @InjectMocks
    private TckjRepayPlanService tckjRepayPlanService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private CommonService commonService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        JSONObject channelParam = new JSONObject();
        channelParam.put("productId","1111");
        channelParam.put("stageList", Lists.newArrayList(3,6));
        channelParam.put("canPrepay", 1);

        Mockito.when(configsUtil.getChannelParam(Mockito.anyString()))
                .thenReturn(channelParam);

        Mockito.when(commonService.egressPostForm(Mockito.anyString(), Mockito.anyString(), Mockito.any(),
                        Mockito.any(),Mockito.any()))
                .thenReturn(null);
    }

    @Test
    public void convertRepayPlanAndNotify() {

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("1111");
        lendOrder.setLentTime(new Date());
        lendOrder.setOrderNo("123");
        lendOrder.setUpdatedAt(new Date());
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setAmount(100000L);
        lendOrder.setAuditStatus(LendAuditStatusEnum.AUDITED.getCode());

        OrderInfoResp orderInfoResp = JSON.parseObject("{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316247963931543326\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendStatus\":\"LENDING\",\"lendTime\":1672891504000,\"orderNo\":\"AS202301051000010\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7352,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7517,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7686,\"repaidAt\":1672384743000,\"repaymentDate\":1680624000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":7859,\"repaymentDate\":1683216000000,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8036,\"repaymentDate\":1685894400000,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8217,\"repaymentDate\":1688486400000,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8401,\"repaymentDate\":1691164800000,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8590,\"repaymentDate\":1693843200000,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8784,\"repaymentDate\":1696435200000,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8981,\"repaymentDate\":1699113600000,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9183,\"repaymentDate\":1701705600000,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0},{\"amount\":9605,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9394,\"repaymentDate\":1704384000000,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0}],\"principal\":100000,\"totalStage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}",OrderInfoResp.class);

        tckjRepayPlanService.convertRepayPlanAndNotify(lendOrder,orderInfoResp);
    }

    @Test
    public void convertLoanStatusNotify() {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("1111");
        lendOrder.setLentTime(new Date());
        lendOrder.setOrderNo("123");
        lendOrder.setUpdatedAt(new Date());
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setAmount(100000L);
        lendOrder.setAuditStatus(LendAuditStatusEnum.AUDITED.getCode());
        tckjRepayPlanService.convertLoanStatusNotify(lendOrder);
    }

    @Test
    public void convertLoanExceedNotify() {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("1111");
        lendOrder.setLentTime(new Date());
        lendOrder.setOrderNo("123");
        lendOrder.setUpdatedAt(new Date());
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setAmount(100000L);
        lendOrder.setAuditStatus(LendAuditStatusEnum.AUDITED.getCode());
        tckjRepayPlanService.convertLoanExceedNotify(lendOrder);
    }

    @Test
    public void convertLoanCloseNotify() {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("1111");
        lendOrder.setLentTime(new Date());
        lendOrder.setOrderNo("123");
        lendOrder.setUpdatedAt(new Date());
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setAmount(100000L);
        lendOrder.setAuditStatus(LendAuditStatusEnum.AUDITED.getCode());
        tckjRepayPlanService.convertLoanCloseNotify(lendOrder);
    }
}