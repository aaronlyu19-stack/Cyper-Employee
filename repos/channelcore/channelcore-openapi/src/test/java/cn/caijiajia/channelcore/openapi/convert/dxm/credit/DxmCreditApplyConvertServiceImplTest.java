package cn.caijiajia.channelcore.openapi.convert.dxm.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.facade.Request;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;

/**
 * DxmCreditApplyConvertServiceImpl 单元测试类 (JUnit 4 版本)
 */
public class DxmCreditApplyConvertServiceImplTest {

    private static final String DEFAULT_VALUE = "-9999";
    private static final String UNKNOWN = "未知";
    @InjectMocks
    private DxmCreditApplyConvertServiceImpl dxmCreditApplyConvertService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * TC01: 所有字段为 null，不触发任何逻辑
     */
    @Test
    public void testConvertorToRequest_AllNull_NoChange() {
        CreditApplyRequest request = new CreditApplyRequest();
        Request result = dxmCreditApplyConvertService.convertorToRequest(null, request);
        assertSame(request, result);
        assertNull(request.getLbsInfoBO());
        assertNull(request.getUserBaseInfoBO());
    }

    /**
     * TC02: LBS 和 userBaseInfo 存在，但字段值不为 "-9999"，不触发任何逻辑
     */
    @Test
    public void testConvertorToRequest_ValidValues_NoChange() {
        LBSInfoReq lbs = new LBSInfoReq();
        lbs.setMeridian("123");
        lbs.setParallel("456");

        UserBaseInfoReq userBase = new UserBaseInfoReq();
        userBase.setCompanyName("有效公司");

        CreditApplyRequest request = CreditApplyRequest.builder()
                .lbsInfoBO(lbs)
                .userBaseInfoBO(userBase)
                .build();

        Request result = dxmCreditApplyConvertService.convertorToRequest(null, request);

        assertSame(request, result);
        assertEquals("123", request.getLbsInfoBO().getMeridian());
        assertEquals("456", request.getLbsInfoBO().getParallel());
        assertEquals("有效公司", request.getUserBaseInfoBO().getCompanyName());
    }

    /**
     * TC03: meridian 为 "-9999"，应被设置为 null
     */
    @Test
    public void testConvertorToRequest_MeridianIsDefaultValue_SetToNull() {
        LBSInfoReq lbs = new LBSInfoReq();
        lbs.setMeridian(DEFAULT_VALUE);
        lbs.setParallel("456");

        CreditApplyRequest request = CreditApplyRequest.builder()
                .lbsInfoBO(lbs)
                .build();

        Request result = dxmCreditApplyConvertService.convertorToRequest(null, request);

        assertSame(request, result);
        assertNull(request.getLbsInfoBO().getMeridian());
        assertEquals("456", request.getLbsInfoBO().getParallel());
    }

    /**
     * TC04: parallel 为 "-9999"，应被设置为 null
     */
    @Test
    public void testConvertorToRequest_ParallelIsDefaultValue_SetToNull() {
        LBSInfoReq lbs = new LBSInfoReq();
        lbs.setMeridian("123");
        lbs.setParallel(DEFAULT_VALUE);

        CreditApplyRequest request = CreditApplyRequest.builder()
                .lbsInfoBO(lbs)
                .build();

        Request result = dxmCreditApplyConvertService.convertorToRequest(null, request);

        assertSame(request, result);
        assertEquals("123", request.getLbsInfoBO().getMeridian());
        assertNull(request.getLbsInfoBO().getParallel());
    }

    /**
     * TC05: companyName 为 "-9999"，应被替换为 "未知"
     */
    @Test
    public void testConvertorToRequest_CompanyNameIsDefaultValue_SetToUnknown() {
        UserBaseInfoReq userBase = new UserBaseInfoReq();
        userBase.setCompanyName(DEFAULT_VALUE);

        CreditApplyRequest request = CreditApplyRequest.builder()
                .userBaseInfoBO(userBase)
                .build();

        Request result = dxmCreditApplyConvertService.convertorToRequest(null, request);

        assertSame(request, result);
        assertEquals(UNKNOWN, request.getUserBaseInfoBO().getCompanyName());
    }

    /**
     * TC06: 多个字段同时满足条件，应全部处理
     */
    @Test
    public void testConvertorToRequest_MultipleConditions_AllHandled() {
        LBSInfoReq lbs = new LBSInfoReq();
        lbs.setMeridian(DEFAULT_VALUE);
        lbs.setParallel(DEFAULT_VALUE);

        UserBaseInfoReq userBase = new UserBaseInfoReq();
        userBase.setCompanyName(DEFAULT_VALUE);

        CreditApplyRequest request = CreditApplyRequest.builder()
                .lbsInfoBO(lbs)
                .userBaseInfoBO(userBase)
                .build();

        Request result = dxmCreditApplyConvertService.convertorToRequest(null, request);

        assertSame(request, result);
        assertNull(request.getLbsInfoBO().getMeridian());
        assertNull(request.getLbsInfoBO().getParallel());
        assertEquals(UNKNOWN, request.getUserBaseInfoBO().getCompanyName());
    }
}
