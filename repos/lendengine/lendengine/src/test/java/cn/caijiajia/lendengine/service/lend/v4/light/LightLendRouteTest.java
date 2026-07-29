package cn.caijiajia.lendengine.service.lend.v4.light;

import cn.caijiajia.lendengine.base.BaseTest;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.constant.RepayPlanWay;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.service.lend.ILendService;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyResult;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteService;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.dto.output.LendMatchV2Output;
import cn.caijiajia.lendengine.service.lend.v4.light.builder.LightLendRouteReqBuilder;
import cn.caijiajia.lendengine.service.lend.v4.service.LendMatchV2Service;
import cn.caijiajia.lendengine.service.trial.ITrialService;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.IDUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSON;
import org.apache.commons.configuration2.builder.fluent.INIBuilderParameters;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

/**
 * @Description 轻资产路由测试
 * @Author houjun
 * @Date 2022/4/10 13:50
 */
@Ignore
public class LightLendRouteTest extends BaseTest {

    @Autowired
    private LightLendRouteService lightLendRouteService;

    @Autowired
    private LendMatchV2Service lendMatchV2Service;

    @Autowired
    private ITrialService trialService;

    @Autowired
    private ILendService lendService;

    @Before
    public void setUp() {

    }


    @Test
    public void lightLendRoute() {
        LendRouteV3Resp lendRouteV3Resp = lightLendRouteService.lendRoute(LightLendRouteReqBuilder.defaultBuilder());
        System.out.println(JSON.toJSONString(lendRouteV3Resp));
    }

    @Test
    public void lendMatch() {
        LendMatchV2Input input = new LendMatchV2Input();
        input.setUid(LightLendRouteReqBuilder.DEFAULT_UID);
        input.setLendType(LendTypeCode.LOAN);
        input.setLendSource(LendSourceCode.APP.name());
        input.setBizType(BizTypeCode.CASH);
        input.setBizSerial(IDUtils.genId());
        input.setAssetType(AssetTypeEnum.LIGHT);
        input.setUserAccType(UserAccTypeCode.LIGHT_ASSET);
        input.setAccountType("TT_CASH");

        LendMatchV2Output output = lendMatchV2Service.lendMatchV2(input);
        System.out.println(JSON.toJSONString(output));
    }

    @Test
    public void lendScheme() {

        TrialInput trialInput = new TrialInput();
        trialInput.setUid(LightLendRouteReqBuilder.DEFAULT_UID);
        trialInput.setAssetBank("PSBCXJ");
        trialInput.setAssetProductId("PSBCXJ");
        trialInput.setLendSource(LendSourceCode.APP.name());
        trialInput.setLendType(LendTypeCode.LIGHT_PRELOAN);
        trialInput.setBizType(BizTypeCode.CASH);
        trialInput.setFeeRate(BigDecimal.valueOf(0.2345));
        trialInput.setRepayPlanWay(RepayPlanWay.SELF);
        trialInput.setStage(6);
        trialInput.setLendAmount(600000);
        TrialOutput output = trialService.trial(trialInput);
        System.out.println(JSON.toJSONString(output));
    }

    @Test
    public void lendSubmit() {
        LendApplyInput input = LendApplyInput.builder()
                .lendCardId("991d37b6-282f-4862-837b-a719fbcc4c8e")
                .assetBank("PSBCXJ")
                .assetProductId("PSBCXJ")
                .lendAmount(600000)
                .stage(6)
                .uid(LightLendRouteReqBuilder.DEFAULT_UID)
                .bizType(BizTypeCode.CASH)
                .lendSource(LendSourceCode.APP.name())
                .lendAccountType("BT")
                .repayCardId("991d37b6-282f-4862-837b-a719fbcc4c8e")
                .lendType(LendTypeCode.LIGHT_PRELOAN)
                .bizSerial(IDUtils.genId())
                .productCd(null)
                .build();
        LendApplyResult lendApplyResult = lendService.submitLendApply(input);
        System.out.println(JSON.toJSONString(lendApplyResult));
    }

}
