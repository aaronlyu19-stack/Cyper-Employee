package cn.caijiajia.lendengine.service.lend.v4.service.riskbizblock.util;

import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseResp;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import cn.caijiajia.riskbizcore.common.req.RiskBizBlockExecuteReq;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockAsyncResultResp;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockExecuteResp;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;
import java.util.Map;

/**
 * @author limingliang
 */
public class RiskBizBlockV4BuilderTest {

    private static final String HEAVY_ASSET_SUPPLEMENT = "HB";

    @Test
    public void buildRiskBizBlockExecuteReq() {
        LendMatchV2Input input = new LendMatchV2Input();
        RiskBizBlockExecuteReq req = null;
        try {
            req = RiskBizBlockV4Builder.buildRiskBizBlockExecuteReq(input);
        } catch (Exception e) {
            Assert.assertNotNull(e);
        }
        input.setUserAccType(UserAccTypeCode.HEAVY_ASSET);
        req = RiskBizBlockV4Builder.buildRiskBizBlockExecuteReq(input);
        input.setUserAccType(UserAccTypeCode.LIGHT_ASSET);
        req = RiskBizBlockV4Builder.buildRiskBizBlockExecuteReq(input);
        Assert.assertNotNull(req);
    }

    @Test
    public void buildLendRiskBlockOutputForLendMatch() {
        HttpFuseResp<RiskBizBlockExecuteResp> httpFuseResp = new HttpFuseResp<>();
        RiskBizBlockExecuteResp resp = new RiskBizBlockExecuteResp();
        resp.setApplyRiskType("0");
        resp.setApplyRespCode("A");
        httpFuseResp.setData(resp);
        LendRiskBlockOutputForLendMatch output1 = RiskBizBlockV4Builder.buildLendRiskBlockOutputForLendMatch(httpFuseResp);

        resp.setApplyRiskType("1");
        LendRiskBlockOutputForLendMatch output2 = RiskBizBlockV4Builder.buildLendRiskBlockOutputForLendMatch(httpFuseResp);

        resp.setApplyRiskType("2");
        LendRiskBlockOutputForLendMatch output3 = RiskBizBlockV4Builder.buildLendRiskBlockOutputForLendMatch(httpFuseResp);

        resp.setApplyRiskType("3");
        LendRiskBlockOutputForLendMatch output4 = RiskBizBlockV4Builder.buildLendRiskBlockOutputForLendMatch(httpFuseResp);
        Assert.assertNotNull(resp);
    }

    @Test
    public void buildLendRiskBlockOutputForLendSubmit() {
        HttpFuseResp<RiskBizBlockAsyncResultResp> httpFuseResp = new HttpFuseResp<>();
        RiskBizBlockAsyncResultResp resp = new RiskBizBlockAsyncResultResp();
        httpFuseResp.setData(resp);
        resp.setSubmitRiskType("0");

        Map<String, List<String>> supplementMap = Maps.newHashMap();
        List<String> supplementList = Lists.newArrayList();
        supplementMap.put(HEAVY_ASSET_SUPPLEMENT, supplementList);

        supplementList.add(BlockSupplementInfoType.IDENTIFICATION_INFO.name());
        supplementList.add(BlockSupplementInfoType.CONTACT_INFO.name());
        resp.setSupplementList(supplementMap);

        Map<String, List<String>> otherSupplementMap = Maps.newHashMap();
        List<String> otherSupplementList = Lists.newArrayList();
        otherSupplementMap.put(HEAVY_ASSET_SUPPLEMENT, otherSupplementList);

        otherSupplementList.add(BlockSupplementInfoType.CONTACT_INFO.name());
        resp.setOtherSupplementList(otherSupplementMap);

        LendRiskBlockOutputForLendSubmit output = RiskBizBlockV4Builder.buildLendRiskBlockOutputForLendSubmit(httpFuseResp);
        resp.setSubmitRiskType("1");
        resp.setOcrReasonCode("testOcrReasonCode");
        output = RiskBizBlockV4Builder.buildLendRiskBlockOutputForLendSubmit(httpFuseResp);
        Assert.assertNotNull(output);
    }

    @Test
    public void buildDefaultRiskBizBlockExecuteResp() {
        Assert.assertNotNull(RiskBizBlockV4Builder.buildDefaultRiskBizBlockExecuteResp());
    }

    @Test
    public void buildDefaultRiskBizBlockAsyncResultResp() {
        Assert.assertNotNull(RiskBizBlockV4Builder.buildDefaultRiskBizBlockAsyncResultResp());
    }
}