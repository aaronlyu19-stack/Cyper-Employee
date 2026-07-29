package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.applycenter.common.resp.ApplySubmitRecordResp;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.credit.CreditApplyResultService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.degradation.impl.ApiDegradationServiceImpl;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2024/11/18 13:39
 */
public class HeavyAssetCreditResultSyncJobTest {

    @InjectMocks
    private HeavyAssetCreditResultSyncJob heavyAssetCreditResultSyncJob;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ApplycenterFeignClient applycenterFeignClient;
    @Spy
    private BusinessTypeBindUtil businessTypeBindUtil;
    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;
    @Mock
    private BizFlowExeService bizFlowExeService;
    @Mock
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private ICreditResultService creditResultService;
    @Mock
    private ApiDegradationServiceImpl apiDegradationService;
    @Mock
    private BizFlowClient bizFlowClient;
    @Mock
    private CreditApplyResultService creditApplyResultNotify;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(creditAccountFeignClient.listLimitsV1(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<GetLimitResp> getLimitRespList = Lists.newArrayList();
                    getLimitRespList.add(new GetLimitResp());
                    return getLimitRespList;
                });

        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByUidLatest(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApplyLog userApplyLog = new UserApplyLog();
                    return userApplyLog;
                });
    }

    @Test
    public void execute() {
        Mockito.when(applycenterFeignClient.getApplySubmitRecord(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ApplySubmitRecordResp applySubmitRecordResp = new ApplySubmitRecordResp();
                    applySubmitRecordResp.setAuditStatus(CreditStatusEnum.ACCEPTED.name());
                    return applySubmitRecordResp;
                });
        Mockito.when(userApplyWrapMapper.queryAuditingUserApplys(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApply> userApplyList = Lists.newArrayList();
                    UserApply userApply = new UserApply();
                    userApply.setChannel("YQG");
                    userApply.setLawid("11111");
                    userApply.setStatus(CreditStatusEnum.AUDITING.name());
                    userApplyList.add(userApply);
                    return userApplyList;
                });
        heavyAssetCreditResultSyncJob.execute("{\"startTimeInterval\":7200,\"endTimeInterval\":5,\"lawIds\":[\"a8cad8eb-49e0-4060-aac1-943c458ad518\"]}");

        Mockito.when(applycenterFeignClient.getApplySubmitRecord(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ApplySubmitRecordResp applySubmitRecordResp = new ApplySubmitRecordResp();
                    applySubmitRecordResp.setAuditStatus(CreditStatusEnum.DENIED.name());
                    return applySubmitRecordResp;
                });
        Mockito.when(userApplyWrapMapper.queryAuditingUserApplys(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApply> userApplyList = Lists.newArrayList();
                    UserApply userApply = new UserApply();
                    userApply.setChannel("YQG");
                    userApply.setLawid("11111");
                    userApply.setStatus(CreditStatusEnum.AUDITING.name());
                    userApplyList.add(userApply);
                    return userApplyList;
                });
        heavyAssetCreditResultSyncJob.execute("{\"startTimeInterval\":7200,\"endTimeInterval\":5,\"lawIds\":[\"a8cad8eb-49e0-4060-aac1-943c458ad518\"]}");

        Mockito.when(applycenterFeignClient.getApplySubmitRecord(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ApplySubmitRecordResp applySubmitRecordResp = new ApplySubmitRecordResp();
                    applySubmitRecordResp.setAuditStatus(CreditStatusEnum.ACCEPTED.name());
                    return applySubmitRecordResp;
                });
        Mockito.when(userApplyWrapMapper.queryAuditingUserApplys(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApply> userApplyList = Lists.newArrayList();
                    UserApply userApply = new UserApply();
                    userApply.setChannel("YQG");
                    userApply.setLawid("11111");
                    userApply.setStatus(CreditStatusEnum.AUDITING.name());
                    userApplyList.add(userApply);
                    return userApplyList;
                })
                .thenAnswer(invocationOnMock -> {
                    return Lists.newArrayList();
                });
        heavyAssetCreditResultSyncJob.execute("{\"startTimeInterval\":7200,\"endTimeInterval\":5}");

        Mockito.when(applycenterFeignClient.getApplySubmitRecord(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ApplySubmitRecordResp applySubmitRecordResp = new ApplySubmitRecordResp();
                    applySubmitRecordResp.setAuditStatus(CreditStatusEnum.DENIED.name());
                    return applySubmitRecordResp;
                });
        Mockito.when(userApplyWrapMapper.queryAuditingUserApplys(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApply> userApplyList = Lists.newArrayList();
                    UserApply userApply = new UserApply();
                    userApply.setChannel("YQG");
                    userApply.setLawid("11111");
                    userApply.setStatus(CreditStatusEnum.AUDITING.name());
                    userApplyList.add(userApply);
                    return userApplyList;
                })
                .thenAnswer(invocationOnMock -> {
                    return Lists.newArrayList();
                });
        heavyAssetCreditResultSyncJob.execute("{\"startTimeInterval\":7200,\"endTimeInterval\":5}");

    }

    @Test
    public void testNoLimit(){
        Mockito.when(creditAccountFeignClient.listLimitsV1(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return Lists.newArrayList();
                });
        Mockito.when(applycenterFeignClient.getApplySubmitRecord(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ApplySubmitRecordResp applySubmitRecordResp = new ApplySubmitRecordResp();
                    applySubmitRecordResp.setAuditStatus(CreditStatusEnum.ACCEPTED.name());
                    return applySubmitRecordResp;
                });
        Mockito.when(userApplyWrapMapper.queryAuditingUserApplys(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApply> userApplyList = Lists.newArrayList();
                    UserApply userApply = new UserApply();
                    userApply.setChannel("YQG");
                    userApply.setLawid("11111");
                    userApply.setStatus(CreditStatusEnum.AUDITING.name());
                    userApplyList.add(userApply);
                    return userApplyList;
                });
        heavyAssetCreditResultSyncJob.execute("{\"startTimeInterval\":7200,\"endTimeInterval\":5,\"lawIds\":[\"a8cad8eb-49e0-4060-aac1-943c458ad518\"]}");
    }

    @Test
    public void testBizFlow(){
        Mockito.when(applycenterFeignClient.getApplySubmitRecord(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ApplySubmitRecordResp applySubmitRecordResp = new ApplySubmitRecordResp();
                    applySubmitRecordResp.setAuditStatus(CreditStatusEnum.ACCEPTED.name());
                    return applySubmitRecordResp;
                });
        Mockito.when(bfFlowInfoMapper.selectByExample(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<BfFlowInfo> bfFlowInfos = Lists.newArrayList();
                    bfFlowInfos.add(new BfFlowInfo());
                    return bfFlowInfos;
                });
        Mockito.when(userApplyWrapMapper.queryAuditingUserApplys(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApply> userApplyList = Lists.newArrayList();
                    UserApply userApply = new UserApply();
                    userApply.setChannel("YQG");
                    userApply.setLawid("11111");
                    userApply.setStatus(CreditStatusEnum.AUDITING.name());
                    userApplyList.add(userApply);
                    return userApplyList;
                });

        heavyAssetCreditResultSyncJob.execute("{\"startTimeInterval\":7200,\"endTimeInterval\":5,\"lawIds\":[\"a8cad8eb-49e0-4060-aac1-943c458ad518\"]}");
    }

    @Test
    public void testOldChannel(){
        Mockito.when(applycenterFeignClient.getApplySubmitRecord(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ApplySubmitRecordResp applySubmitRecordResp = new ApplySubmitRecordResp();
                    applySubmitRecordResp.setAuditStatus(CreditStatusEnum.ACCEPTED.name());
                    return applySubmitRecordResp;
                });

        Mockito.when(bfFlowInfoMapper.selectByExample(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<BfFlowInfo> bfFlowInfos = Lists.newArrayList();
                    bfFlowInfos.add(new BfFlowInfo());
                    return bfFlowInfos;
                });

        Mockito.when(userApplyWrapMapper.queryAuditingUserApplys(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApply> userApplyList = Lists.newArrayList();
                    UserApply userApply = new UserApply();
                    userApply.setChannel("JDJQ");
                    userApply.setLawid("11111");
                    userApply.setStatus(CreditStatusEnum.AUDITING.name());
                    userApplyList.add(userApply);
                    return userApplyList;
                });

        heavyAssetCreditResultSyncJob.execute("{\"startTimeInterval\":7200,\"endTimeInterval\":5,\"lawIds\":[\"a8cad8eb-49e0-4060-aac1-943c458ad518\"]}");
    }
}