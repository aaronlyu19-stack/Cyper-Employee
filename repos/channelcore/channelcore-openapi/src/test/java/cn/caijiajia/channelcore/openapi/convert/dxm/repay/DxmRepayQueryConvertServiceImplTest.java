package cn.caijiajia.channelcore.openapi.convert.dxm.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRepayQueryResponse;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmResponse;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmRepayService;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 10:08
 */
public class DxmRepayQueryConvertServiceImplTest {

    @InjectMocks
    private DxmRepayQueryConvertServiceImpl dxmRepayQueryConvertService;

    @Spy
    private DxmRepayService dxmRepayService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "DXM");

        String  repayOrder = "{\"channel\":\"DXM\",\"createdAt\":1691634776000,\"cuid\":\"123456654214\",\"extInfo\":\"{\\\"cardNo\\\":\\\"6222023605477761762\\\",\\\"bankName\\\":\\\"工商银行\\\"}\",\"id\":1750,\"innerSerial\":\"94d27780-ff9a-4568-b297-8a10833be85a\",\"orderNo\":\"AS202308091000012\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"94d27780-ff9a-4568-b297-8a10833be85a\\\",\\\"createAt\\\":1691634780000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":0,\\\"lockSerial\\\":\\\"94d27780-ff9a-4568-b297-8a10833be85a\\\",\\\"rebackAmount\\\":0,\\\"rebackCardNo\\\":\\\"\\\",\\\"rebackChannel\\\":\\\"\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":89260,\\\"repayApplyNo\\\":\\\"94d27780-ff9a-4568-b297-8a10833be85a\\\",\\\"repayApplySplit\\\":false,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账成功\\\",\\\"deductStatus\\\":\\\"RECORD_SUCCESS\\\",\\\"earlySettleFee\\\":0,\\\"fee\\\":3208,\\\"interest\\\":0,\\\"lateFee\\\":0,\\\"orderNo\\\":\\\"AS202308091000012\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"principle\\\":82007,\\\"repayAmount\\\":89260,\\\"repayChannel\\\":\\\"BAOFOOPAY\\\",\\\"stagePlanNo\\\":\\\"AS2023080910000120600\\\",\\\"warrantyFee\\\":4045}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"DXM\\\",\\\"stageOrderNoList\\\":[\\\"AS202308091000012\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":89260,\\\"stageOrderNo\\\":\\\"AS202308091000012\\\",\\\"stagePlanNo\\\":\\\"AS2023080910000120600\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2023080910000120600\\\"],\\\"standardCodeList\\\":[],\\\"status\\\":\\\"SUCCESS\\\",\\\"successAmount\\\":89260,\\\"uid\\\":\\\"485238a2-d9f7-477d-bd08-308fea2251ac\\\",\\\"updateAt\\\":1691634781000}\",\"serial\":\"dxm123r1\",\"stages\":\"[1]\",\"status\":\"REPAY_SUCCESS\",\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\",\"updatedAt\":1691659908000}";

        HttpReqContextLocal.getArgs().put("serviceDataRepayOrder", JSON.parseObject(repayOrder, RepayOrder.class ));


        RepaySubmitRequest repaySubmitRequest = new RepaySubmitRequest();
        repaySubmitRequest.setCardNo("exampleCardNo");
        repaySubmitRequest.setBankName("exampleBankName");

        String repayQueryResponse = "{\"amount\":89260,\"createTime\":1691634776000,\"fee\":3208,\"innerSerial\":\"94d27780-ff9a-4568-b297-8a10833be85a\",\"interest\":0,\"lateFee\":0,\"periodNos\":\"[1]\",\"prepaymentFee\":0,\"principal\":82007,\"repayApplyResultResp\":{\"bizSerial\":\"94d27780-ff9a-4568-b297-8a10833be85a\",\"createAt\":1691634780000,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"lockSerial\":\"94d27780-ff9a-4568-b297-8a10833be85a\",\"rebackAmount\":0,\"rebackCardNo\":\"\",\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayAmount\":89260,\"repayApplyNo\":\"94d27780-ff9a-4568-b297-8a10833be85a\",\"repayApplySplit\":false,\"repayDetailList\":[{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":3208,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202308091000012\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":82007,\"repayAmount\":89260,\"repayChannel\":\"BAOFOOPAY\",\"stagePlanNo\":\"AS2023080910000120600\",\"warrantyFee\":4045}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"requestSource\":\"DXM\",\"stageOrderNoList\":[\"AS202308091000012\"],\"stagePlanItemList\":[{\"amount\":89260,\"stageOrderNo\":\"AS202308091000012\",\"stagePlanNo\":\"AS2023080910000120600\"}],\"stagePlanNoList\":[\"AS2023080910000120600\"],\"standardCodeList\":[],\"status\":\"SUCCESS\",\"successAmount\":89260,\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\",\"updateAt\":1691634781000},\"repaymentId\":\"dxm123r1\",\"result\":\"S\",\"resultTime\":1691659908000,\"status\":\"REPAY_SUCCESS\",\"successAmount\":89260,\"thirdOrderNo\":\"dxm123\",\"userId\":\"123456654214\",\"warrantyFee\":4045}";

        // Act
        Object result = dxmRepayQueryConvertService.convertToDto(JSON.parseObject(repayQueryResponse, RepayQueryResponse.class ),
                null, null);

        System.out.println(JSON.toJSONString(result));

    }

    @Test
    public void convertPartSuccess() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "DXM");

        String  repayOrder = "{\"channel\":\"DXM\",\"createdAt\":1691634776000,\"cuid\":\"123456654214\",\"extInfo\":\"{\\\"cardNo\\\":\\\"6222023605477761762\\\",\\\"bankName\\\":\\\"工商银行\\\"}\",\"id\":1750,\"innerSerial\":\"94d27780-ff9a-4568-b297-8a10833be85a\",\"orderNo\":\"AS202308091000012\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"94d27780-ff9a-4568-b297-8a10833be85a\\\",\\\"createAt\\\":1691634780000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":0,\\\"lockSerial\\\":\\\"94d27780-ff9a-4568-b297-8a10833be85a\\\",\\\"rebackAmount\\\":0,\\\"rebackCardNo\\\":\\\"\\\",\\\"rebackChannel\\\":\\\"\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":89260,\\\"repayApplyNo\\\":\\\"94d27780-ff9a-4568-b297-8a10833be85a\\\",\\\"repayApplySplit\\\":false,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账成功\\\",\\\"deductStatus\\\":\\\"RECORD_SUCCESS\\\",\\\"earlySettleFee\\\":0,\\\"fee\\\":3208,\\\"interest\\\":0,\\\"lateFee\\\":0,\\\"orderNo\\\":\\\"AS202308091000012\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"principle\\\":82007,\\\"repayAmount\\\":89260,\\\"repayChannel\\\":\\\"BAOFOOPAY\\\",\\\"stagePlanNo\\\":\\\"AS2023080910000120600\\\",\\\"warrantyFee\\\":4045}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"DXM\\\",\\\"stageOrderNoList\\\":[\\\"AS202308091000012\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":89260,\\\"stageOrderNo\\\":\\\"AS202308091000012\\\",\\\"stagePlanNo\\\":\\\"AS2023080910000120600\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2023080910000120600\\\"],\\\"standardCodeList\\\":[],\\\"status\\\":\\\"SUCCESS\\\",\\\"successAmount\\\":89260,\\\"uid\\\":\\\"485238a2-d9f7-477d-bd08-308fea2251ac\\\",\\\"updateAt\\\":1691634781000}\",\"serial\":\"dxm123r1\",\"stages\":\"[1]\",\"status\":\"REPAY_SUCCESS\",\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\",\"updatedAt\":1691659908000}";

        HttpReqContextLocal.getArgs().put("serviceDataRepayOrder", JSON.parseObject(repayOrder, RepayOrder.class ));


        RepaySubmitRequest repaySubmitRequest = new RepaySubmitRequest();
        repaySubmitRequest.setCardNo("exampleCardNo");
        repaySubmitRequest.setBankName("exampleBankName");

        String repayQueryResponse = "{\"createTime\":1677235611000,\"innerSerial\":\"be404e23-e0ca-494f-b86f-adc60fd9e64c\",\"orderNo\":\"AS202302241000024\",\"periodNos\":\"[1]\",\"reasonCode\":\"C713\",\"reasonMsg\":\"啊啊啊1\",\"remark\":\"啊啊啊1\",\"repayApplyResultResp\":{\"bizSerial\":\"be404e23-e0ca-494f-b86f-adc60fd9e64c\",\"createAt\":1677235612000,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"failureAmount\":1973,\"lockSerial\":\"82b04d6d-b2c3-4cc7-aa5c-cf99585aedb8\",\"message\":\"啊啊啊1\",\"rebackAmount\":0,\"rebackCardNo\":\"\",\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayAmount\":4973,\"repayApplyNo\":\"82b04d6d-b2c3-4cc7-aa5c-cf99585aedb8\",\"repayApplySplit\":true,\"repayDetailList\":[{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202302241000024\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":3000,\"repayAmount\":3000,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2023022410000241200\",\"warrantyFee\":0}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"requestSource\":\"AQY\",\"stageOrderNoList\":[\"AS202302241000024\"],\"stagePlanItemList\":[{\"amount\":4973,\"stageOrderNo\":\"AS202302241000024\",\"stagePlanNo\":\"AS2023022410000241200\"}],\"stagePlanNoList\":[\"AS2023022410000241200\"],\"standardCodeList\":[\"P100034\"],\"status\":\"PART_SUCCESS\",\"successAmount\":3000,\"uid\":\"1f405317-371e-466f-8914-5a33ab4e056b\",\"updateAt\":1677235861000},\"repayWay\":\"MANUAL_REPAY\",\"repaymentId\":\"HB20232241846439295115921\",\"result\":\"F\",\"resultTime\":1677236673000,\"status\":\"REPAY_FAIL\",\"successAmount\":3000,\"thirdOrderNo\":\"20230224164141731\",\"userId\":\"834752637415981559\"}";

        // Act
        DxmResponse result = (DxmResponse) dxmRepayQueryConvertService.convertToDto(JSON.parseObject(repayQueryResponse, RepayQueryResponse.class ),
                null, null);

        Assert.assertNotNull(result.getData());
        Assert.assertNotNull(result.getData().getBizMsg());

        final DxmRepayQueryResponse response = (DxmRepayQueryResponse) result.getData().getBizMsg();
        Assert.assertEquals(4, (int) response.getStatus());
        Assert.assertTrue(response.getRepaymentAmount() > 0);
    }

    @Test
    public void testPartSuccess() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "DXM");

        String  repayOrder = "{\"channel\":\"DXM\",\"createdAt\":1731061489000,\"cuid\":\"202308311050001\",\"extInfo\":\"{\\\"bankCode\\\":\\\"ICBC\\\",\\\"bankName\\\":\\\"工商银行\\\",\\\"cardNo\\\":\\\"6222023605477761780\\\",\\\"certificateNo\\\":\\\"420101199506176750\\\",\\\"mobile\\\":\\\"18738525490\\\",\\\"periodNos\\\":\\\"1\\\",\\\"repayFrom\\\":\\\"MANUAL_REPAY\\\",\\\"repaymentId\\\":\\\"94c5f893-0a06-4e61-9054-33d070f9aff1\\\",\\\"thirdOrderNo\\\":\\\"loan20241108180601\\\",\\\"realRepaymentAmount\\\":98459,\\\"userId\\\":\\\"202308311050001\\\",\\\"userName\\\":\\\"曹欣慧\\\"}\\n\",\"id\":2284,\"innerSerial\":\"1352550a-26b9-433b-b09d-da0f63f489cf\",\"orderNo\":\"AS202411081000043\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"1352550a-26b9-433b-b09d-da0f63f489cf\\\",\\\"createAt\\\":1731061490000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":0,\\\"lockSerial\\\":\\\"1352550a-26b9-433b-b09d-da0f63f489cf\\\",\\\"message\\\":\\\"还款校验不通过:不支持提前还款\\\",\\\"rebackAmount\\\":0,\\\"rebackCardNo\\\":\\\"\\\",\\\"rebackChannel\\\":\\\"\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":18459,\\\"repayApplyNo\\\":\\\"1352550a-26b9-433b-b09d-da0f63f489cf\\\",\\\"repayApplySplit\\\":true,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账成功\\\",\\\"deductStatus\\\":\\\"RECORD_SUCCESS\\\",\\\"earlySettleFee\\\":0,\\\"fee\\\":642,\\\"interest\\\":0,\\\"lateFee\\\":0,\\\"orderNo\\\":\\\"AS202411081000043\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"principle\\\":16401,\\\"repayAmount\\\":18459,\\\"repayChannel\\\":\\\"BAOFOOPAY\\\",\\\"stagePlanNo\\\":\\\"AS2024110810000430600\\\",\\\"warrantyFee\\\":1416}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"DXM\\\",\\\"stageOrderNoList\\\":[\\\"AS202411081000043\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":18459,\\\"stageOrderNo\\\":\\\"AS202411081000043\\\",\\\"stagePlanNo\\\":\\\"AS2024110810000430600\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2024110810000430600\\\"],\\\"standardCodeList\\\":[\\\"P999999\\\"],\\\"status\\\":\\\"SUCCESS\\\",\\\"successAmount\\\":18459,\\\"uid\\\":\\\"04c102ee-a6db-4c10-8cfd-4d204b978049\\\",\\\"updateAt\\\":1731061562000}\",\"serial\":\"94c5f893-0a06-4e61-9054-33d070f9aff1\",\"stages\":\"[1]\",\"status\":\"REPAY_SUCCESS\",\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updatedAt\":1731378643000}";
        HttpReqContextLocal.getArgs().put("serviceDataRepayOrder", JSON.parseObject(repayOrder, RepayOrder.class ));


        RepaySubmitRequest repaySubmitRequest = new RepaySubmitRequest();
        repaySubmitRequest.setCardNo("exampleCardNo");
        repaySubmitRequest.setBankName("exampleBankName");

        String repayQueryResponse = "{\"amount\":18459,\"createTime\":1731061489000,\"fee\":642,\"innerSerial\":\"1352550a-26b9-433b-b09d-da0f63f489cf\",\"interest\":0,\"lateFee\":0,\"orderInfoResp\":{\"accountNo\":\"0131624893712218\",\"annualFeeRate\":35.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"31624893714B865295\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1728316800000,\"interestRate\":0.00098600,\"lendCardId\":\"585df920-37d0-44ff-8488-1d0db59730df\",\"lendStatus\":\"PAY_OFF\",\"lendTime\":1731060606000,\"orderNo\":\"AS202411081000043\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":18459,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":642,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"overDueDays\":0,\"paidAmount\":18459,\"prepaymentFee\":0,\"principal\":16401,\"repaidAt\":1731061563000,\"repaymentDate\":1730995200000,\"stageNo\":1,\"stagePlanNo\":\"AS2024110810000430600\",\"startDate\":1728403200000,\"warrantyFee\":1416},{\"amount\":17702,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":54,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"overDueDays\":0,\"paidAmount\":17702,\"prepaymentFee\":944,\"principal\":16507,\"repaidAt\":1731292563000,\"repaymentDate\":1733587200000,\"stageNo\":2,\"stagePlanNo\":\"AS2024110810000430601\",\"startDate\":1731081600000,\"warrantyFee\":197},{\"amount\":16612,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"overDueDays\":0,\"paidAmount\":16612,\"prepaymentFee\":0,\"principal\":16612,\"repaidAt\":1731292563000,\"repaymentDate\":1736265600000,\"stageNo\":3,\"stagePlanNo\":\"AS2024110810000430602\",\"startDate\":1733673600000,\"warrantyFee\":0},{\"amount\":16719,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"overDueDays\":0,\"paidAmount\":16719,\"prepaymentFee\":0,\"principal\":16719,\"repaidAt\":1731292563000,\"repaymentDate\":1738944000000,\"stageNo\":4,\"stagePlanNo\":\"AS2024110810000430603\",\"startDate\":1736352000000,\"warrantyFee\":0},{\"amount\":16826,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"overDueDays\":0,\"paidAmount\":16826,\"prepaymentFee\":0,\"principal\":16826,\"repaidAt\":1731292563000,\"repaymentDate\":1741363200000,\"stageNo\":5,\"stagePlanNo\":\"AS2024110810000430604\",\"startDate\":1739030400000,\"warrantyFee\":0},{\"amount\":16935,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"overDueDays\":0,\"paidAmount\":16935,\"prepaymentFee\":0,\"principal\":16935,\"repaidAt\":1731292563000,\"repaymentDate\":1744041600000,\"stageNo\":6,\"stagePlanNo\":\"AS2024110810000430605\",\"startDate\":1741449600000,\"warrantyFee\":0}],\"principal\":100000,\"productCd\":\"API_ASSET_SELF\",\"productGroupCd\":\"DEFAULT_ORDER_GROUP\",\"settleDate\":1731254400000,\"totalStage\":6,\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\"},\"orderNo\":\"AS202411081000043\",\"periodNos\":\"[1]\",\"prepaymentFee\":0,\"principal\":16401,\"repayApplyResultResp\":{\"bizSerial\":\"1352550a-26b9-433b-b09d-da0f63f489cf\",\"createAt\":1731061490000,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"lockSerial\":\"1352550a-26b9-433b-b09d-da0f63f489cf\",\"message\":\"还款校验不通过:不支持提前还款\",\"rebackAmount\":0,\"rebackCardNo\":\"\",\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayAmount\":18459,\"repayApplyNo\":\"1352550a-26b9-433b-b09d-da0f63f489cf\",\"repayApplySplit\":true,\"repayDetailList\":[{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":642,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202411081000043\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16401,\"repayAmount\":18459,\"repayChannel\":\"BAOFOOPAY\",\"stagePlanNo\":\"AS2024110810000430600\",\"warrantyFee\":1416}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"requestSource\":\"DXM\",\"stageOrderNoList\":[\"AS202411081000043\"],\"stagePlanItemList\":[{\"amount\":18459,\"stageOrderNo\":\"AS202411081000043\",\"stagePlanNo\":\"AS2024110810000430600\"}],\"stagePlanNoList\":[\"AS2024110810000430600\"],\"standardCodeList\":[\"P999999\"],\"status\":\"SUCCESS\",\"successAmount\":18459,\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updateAt\":1731061562000},\"repayDetailList\":[{\"earlySettleFee\":0,\"fee\":642,\"interest\":0,\"lateFee\":0,\"principle\":16401,\"repayAmount\":18459,\"resultTime\":1731378643000,\"stage\":1,\"warrantyFee\":1416}],\"repayWay\":\"MANUAL_REPAY\",\"repaymentId\":\"94c5f893-0a06-4e61-9054-33d070f9aff1\",\"result\":\"S\",\"resultTime\":1731378643000,\"status\":\"REPAY_SUCCESS\",\"successAmount\":18459,\"successFee\":642,\"successInterest\":0,\"successLateFee\":0,\"successPrepaymentFee\":0,\"successPrincipal\":16401,\"successWarrantyFee\":1416,\"thirdOrderNo\":\"loan20241108180601\",\"userId\":\"202308311050001\",\"warrantyFee\":1416}";
        // Act
        DxmResponse result = (DxmResponse) dxmRepayQueryConvertService.convertToDto(JSON.parseObject(repayQueryResponse, RepayQueryResponse.class ),
                null, null);

        Assert.assertNotNull(result.getData());
        Assert.assertNotNull(result.getData().getBizMsg());

        final DxmRepayQueryResponse response = (DxmRepayQueryResponse) result.getData().getBizMsg();
        Assert.assertEquals(4, (int) response.getStatus());
        Assert.assertTrue(response.getRepaymentAmount() > 0);
    }

    @Test
    public void exceptionConvert() {
        ServiceException serviceException = new ServiceException("系统错误");
        serviceException.setErrorCode("testErrorCode");
        serviceException.setErrorMessage("系统错误");

        DxmResponse response = (DxmResponse) dxmRepayQueryConvertService.exceptionConvert(serviceException, null);

        Assert.assertEquals(DxmResCode.WRONG_ERROR.getCode(), response.getData().getRespCode());
        Assert.assertEquals("系统错误", response.getData().getRespMsg());

        System.out.println(JSON.toJSONString(response));
    }
}