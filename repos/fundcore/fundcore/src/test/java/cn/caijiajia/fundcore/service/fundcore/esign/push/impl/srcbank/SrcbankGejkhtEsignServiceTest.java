package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.srcbank;

import cn.caijiajia.bankgateway.common.bo.GetLoanUseResp;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.mapper.StageOrderExtendInfoMapper;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.DefaultObtainEsignParams;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * @author 胡彪
 * @date 2020-07-29
 */
public class SrcbankGejkhtEsignServiceTest extends BaseMockTest {

    @InjectMocks
    private SrcbankGejkhtEsignService srcbankGejkhtEsignService;
    @Mock
    private ObtainUserInfoService obtainUserInfoService;
    @Mock
    private ConfigurationService configurationService;
    @Mock
    private DefaultObtainEsignParams defaultObtainEsignParams;
    @Mock
    private CommonConfigs commonConfigs;
    @Mock
    private StageOrderExtendInfoMapper stageOrderExtendInfoMapper;


    @Test
    public void testBefore28() {

        String loanUsers = "{\"SRCBANK\": [\n" +
                "    {\n" +
                "      \"key\": \"1\",\n" +
                "      \"label\": \"装修\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"key\": \"2\",\n" +
                "      \"label\": \"婚庆\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"key\": \"3\",\n" +
                "      \"label\": \"旅游\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"key\": \"4\",\n" +
                "      \"label\": \"教育\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"key\": \"5\",\n" +
                "      \"label\": \"租房\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"key\": \"6\",\n" +
                "      \"label\": \"汽车周边\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"key\": \"7\",\n" +
                "      \"label\": \"电子数码产品\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"key\": \"8\",\n" +
                "      \"label\": \"医疗\"\n" +
                "    }\n" +
                "  ]}";

        Mockito.doReturn(UserApplyInfoResp.builder().build()).when(obtainUserInfoService).getUserInfo(Mockito.anyString());
        when(configurationService.getInterestRate(anyString(), anyString())).thenReturn("0.13");
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFundInterestRate(new BigDecimal("0.12"));
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(defaultObtainEsignParams.getLprRate()).thenReturn(new BigDecimal("0.13"));

        when(commonConfigs.getOrderExtendSupport()).thenReturn(Arrays.asList(BankEnum.SRCBANK.name()));
        StageOrderExtendInfo stageOrderExtendInfo = new StageOrderExtendInfo();
        stageOrderExtendInfo.setBaseRate("0.3");
        when(stageOrderExtendInfoMapper.getLprStageOrderExtendInfo(any())).thenReturn(stageOrderExtendInfo);


        Mockito.doReturn(JSON.parseObject(loanUsers, new TypeReference<Map<String, List<GetLoanUseResp>>>() {
        })).when(configs).getLoanUseConfig();
        LendForm lendForm = LendForm.builder().totalStage(6).amount(100).build();
        lendForm.setBank("SRCBANK");
        lendForm.setUid("1");
        lendForm.setAssetId("SRCBNAK");
        lendForm.setStageOrderNo("CH1111");
        LendTransBo lendTransBo = LendTransBo.builder()
                .bizSupport(BizSupportEnum.CREDIT)
                .lendForm(lendForm)
                .bank("SRCBANK")
                .lendProcess(LendProcessParam.builder().lendApplyTime(DateFormatUtil.parse("yyyyMMdd", "20200722")).lendResult(QuotaHandleResult.builder().contractNo("123").build()).build())
                .build();

        EsignConfig.BankEsignInfo info = new EsignConfig.BankEsignInfo();

        Map<String, Object> map = srcbankGejkhtEsignService.buildEsignParam(lendTransBo);
        Mockito.verify(configs, Mockito.times(1)).getLoanUseConfig();
        Mockito.verify(obtainUserInfoService, Mockito.times(1)).getUserInfo(Mockito.anyString());
        Assert.assertEquals(map.get("repaymentDay"), "22");
        Assert.assertEquals(map.get("loanUse"), "其他");

    }

}
