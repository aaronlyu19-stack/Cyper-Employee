package cn.caijiajia.feecalculator.service.lendtrial;

import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.req.LendingTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.List;

public class CouponServiceTest {


    @InjectMocks
    private CouponService couponService;

    @Mock
    private CalculationMethodFactory calculationMethodFactory;

    private List<LendTrialResp> lendTrialList;
    private LendTrialReq lendTrialReq;
    private List<LendTrialResp> afterLendTrialList;
    private LendTrialReq afterLendTrialReq;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        initOriginalData();
        initAfterCouponData();
    }

    private void initOriginalData() {
        String lendTrialReqStr = "{\n" +
                "    \"assetId\":\"CCICBANK\",\n" +
                "    \"bank\":\"CCICBANK\",\n" +
                "    \"businessType\":\"CASH\",\n" +
                "    \"coupon\":{\n" +
                "        \"couponId\":\"7e570642aea9411-1850***45\",\n" +
                "        \"couponTypeEnum\":\"INTEREST_DISCOUNT_COUPON\",\n" +
                "        \"useConditions\":\"[{\\\"minLoan\\\":1000,\\\"maxLoan\\\":50000,\\\"minStages\\\":3,\\\"maxStages\\\":3,\\\"discountRatio\\\":\\\"30%\\\",\\\"discountRatioValue\\\":\\\"30\\\",\\\"redeemAmtMaxLimit\\\":\\\"20\\\"}]\",\n" +
                "        \"value\":20\n" +
                "    },\n" +
                "    \"principal\":100000,\n" +
                "    \"rate\":{\n" +
                "        \"YearRate\":0.1\n" +
                "    },\n" +
                "    \"totalStage\":3,\n" +
                "    \"types\":\"SYNC_WITH_BANK\",\n" +
                "    \"uid\":\"7e570642-aea9-4115-bef8-3f46c143c9ba\"\n" +
                "}\n";
        String lendTrialListStr = "[\n" +
                "    {\n" +
                "        \"fee\":833,\n" +
                "        \"interest\":833,\n" +
                "        \"originalFee\":833,\n" +
                "        \"originalPrincipal\":33057,\n" +
                "        \"originalWarrantyFee\":1462,\n" +
                "        \"principal\":33057,\n" +
                "        \"repayDay\":1575388800000,\n" +
                "        \"stage\":1,\n" +
                "        \"totalAmt\":35352,\n" +
                "        \"warrantyFee\":1462\n" +
                "    },\n" +
                "    {\n" +
                "        \"fee\":558,\n" +
                "        \"interest\":558,\n" +
                "        \"originalFee\":558,\n" +
                "        \"originalPrincipal\":33332,\n" +
                "        \"originalWarrantyFee\":1462,\n" +
                "        \"principal\":33332,\n" +
                "        \"repayDay\":1575475200000,\n" +
                "        \"stage\":2,\n" +
                "        \"totalAmt\":35352,\n" +
                "        \"warrantyFee\":1462\n" +
                "    },\n" +
                "    {\n" +
                "        \"fee\":280,\n" +
                "        \"interest\":280,\n" +
                "        \"originalFee\":280,\n" +
                "        \"originalPrincipal\":33611,\n" +
                "        \"originalWarrantyFee\":1462,\n" +
                "        \"principal\":33611,\n" +
                "        \"repayDay\":1575561600000,\n" +
                "        \"stage\":3,\n" +
                "        \"totalAmt\":35353,\n" +
                "        \"warrantyFee\":1462\n" +
                "    }]\n";

        lendTrialReq = JSONObject.parseObject(lendTrialReqStr, LendTrialReq.class);
        lendTrialList = JSONObject.parseArray(lendTrialListStr, LendTrialResp.class);
    }

    private void initAfterCouponData() {

        String couponAfterLendTrialReqStr = "{\n" +
                "    \"assetId\":\"CCICBANK\",\n" +
                "    \"bank\":\"CCICBANK\",\n" +
                "    \"businessType\":\"CASH\",\n" +
                "    \"coupon\":{\n" +
                "        \"couponId\":\"7e570642aea9411-1850***45\",\n" +
                "        \"couponTypeEnum\":\"INTEREST_DISCOUNT_COUPON\",\n" +
                "        \"useConditions\":\"[{\\\"minLoan\\\":1000,\\\"maxLoan\\\":50000,\\\"minStages\\\":3,\\\"maxStages\\\":3,\\\"discountRatio\\\":\\\"30%\\\",\\\"discountRatioValue\\\":\\\"30\\\",\\\"redeemAmtMaxLimit\\\":\\\"20\\\"}]\",\n" +
                "        \"value\":20\n" +
                "    },\n" +
                "    \"principal\":1890000,\n" +
                "    \"rate\":{\n" +
                "        \"MonthRate\":0.02999167\n" +
                "    },\n" +
                "    \"totalStage\":3,\n" +
                "    \"types\":\"SYNC_WITH_BANK\",\n" +
                "    \"uid\":\"7e570642-aea9-4115-bef8-3f46c143c9ba\"\n" +
                "}\n";

        String afterLendTrialListStr = "[\n" +
                "    {\n" +
                "        \"fee\":100,\n" +
                "        \"interest\":100,\n" +
                "        \"originalFee\":100,\n" +
                "        \"originalPrincipal\":3000,\n" +
                "        \"originalWarrantyFee\":100,\n" +
                "        \"principal\":3000,\n" +
                "        \"repayDay\":1575388800000,\n" +
                "        \"stage\":1,\n" +
                "        \"totalAmt\":3200,\n" +
                "        \"warrantyFee\":100\n" +
                "    },\n" +
                "    {\n" +
                "        \"fee\":100,\n" +
                "        \"interest\":100,\n" +
                "        \"originalFee\":100,\n" +
                "        \"originalPrincipal\":3000,\n" +
                "        \"originalWarrantyFee\":100,\n" +
                "        \"principal\":3000,\n" +
                "        \"repayDay\":1575475200000,\n" +
                "        \"stage\":2,\n" +
                "        \"totalAmt\":3200,\n" +
                "        \"warrantyFee\":10\n" +
                "    },\n" +
                "    {\n" +
                "        \"fee\":100,\n" +
                "        \"interest\":100,\n" +
                "        \"originalFee\":100,\n" +
                "        \"originalPrincipal\":3000,\n" +
                "        \"originalWarrantyFee\":100,\n" +
                "        \"principal\":3000,\n" +
                "        \"repayDay\":1575561600000,\n" +
                "        \"stage\":3,\n" +
                "        \"totalAmt\":3200,\n" +
                "        \"warrantyFee\":100\n" +
                "    }]\n";
        afterLendTrialReq = JSONObject.parseObject(couponAfterLendTrialReqStr, LendTrialReq.class);
        afterLendTrialList = JSONObject.parseArray(afterLendTrialListStr, LendTrialResp.class);
    }



        @Test
    public void computeWishCoupon() throws Exception {

        Mockito.when(calculationMethodFactory.getLendTrialList(CalculationMethodEnum.SYNC_WITH_BANK, lendTrialReq)).thenReturn(lendTrialList);
        Mockito.when(calculationMethodFactory.getLendTrialList(CalculationMethodEnum.SYNC_WITH_BANK, afterLendTrialReq)).thenReturn(afterLendTrialList);

        List<LendTrialResp> result = couponService.computeWishCoupon(lendTrialList, lendTrialReq, new LendingTrialReq.LendingTrial(), new Date());

        System.out.println(result);

    }
}