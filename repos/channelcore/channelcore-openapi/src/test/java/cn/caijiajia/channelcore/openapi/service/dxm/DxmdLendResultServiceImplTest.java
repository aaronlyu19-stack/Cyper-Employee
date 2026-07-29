package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.service.EncryptDecryptService;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.ParamsMapService;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.convert.ParamMapServiceImpl;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.encrypt.IEncryptService;
import cn.caijiajia.channelcore.config.service.handle.DateFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.IFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.StringFieldHandleServiceImpl;
import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendQueryHandlerService;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.openapi.crypt.dxm.DxmRsaAesEncryptServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmLendFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.sign.dxm.DxmRsaSignServiceImpl;
import cn.caijiajia.channelcore.service.common.credit.ICreditLimitService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/8/24 19:58
 */
public class DxmdLendResultServiceImplTest {

    @InjectMocks
    private DxmdLendResultServiceImpl dxmdLendResultService;
    @Mock
    private LendBasicServiceImpl lendBasicService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private LendQueryHandlerService lendQueryHandlerService;
    @Spy
    private DxmCallBackService dxmCallBackService;
    @Mock
    private ConfigNotifyService configNotifyService;
    @Mock
    private InterfaceService interfaceService;
    @Spy
    private ParamsMapService paramsMapService;
    @Spy
    private ParamMapServiceImpl paramMapService;
    @Spy
    private ServiceFetchCommon serviceFetchCommon;
    @Spy
    private DateFieldHandleService dateFieldHandleService;
    @Spy
    private StringFieldHandleServiceImpl stringFieldHandleService;
    @Spy
    private DxmRsaAesEncryptServiceImpl dxmRsaAesEncryptService;
    @Spy
    private DxmRsaSignServiceImpl dxmRsaSignService;
    @Mock
    private ParamsMapConfigWrapMapper paramsMapConfigWrapMapper;
    @Spy
    private DxmLendFieldHandleServiceImpl dxmLendFieldHandleService;
    @Mock
    private ICreditLimitService creditLimitService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private EncryptDecryptService encryptDecryptService;
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(dxmdLendResultService, "lendBasicService", lendBasicService);
        ReflectionTestUtils.setField(dxmdLendResultService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(dxmdLendResultService, "lendQueryHandlerService", lendQueryHandlerService);
        ReflectionTestUtils.setField(dxmdLendResultService, "dxmCallBackService", dxmCallBackService);

        ReflectionTestUtils.setField(dxmCallBackService, "configNotifyService", configNotifyService);

        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);
        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);

        Map<String, IFieldHandleDifferenceService> fieldHandleServiceMap = new HashMap<>();
        fieldHandleServiceMap.put(dxmLendFieldHandleService.channel()+"_"+dxmLendFieldHandleService.getHandleType(),dxmLendFieldHandleService);
        ReflectionTestUtils.setField(paramMapService, "fieldHandleServiceMap", fieldHandleServiceMap);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(dxmLendFieldHandleService, "creditLimitService", creditLimitService);
        ReflectionTestUtils.setField(dxmLendFieldHandleService, "lendBasicService", lendBasicService);
        ReflectionTestUtils.setField(dxmLendFieldHandleService, "creditQueryService", creditQueryService);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(
                dateFieldHandleService,stringFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        List<IEncryptService> encryptServiceList = Lists.newArrayList(dxmRsaAesEncryptService);
        ReflectionTestUtils.setField(serviceFetchCommon, "encryptServiceList", encryptServiceList);

        List<ISignService> signServiceList = Lists.newArrayList(dxmRsaSignService);
        ReflectionTestUtils.setField(serviceFetchCommon, "signServiceList", signServiceList);


        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"DXM\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"alg\",\"fieldName\":\"加密算法\",\"id\":6474,\"interfaceCode\":\"lendResultNotify\",\"level\":0,\"outerFieldPath\":\"$.alg\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DXM_LEND\\\",\\\"method\\\":\\\"availableLimit\\\",\\\"handleParam\\\":{\\\"uid\\\":\\\"$.uid\\\",\\\"channel\\\":\\\"DXM\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\",\"fieldKey\":\"availableLimit\",\"fieldName\":\"剩余可用额度\",\"fieldParent\":\"bizMsg\",\"id\":6498,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.availableLimit\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":6478,\"interfaceCode\":\"lendResultNotify\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"configValue\":\"loanResultNotify\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"bizType\",\"fieldName\":\"具体业务类型\",\"id\":6473,\"interfaceCode\":\"lendResultNotify\",\"level\":0,\"outerFieldPath\":\"$.bizType\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"chargeRate\",\"fieldName\":\"手续费率\",\"fieldParent\":\"bizMsg\",\"id\":6487,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.chargeRate\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"customerId\",\"fieldName\":\"客户ID\",\"fieldParent\":\"bizMsg\",\"id\":6480,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.customerId\",\"outerFieldType\":\"Long\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":6471,\"interfaceCode\":\"lendResultNotify\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"configValue\":\"3\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"graceDay\",\"fieldName\":\"宽限期\",\"fieldParent\":\"bizMsg\",\"id\":6493,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.graceDay\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":6468,\"interfaceCode\":\"lendResultNotify\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"instLoanId\",\"fieldName\":\"借据ID\",\"fieldParent\":\"bizMsg\",\"id\":6484,\"innerFieldPath\":\"$.thirdOrderNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.instLoanId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DXM_LEND\\\",\\\"method\\\":\\\"interestRate\\\",\\\"handleParam\\\":{\\\"annualFeeRate\\\":\\\"$.annualFeeRate\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\",\"fieldKey\":\"interestRate\",\"fieldName\":\"日利率\",\"fieldParent\":\"bizMsg\",\"id\":6486,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.interestRate\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":6469,\"interfaceCode\":\"lendResultNotify\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DXM_LEND\\\",\\\"method\\\":\\\"loanAuditStatusConvert\\\",\\\"handleParam\\\":{\\\"auditStatus\\\":\\\"$.auditStatus\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\",\"fieldKey\":\"loanAuditStatus\",\"fieldName\":\"用信审批状态\",\"fieldParent\":\"bizMsg\",\"id\":6482,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.loanAuditStatus\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"loanOrderId\",\"fieldName\":\"用信申请单号\",\"fieldParent\":\"bizMsg\",\"id\":6479,\"innerFieldPath\":\"$.thirdOrderNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.loanOrderId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"mgntFeeRate\",\"fieldName\":\"账户管理费率\",\"fieldParent\":\"bizMsg\",\"id\":6492,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.mgntFeeRate\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"configValue\":\"还呗合作持牌机构\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"originalLeader\",\"fieldName\":\"原始出资方\",\"fieldParent\":\"bizMsg\",\"id\":6485,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.originalLeader\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"overdueFeeRate\",\"fieldName\":\"逾期费率\",\"fieldParent\":\"bizMsg\",\"id\":6489,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.overdueFeeRate\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DXM_LEND\\\",\\\"method\\\":\\\"lendStatusConvert\\\",\\\"handleParam\\\":{\\\"loanStatus\\\":\\\"$.loanStatus\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\",\"fieldKey\":\"paymentStatus\",\"fieldName\":\"打款状态\",\"fieldParent\":\"bizMsg\",\"id\":6483,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.paymentStatus\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"long2Str\\\",\\\"handleParam\\\":{\\\"longDate\\\":\\\"$.lendSuccessTime\\\",\\\"format\\\":\\\"yyyy-MM-dd HH:mm:ss\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"paymentTime\",\"fieldName\":\"打款完成时间\",\"fieldParent\":\"bizMsg\",\"id\":6495,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.paymentTime\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"penaltyRate\",\"fieldName\":\"罚息利率\",\"fieldParent\":\"bizMsg\",\"id\":6488,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.penaltyRate\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DXM_LEND\\\",\\\"method\\\":\\\"reasonCode\\\",\\\"handleParam\\\":{\\\"loanStatus\\\":\\\"$.loanStatus\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\",\"fieldKey\":\"reasonCode\",\"fieldName\":\"原因码\",\"fieldParent\":\"bizMsg\",\"id\":6496,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.reasonCode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"reasonMsg\",\"fieldName\":\"原因描述\",\"fieldParent\":\"bizMsg\",\"id\":6497,\"innerFieldPath\":\"$.message\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.reasonMsg\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DXM_LEND\\\",\\\"method\\\":\\\"repayDay\\\",\\\"handleParam\\\":{\\\"repaymentDate\\\":\\\"$.repaymentDate\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\",\"fieldKey\":\"repayDay\",\"fieldName\":\"还款日\",\"fieldParent\":\"bizMsg\",\"id\":6494,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.repayDay\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"STRING\\\",\\\"method\\\":\\\"uuid\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.StringFieldHandleVo\\\"}\",\"fieldKey\":\"reqSn\",\"fieldName\":\"请求流水号\",\"fieldParent\":\"data\",\"id\":6476,\"interfaceCode\":\"lendResultNotify\",\"level\":1,\"outerFieldPath\":\"$.data.reqSn\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":6470,\"interfaceCode\":\"lendResultNotify\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"serviceFeeRate\",\"fieldName\":\"服务费率\",\"fieldParent\":\"bizMsg\",\"id\":6491,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.serviceFeeRate\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DXM_LEND\\\",\\\"method\\\":\\\"sessionId\\\",\\\"handleParam\\\":{\\\"serial\\\":\\\"$.thirdOrderNo\\\",\\\"channel\\\":\\\"DXM\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\",\"fieldKey\":\"sessionId\",\"fieldName\":\"会话ID\",\"fieldParent\":\"bizMsg\",\"id\":6481,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.sessionId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":6472,\"interfaceCode\":\"lendResultNotify\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"currentDate2Long\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫米时间戳\",\"fieldParent\":\"data\",\"id\":6477,\"interfaceCode\":\"lendResultNotify\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"version\",\"fieldName\":\"版本\",\"id\":6475,\"interfaceCode\":\"lendResultNotify\",\"level\":0,\"outerFieldPath\":\"$.version\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000},{\"channel\":\"DXM\",\"configValue\":\"0.00\",\"createBy\":\"SYSTEM\",\"createdAt\":1692963377000,\"fieldKey\":\"violateFeeRate\",\"fieldName\":\"违约金利率\",\"fieldParent\":\"bizMsg\",\"id\":6490,\"interfaceCode\":\"lendResultNotify\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.violateFeeRate\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692963377000}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceService.loadInterfaceConfig(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691646177000,\"id\":110,\"interfaceCode\":\"lendResultNotify\",\"interfaceName\":\"借款结果通知\",\"interfaceType\":\"HTTP_OUT\",\"methodField\":\"$.method\",\"methodValue\":\"lendResultNotify\",\"serviceType\":\"lendResultNotify\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691646177000,\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(lendQueryHandlerService.handle(Mockito.any()))
                .thenAnswer(e -> {
                    String str = "{\"amount\":50000,\"annualFeeRate\":23.99000000,\"assetBank\":\"XYXJ\",\"auditStatus\":\"audited\",\"lendSuccessTime\":1692877447000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"repaymentDate\":1695484800000,\"result\":\"S\",\"resultTime\":1692877447000,\"thirdOrderNo\":\"dxm1236\",\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\",\"userId\":\"123456654214\"}";
                    return JSON.parseObject(str, LendQueryResponse.class);
                });

        Mockito.when(lendBasicService.dealLendResult(Mockito.any()))
                .thenAnswer(e -> {
                    String str = "{\"amount\":200000,\"auditStatus\":\"audited\",\"bankCardNo\":\"6222023605477761764\",\"bankName\":\"工商银行\",\"channel\":\"DXM\",\"createdAt\":1693393249000,\"cuid\":\"test202308292033001\",\"id\":3179,\"lendDate\":1693324800000,\"lentTime\":1693393495000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202308301000052\",\"purpose\":\"9\",\"serial\":\"loan20230830173401\",\"stage\":12,\"uid\":\"5dbc7d21-9281-412c-b07c-6e0bcd866234\",\"updatedAt\":1693393496000}";
                    return JSON.parseObject(str, LendOrder.class);
                });

        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"assetId\":\"XYXJ_ZHX_FDB\",\"bank\":\"XYXJ\",\"businessType\":\"API_ASSET\",\"channel\":\"DXM\",\"createdAt\":1693388339000,\"extInfo\":\"{\\\"api_appen_lend_available_limit\\\":9800000,\\\"sessionId\\\":\\\"68255be2-52ba-43ab-9e53-f5f2c59ead58\\\"}\",\"firstOrderNo\":\"AS202308301000052\",\"id\":2099,\"innerSerial\":\"4b0a89fd-c893-42ed-814e-8fd9b37a4422\",\"message\":\"已放款\",\"orderNo\":\"AS202308301000052\",\"serial\":\"loan20230830173401\",\"status\":\"SUCCESS\",\"uid\":\"5dbc7d21-9281-412c-b07c-6e0bcd866234\",\"updatedAt\":1693393496000}";
                    return JSON.parseObject(str, LendOrderExt.class);
                });

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString()))
                .thenAnswer(e -> {
                    ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
                    channelBaseConfig.setAppId("1202");
                    channelBaseConfig.setEgressAlias("egress_api_dxm");
                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setChannelBaseConfig(channelBaseConfig);

                    CreditConfig creditConfig = new CreditConfig();
                    creditConfig.setFileDownloadNotify("/extrisk/distr/t/instCommonCallback");
                    channelConfig.setCreditConfig(creditConfig);
                    return channelConfig;
                });
    }

    @Test
    public void dealLendResult() {
        LendOrder lendOrder = JSON.parseObject("{\"amount\":200000,\"auditStatus\":\"audited\",\"bankCardNo\":\"6222023605477761764\",\"bankName\":\"工商银行\",\"channel\":\"DXM\",\"createdAt\":1693393249000,\"cuid\":\"test202308292033001\",\"id\":3179,\"lendDate\":1693324800000,\"lentTime\":1693393495000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202308301000052\",\"purpose\":\"9\",\"serial\":\"loan20230830173401\",\"stage\":12,\"uid\":\"5dbc7d21-9281-412c-b07c-6e0bcd866234\",\"updatedAt\":1693393496000}", LendOrder.class);
        dxmdLendResultService.notify(lendOrder);
    }
}