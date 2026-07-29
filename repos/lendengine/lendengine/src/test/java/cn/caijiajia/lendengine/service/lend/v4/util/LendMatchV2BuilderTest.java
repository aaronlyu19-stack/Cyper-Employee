package cn.caijiajia.lendengine.service.lend.v4.util;

import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.dto.output.LendMatchV2Output;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Resp;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class LendMatchV2BuilderTest {

    @Test
    public void assembleForBusinessExecutionItem() {
        LendRiskBlockOutputForLendMatch lendRiskBlockOutputForLendMatch = new LendRiskBlockOutputForLendMatch();
        LendMatchV2Builder.assembleForBusinessExecutionItem(lendRiskBlockOutputForLendMatch);
        Assert.assertFalse(lendRiskBlockOutputForLendMatch.fetchExecutionItemV2List().isEmpty());
    }

    @Test
    public void assembleLendMatchV2Resp() {
        LendMatchV2Resp lendMatchV2Resp = new LendMatchV2Resp();
        LendMatchV2Output output = new LendMatchV2Output();
        LendMatchV2Builder.assembleLendMatchV2Resp(lendMatchV2Resp, output);
        output.setLendRiskBlockOutput(new LendRiskBlockOutputForLendMatch());
        LendMatchV2Builder.assembleLendMatchV2Resp(lendMatchV2Resp, output);
        Assert.assertEquals(LendRiskBlockType.PASS.name(), lendMatchV2Resp.getLendRiskBlockResp().getRiskBlockType());
    }

    @Test
    public void assembleLendMatchV2Output() {
        LendMatchV2Output output = new LendMatchV2Output();
        CustomerStrategyV4Resp strategyV2Resp = new CustomerStrategyV4Resp();
        LendMatchV2Builder.assembleLendMatchV2Output(output, strategyV2Resp, LendSourceCode.APP.name(), BizTypeCode.BALANCE_TRANSFER, 10000);
        RepayTypeBoV3 repayTypeBoV3 = RepayTypeBoV3.builder()
                .priority(1)
                .build();
        strategyV2Resp.setRepayTypeList(Lists.newArrayList(repayTypeBoV3));
        repayTypeBoV3.setStageBoV3List(Lists.newArrayList());
        LendMatchV2Builder.assembleLendMatchV2Output(output, strategyV2Resp, LendSourceCode.APP.name(), BizTypeCode.BALANCE_TRANSFER, 10000);
        StageBoV3 stageBoV3 = StageBoV3.builder()
                .priority(1)
                .build();
        repayTypeBoV3.setStageBoV3List(Lists.newArrayList(stageBoV3));
        LendMatchV2Builder.assembleLendMatchV2Output(output, strategyV2Resp, LendSourceCode.APP.name(), BizTypeCode.BALANCE_TRANSFER, 10000);
        Assert.assertTrue(repayTypeBoV3.isDefaultRepay());

        LendMatchV2Input input = new LendMatchV2Input();
        input.setBizType(BizTypeCode.BALANCE_TRANSFER);
        input.setAssetType(AssetTypeEnum.HEAVY);
        input.setLendSource(LendSourceCode.APP.name());
        LendMatchV2Builder.buildLendRouteV3Req(input, output);

        repayTypeBoV3.setDefaultRepay(false);
        stageBoV3.setDefaultStage(false);
        LendMatchV2Builder.buildLendRouteV3Req(input, output);

        stageBoV3.setEnable(false);
        try {
            LendMatchV2Builder.buildLendRouteV3Req(input, output);
        } catch (Exception e) {
            // 忽略异常
        }
        repayTypeBoV3.setStageBoV3List(Lists.newArrayList());
        try {
            LendMatchV2Builder.buildLendRouteV3Req(input, output);
        } catch (Exception e) {
            // 忽略异常
        }
        repayTypeBoV3.setStageBoV3List(Lists.newArrayList(stageBoV3));
        repayTypeBoV3.setEnable(false);
        try {
            LendMatchV2Builder.buildLendRouteV3Req(input, output);
        } catch (Exception e) {
            // 忽略异常
        }
    }

    @Test
    public void buildCustomerStrategyV2Req() {
        Assert.assertNotNull(LendMatchV2Builder.buildCustomerStrategyV2Req(new LendMatchV2Input(), null, null));
    }

    @Test
    public void calcDefaultRouteAmount() {
        Assert.assertEquals(Integer.valueOf(10000), LendMatchV2Builder.calcDefaultRouteAmount(10000));
        Assert.assertEquals(Integer.valueOf(10000), LendMatchV2Builder.calcDefaultRouteAmount(19900));
        Assert.assertEquals(Integer.valueOf(180000), LendMatchV2Builder.calcDefaultRouteAmount(189000));
        Assert.assertEquals(Integer.valueOf(180000), LendMatchV2Builder.calcDefaultRouteAmount(189345));
        Assert.assertEquals(null, LendMatchV2Builder.calcDefaultRouteAmount(null));
    }
}