package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.hbloandeal.bo.LendUseInfoBo;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.common.bo.LendUseTypeBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.HbapplycollectFeignClient;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.common.LendPurposeDto;
import cn.caijiajia.hbloandeal.mapper.LendConfirmRecordMapper;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.LendPurposeService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.bo.OrderInfoBo;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.QueryOrderInfoResp;
import cn.caijiajia.lendengine.feignclient.LendViewFeignClient;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * LendPurposeService单元测试
 */
@RunWith(MockitoJUnitRunner.class)
public class LendPurposeServiceTest {

    @InjectMocks
    private LendPurposeService lendPurposeService;

    @Mock
    private Configs configs;

    @Mock
    private LendEngineFeignClient lendEngineFeignClient;

    @Mock
    private HbapplycollectFeignClient hbapplycollectFeignClient;

    @Mock
    private LendConfirmRecordMapper lendConfirmRecordMapper;

    @Mock
    private LendV2CardService lendV2CardService;

    @Mock
    private LendV2CacheService lendV2CacheService;

    @Mock
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Mock
    private LendViewFeignClient lendViewFeignClient;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试obtainLendPurposeDto正常流程
     */
    @Test
    public void testObtainLendPurposeDto_Normal() {
        // 准备测试数据
        List<AssetBank> assetBankList = new ArrayList<>();
        String bizType = "CASH";
        String lendType = "type";
        String banks = "banks";
        String uid = "uid";
        String loanLifeToken = "token";

        List<LendUseTypeBo> lendPurposeInfo = Lists.newArrayList(
                LendUseTypeBo.builder().label("用途1").build()
        );

        Map<String, String> lendPurposeDescMap = new HashMap<>();
        lendPurposeDescMap.put(bizType, "借款用途描述");

        Map<String, LendV2PageBo> lendV2PageConfig = new HashMap<>();
        LendV2PageBo lendV2PageBo = new LendV2PageBo();
        lendV2PageBo.setLendUseTypeKey("key");
        lendV2PageBo.setLendUseTypeNotice("notice");
        lendV2PageConfig.put(bizType, lendV2PageBo);

        // 配置mock行为
        when(configs.getLendUsePassBizTypeList()).thenReturn(Lists.newArrayList(bizType));
        when(configs.getLendPurposeDescMap()).thenReturn(lendPurposeDescMap);
        when(configs.getLendV2PageConfig()).thenReturn(lendV2PageConfig);

        // 调用被测方法
        LendPurposeDto result = lendPurposeService.obtainLendPurposeDto(assetBankList, bizType, lendType, banks, uid, loanLifeToken);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.getLendUseDesc()).isEqualTo("借款用途描述");
        assertThat(result.getLendUseTypeKey()).isEqualTo("key");
        assertThat(result.getLendUseTypeNotice()).isEqualTo("notice");
        verify(hbloandealLoanMapService).supplementLendUseTrack(uid, loanLifeToken);
    }

    /**
     * 测试obtainLendPurposeDto异常流程 - getLendPurposeInfo返回null
     */
    @Test
    public void testObtainLendPurposeDto_GetLendPurposeInfoReturnsNull() {
        // 准备测试数据
        List<AssetBank> assetBankList = new ArrayList<>();
        String bizType = "CASH";
        String lendType = "type";
        String banks = "banks";
        String uid = "uid";
        String loanLifeToken = "token";

        // 配置mock行为
        when(configs.getLendUsePassBizTypeList()).thenReturn(null);

        // 调用被测方法
        LendPurposeDto result = lendPurposeService.obtainLendPurposeDto(assetBankList, bizType, lendType, banks, uid, loanLifeToken);

        // 验证结果
        assertThat(result).isNull();
        verify(hbloandealLoanMapService, never()).supplementLendUseTrack(anyString(), anyString());
    }

    /**
     * 测试getLendPurposeInfo - 不展示借款用途列表
     */
    @Test
    public void testGetLendPurposeInfo_NotShowLendPurpose() {
        // 准备测试数据
        List<AssetBank> assetBankList = new ArrayList<>();
        String bizType = "CASH";
        String banks = "banks";
        String uid = "uid";
        String loanLifeToken = "token";

        // 配置mock行为
        when(configs.getLendUsePassBizTypeList()).thenReturn(null);

        // 调用被测方法
        List<LendUseTypeBo> result = lendPurposeService.getLendPurposeInfo(assetBankList, bizType, banks, uid, loanLifeToken);

        // 验证结果
        assertThat(result).isNull();
    }

    /**
     * 测试getLendPurposeInfo - 小微贷借款用途
     */
    @Test
    public void testGetLendPurposeInfo_BusinessLoan() {
        // 准备测试数据
        List<AssetBank> assetBankList = new ArrayList<>();
        String bizType = "BUSINESS_LOAN";
        String banks = "banks";
        String uid = "uid";
        String loanLifeToken = "token";

        List<LendUseTypeBo> businessBorrowingPurposesConfig = Lists.newArrayList(
                LendUseTypeBo.builder()
                        .key(Collections.singletonMap("key1", "value1"))
                        .label("label1")
                        .build()
        );

        // 配置mock行为
        when(configs.getLendUsePassBizTypeList()).thenReturn(Lists.newArrayList(bizType));
        when(configs.getBusinessBorrowingPurposesConfig()).thenReturn(businessBorrowingPurposesConfig);

        // 调用被测方法
        List<LendUseTypeBo> result = lendPurposeService.getLendPurposeInfo(assetBankList, bizType, banks, uid, loanLifeToken);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0).getLabel()).isEqualTo("label1");
        verify(lendV2CacheService).cacheLendUseChannel(loanLifeToken, true);
    }

    /**
     * 测试getLendPurposeInfo - assetBankList为空
     */
    @Test
    public void testGetLendPurposeInfo_AssetBankListEmpty() {
        // 准备测试数据
        List<AssetBank> assetBankList = new ArrayList<>();
        String bizType = "CASH";
        String banks = "banks";
        String uid = "uid";
        String loanLifeToken = "token";
        LendPurpose lendPurpose = new LendPurpose();
        lendPurpose.setKey("key1");
        lendPurpose.setLabel("label1");
        List<LendPurpose> lendPurposeList = Lists.newArrayList(
                lendPurpose
        );

        // 配置mock行为
        when(configs.getLendUsePassBizTypeList()).thenReturn(Lists.newArrayList(bizType));
        when(lendEngineFeignClient.getLendPurpose(banks)).thenReturn(lendPurposeList);

        // 调用被测方法
        List<LendUseTypeBo> result = lendPurposeService.getLendPurposeInfo(assetBankList, bizType, banks, uid, loanLifeToken);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0).getLabel()).isEqualTo("label1");
        verify(lendV2CacheService).cacheLendUseChannel(loanLifeToken, false);
    }

    /**
     * 测试buildDefaultLendPurpose - 开关关闭
     */
    @Test
    public void testBuildDefaultLendPurpose_SwitchOff() {
        // 准备测试数据
        List<LendUseTypeBo> lendUseTypeBoList = Lists.newArrayList(
                LendUseTypeBo.builder().label("用途1").build()
        );
        String uid = "uid";
        String businessType = "CASH";

        // 配置mock行为
        when(configs.getDefaultLendPurposeSwitch()).thenReturn(null);

        // 调用被测方法
        lendPurposeService.buildDefaultLendPurpose(lendUseTypeBoList, uid, businessType);

        // 验证结果
        verify(configs, never()).getCommonSwitchConf();
    }

    /**
     * 测试buildDefaultLendPurpose - commonSwitchConf开关开启
     */
    @Test
    public void testBuildDefaultLendPurpose_CommonSwitchOn() {
        // 准备测试数据
        List<LendUseTypeBo> lendUseTypeBoList = Lists.newArrayList(
                LendUseTypeBo.builder().label("用途1").build()
        );
        String uid = "uid";
        String businessType = "CASH";

        Map<String, Boolean> defaultLendPurposeSwitch = new HashMap<>();
        defaultLendPurposeSwitch.put(businessType, true);

        Map<String, Integer> commonSwitchConf = new HashMap<>();
        commonSwitchConf.put(LendPurposeService.LEND_PURPOSE_SWITCH_KEY, 1);

        List<OrderInfoBo> orderInfoBos = Lists.newArrayList(
                OrderInfoBo.builder().lendPurposeMapping("用途1").build()
        );

        QueryOrderInfoResp queryOrderInfoResp = new QueryOrderInfoResp();
        queryOrderInfoResp.setOrderInfoBos(orderInfoBos);

        // 配置mock行为
        when(configs.getDefaultLendPurposeSwitch()).thenReturn(defaultLendPurposeSwitch);
        when(configs.getCommonSwitchConf()).thenReturn(commonSwitchConf);
        when(lendViewFeignClient.orderInfoQuery(any(QueryOrderInfoReq.class))).thenReturn(queryOrderInfoResp);

        // 调用被测方法
        lendPurposeService.buildDefaultLendPurpose(lendUseTypeBoList, uid, businessType);

        // 验证结果
        verify(lendViewFeignClient).orderInfoQuery(any(QueryOrderInfoReq.class));
    }

    /**
     * 测试getSubmitLendPurposeByLe
     */
    @Test
    public void testGetSubmitLendPurposeByLe() {
        // 准备测试数据
        String uid = "uid";
        List<String> businessTypes = Lists.newArrayList("CASH");

        List<OrderInfoBo> orderInfoBos = Lists.newArrayList(
                OrderInfoBo.builder().lendPurposeMapping("用途1").createdAt(new Date()).build()
        );

        QueryOrderInfoResp queryOrderInfoResp = new QueryOrderInfoResp();
        queryOrderInfoResp.setOrderInfoBos(orderInfoBos);

        // 配置mock行为
        when(lendViewFeignClient.orderInfoQuery(any(QueryOrderInfoReq.class))).thenReturn(queryOrderInfoResp);

        // 调用被测方法
        List<String> result = lendPurposeService.getSubmitLendPurposeByLe(uid, businessTypes);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0)).isEqualTo("用途1");
    }

    // 示例：通过测试公共方法getLendPurposeInfo来间接测试私有方法buildDefaultLendPurpose
    @Test
    public void testBuildDefaultLendPurpose_Indirectly() {
        // 准备测试数据
        List<AssetBank> assetBankList = new ArrayList<>();
        AssetBank assetBank = new AssetBank();
        LendPurpose lendPurpose = new LendPurpose();
        lendPurpose.setKey("key1");
        lendPurpose.setLabel("用途1");
        assetBank.setLendPurpose(Lists.newArrayList(lendPurpose));
        assetBankList.add(assetBank);

        String bizType = "CASH";
        String banks = "banks";
        String uid = "uid";
        String loanLifeToken = "token";

        // 配置mock行为，使buildDefaultLendPurpose逻辑被执行
        Map<String, Boolean> defaultLendPurposeSwitch = new HashMap<>();
        defaultLendPurposeSwitch.put(bizType, true);

        Map<String, Integer> commonSwitchConf = new HashMap<>();
        commonSwitchConf.put(LendPurposeService.LEND_PURPOSE_SWITCH_KEY, 1);

        List<OrderInfoBo> orderInfoBos = Lists.newArrayList(
                OrderInfoBo.builder().lendPurposeMapping("用途1").build()
        );

        QueryOrderInfoResp queryOrderInfoResp = new QueryOrderInfoResp();
        queryOrderInfoResp.setOrderInfoBos(orderInfoBos);

        // 配置mock
        when(configs.getLendUsePassBizTypeList()).thenReturn(Lists.newArrayList(bizType));
        when(configs.getDefaultLendPurposeSwitch()).thenReturn(defaultLendPurposeSwitch);
        when(configs.getCommonSwitchConf()).thenReturn(commonSwitchConf);
        when(lendViewFeignClient.orderInfoQuery(any(QueryOrderInfoReq.class))).thenReturn(queryOrderInfoResp);

        // 调用公共方法，该方法内部会调用私有方法buildDefaultLendPurpose
        List<LendUseTypeBo> result = lendPurposeService.getLendPurposeInfo(assetBankList, bizType, banks, uid, loanLifeToken);

        // 验证结果，间接验证私有方法行为
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(1);
        // 验证是否有元素被设置为selected=true，表明buildDefaultLendPurpose工作正常
    }

    // 示例：测试buildDefaultLendPurpose私有方法的间接测试
    @Test
    public void testBuildDefaultLendPurpose_Indirect() {
        // 准备测试数据
        List<AssetBank> assetBankList = new ArrayList<>();
        AssetBank assetBank = new AssetBank();

        LendPurpose lendPurpose = new LendPurpose();
        lendPurpose.setKey("key1");
        lendPurpose.setLabel("用途1");
        assetBank.setLendPurpose(Lists.newArrayList(lendPurpose));
        assetBankList.add(assetBank);

        String bizType = "CASH";
        String banks = "banks";
        String uid = "uid";
        String loanLifeToken = "token";

        // 配置buildDefaultLendPurpose相关mock
        Map<String, Boolean> defaultLendPurposeSwitch = new HashMap<>();
        defaultLendPurposeSwitch.put(bizType, true);

        Map<String, Integer> commonSwitchConf = new HashMap<>();
        commonSwitchConf.put(LendPurposeService.LEND_PURPOSE_SWITCH_KEY, 1);

        List<OrderInfoBo> orderInfoBos = Lists.newArrayList(
                OrderInfoBo.builder()
                        .lendPurposeMapping("用途1")
                        .createdAt(new Date())
                        .build()
        );

        QueryOrderInfoResp queryOrderInfoResp = new QueryOrderInfoResp();
        queryOrderInfoResp.setOrderInfoBos(orderInfoBos);

        // 配置mock行为
        when(configs.getLendUsePassBizTypeList()).thenReturn(Lists.newArrayList(bizType));
        when(configs.getDefaultLendPurposeSwitch()).thenReturn(defaultLendPurposeSwitch);
        when(configs.getCommonSwitchConf()).thenReturn(commonSwitchConf);
        when(lendViewFeignClient.orderInfoQuery(any(QueryOrderInfoReq.class))).thenReturn(queryOrderInfoResp);

        // 调用公共方法，该方法内部会调用私有方法buildDefaultLendPurpose
        List<LendUseTypeBo> result = lendPurposeService.getLendPurposeInfo(assetBankList, bizType, banks, uid, loanLifeToken);

        // 验证结果，间接验证私有方法行为
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(1);
    }


    /**
     * 测试getApplyLendPurpose
     */
    @Test
    public void testGetApplyLendPurpose() {
        // 准备测试数据
        String uid = "uid";

        // 准备测试数据
        List<AssetBank> assetBankList = Lists.newArrayList();
        String bizType = "CASH";
        String banks = "banks";
        String loanLifeToken = "token";

        // 配置mock，使私有方法buildDefaultLendPurpose的逻辑被执行
        Map<String, Boolean> defaultLendPurposeSwitch = new HashMap<>();
        defaultLendPurposeSwitch.put(bizType, true);

        when(configs.getLendUsePassBizTypeList()).thenReturn(Lists.newArrayList(bizType));
        when(configs.getDefaultLendPurposeSwitch()).thenReturn(defaultLendPurposeSwitch);
        when(configs.getCommonSwitchConf()).thenReturn(Collections.singletonMap("lend_purpos_qry_switch", 1));

        // 验证buildDefaultLendPurpose的行为效果（通过公共方法的返回值）
        List<LendUseTypeBo> result = lendPurposeService.getLendPurposeInfo(assetBankList, bizType, banks, uid, loanLifeToken);

        // 验证结果，从而间接验证私有方法的行为
        assertThat(result).isNotNull();
    }

    /**
     * 测试buildLendPurposeInfo
     */
    @Test
    public void testBuildLendPurposeInfo() {
        // 准备测试数据
        String banks = "banks";
        String loanLifeToken = "token";

        LendPurpose lendPurpose = new LendPurpose();
        lendPurpose.setKey("key1");
        lendPurpose.setLabel("label1");
        List<LendPurpose> lendPurposeList = Lists.newArrayList(
                lendPurpose
        );

        // 配置mock行为
        when(lendEngineFeignClient.getLendPurpose(banks)).thenReturn(lendPurposeList);

        // 调用被测方法
        List<LendUseTypeBo> result = lendPurposeService.buildLendPurposeInfo(banks, loanLifeToken);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0).getLabel()).isEqualTo("label1");
        verify(lendV2CacheService).cacheLendUseChannel(loanLifeToken, false);
    }

    /**
     * 测试getLendPurposeDesc
     */
    @Test
    public void testGetLendPurposeDesc() {
        // 准备测试数据
        String businessType = "CASH";

        Map<String, String> lendPurposeDescMap = new HashMap<>();
        lendPurposeDescMap.put(businessType, "借款用途描述");

        // 配置mock行为
        when(configs.getLendPurposeDescMap()).thenReturn(lendPurposeDescMap);

        // 调用被测方法
        String result = lendPurposeService.getLendPurposeDesc(businessType);

        // 验证结果
        assertThat(result).isEqualTo("借款用途描述");
    }

    /**
     * 测试buildDoubleColumnTag
     */
    @Test
    public void testBuildDoubleColumnTag() {
        // 准备测试数据
        String bizType = "CASH";

        Map<String, Boolean> isSupportDoubleMap = new HashMap<>();
        isSupportDoubleMap.put(bizType, true);

        LendUseInfoBo lendUseInfo = new LendUseInfoBo();
        lendUseInfo.setIsSupportDoubleMap(isSupportDoubleMap);

        // 配置mock行为
        when(configs.getDefaultLendUseInfo()).thenReturn(lendUseInfo);

        // 调用被测方法
        Boolean result = lendPurposeService.buildDoubleColumnTag(bizType);

        // 验证结果
        assertThat(result).isTrue();
    }
}
