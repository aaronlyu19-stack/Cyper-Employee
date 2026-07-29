package cn.caijiajia.hbloandeal.service.function;

import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.BocConfigs;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.delegator.VcodeFeignClient;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.card.CardV2ManageService;
import cn.caijiajia.hbloandeal.service.card.defaultDebitCard.DefaultDebitCardService;
import cn.caijiajia.hbloandeal.service.magicquery.MagicQueryInvokeService;
import cn.caijiajia.loan.common.constants.ApiChannelEnum;
import cn.caijiajia.loanutil.bo.BankConfigBo;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/5/27 7:10 PM
 */
public class LPFunctionsTest extends BaseMockTest {
    @InjectMocks
    private LPFunctions lpFunctions;

    @Mock
    private Configs configs;

    @Mock
    private VcodeFeignClient vcodeDelegator;

    @Mock
    private LendEngineFeignClient lendEngineFeignClient;

    @Mock
    private MagicQueryInvokeService magicQueryInvokeService;

    @Mock
    private DefaultDebitCardService defaultDebitCardService;

    @Mock
    private CardV2ManageService cardV2ManageService;

    @Test
    public void getRepayAmountComponent() {
        lpFunctions.getRepayAmountComponent(null, null, null, null);
    }

    @Test
    public void getCurrentPlanNotInTimeMsg() {
        BocConfigs bocConfigs = new BocConfigs();
        bocConfigs.setCurrentPlanNotInTimeMsg("你好");
        HashMap<String, String> map = new HashMap<>();
        map.put("1", "1");
        bocConfigs.setCurrentPlanMsgByAssetId(map);
        when(configs.getBocConfigs()).thenReturn(bocConfigs);
        lpFunctions.getCurrentPlanNotInTimeMsg("1");
    }

    @Test
    public void getCurrentPlanNotInTimeMsgV2() {
        BocConfigs bocConfigs = new BocConfigs();
        bocConfigs.setCurrentPlanNotInTimeMsg("你好");
        when(configs.getBocConfigs()).thenReturn(bocConfigs);
        lpFunctions.getCurrentPlanNotInTimeMsg("1");
    }

    @Test
    public void verifyVcode() {
        when(vcodeDelegator.sendCode(new HashMap<>(8))).thenReturn(null);
        lpFunctions.verifyVcode("1", "2", "3");
    }

    @Test
    public void getLendChannelDesc() {
        lpFunctions.getLendChannelDesc(null);
    }

    @Test
    public void getLendChannelDescV2() {
        lpFunctions.getLendChannelDesc(HbloandealCommonConstant.CHANNEL_NAME_APP);
    }

    @Test
    public void getLendChannelDescV3() {
        lpFunctions.getLendChannelDesc("H5_APPLY");
    }

    @Test
    public void getLendChannelDescV4() {
        lpFunctions.getLendChannelDesc("CALLBOX");
    }

    @Test
    public void getLendChannelDescV5() {
        lpFunctions.getLendChannelDesc(ApiChannelEnum.RONG360.name());
    }

    @Test
    public void getActualAccType() {
        when(lendEngineFeignClient.getActualAccType(Mockito.any())).thenReturn("nihao");
        lpFunctions.getActualAccType("123", null, "yinahng", "abc");
    }

    @Test
    public void getProductId() {
        when(lendEngineFeignClient.getActualAccType(Mockito.any())).thenReturn("nihao");
        lpFunctions.getProductId(null, "light", "yinahng", "abc");
    }

    @Test
    public void getGroupId() {
        when(lendEngineFeignClient.getActualAccType(Mockito.any())).thenReturn("nihao");
        lpFunctions.getGroupId("yinahng", 6);
    }

    @Test
    public void getAvailableLimit() {
        when(lendEngineFeignClient.getActualAccType(Mockito.any())).thenReturn("nihao");
        lpFunctions.getAvailableLimit("123", null, "yinahng", "abc", false, "light");
    }

    @Test
    public void isCanRepaymentAny() {
        when(magicQueryInvokeService.isCanRepaymentAnyByMagic(Mockito.any(), Mockito.any())).thenReturn(true);
        lpFunctions.isCanRepaymentAny("12", "cash");
    }

    @Test
    public void getBankName() {
        BankConfigBo bankConfigBo = new BankConfigBo();
        ArrayList<BankConfigBo.BankBo> bankBos = new ArrayList<>();
        BankConfigBo.BankBo bankBo = new BankConfigBo.BankBo();
        bankBo.setName("zhongyuan");
        bankBos.add(bankBo);
        bankConfigBo.setBankList(bankBos);
        when(configs.getBankConfig()).thenReturn(bankConfigBo);
        lpFunctions.getBankName("zhongyuan");
    }

    @Test
    public void setDefaultCard() throws Exception {
        when(defaultDebitCardService.queryDefaultDebitCard(Mockito.any())).thenReturn(null);
        doNothing().when(cardV2ManageService).setDefaultCard(Mockito.any());
        lpFunctions.setDefaultCard("123", "msxf", "msxf", "123");
    }

    @Test
    public void toBizTypeList() {
        List<String> actualAccountTypes = new ArrayList<>();
        String aa = PayBusinessTypeEnum.TRAFFIC_TRANSFER.name();
        actualAccountTypes.add(aa);
        lpFunctions.toBizTypeList(actualAccountTypes);
    }

    @Test
    public void calcBizType() {
        lpFunctions.calcBizType(PayBusinessTypeEnum.TRAFFIC_TRANSFER.name());
    }

    @Test
    public void calcBizTypeV2() {
        lpFunctions.calcBizType(PayBusinessTypeEnum.TT_CASH.name());
    }

    @Test
    public void calcBizTypeV3() {
        lpFunctions.calcBizType(BizTypeCode.BALANCE_TRANSFER.name());
    }
}
