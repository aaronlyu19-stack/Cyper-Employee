package cn.caijiajia.lendengine.service.lend.v4.service.riskbizblock;

import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitorLendRouteV4;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.service.riskbizblock.util.RiskBizBlockV4Builder;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.HttpFuseUtils;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseConfig;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseResp;
import cn.caijiajia.riskbizcore.common.req.RiskBizBlockExecuteReq;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockAsyncResultResp;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockExecuteResp;
import cn.caijiajia.riskbizcore.feignclient.RiskBizBlockFeignClient;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class RiskBizBlockV4Service {

    @Autowired
    private RiskBizBlockFeignClient riskBizBlockFeignClient;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private LoanMapService loanMapService;

    public LendRiskBlockOutputForLendMatch riskBizBlockForLendMatchV2(LendMatchV2Input lendMatchV2Input, LendRouteV4Config lendRouteV4Config) {
        RiskBizBlockExecuteReq req = RiskBizBlockV4Builder.buildRiskBizBlockExecuteReq(lendMatchV2Input);
        LendRouteV4Config.BizBlock.LendMatchForBlock lendMatchForRiskBlock = lendRouteV4Config.getRiskBizBlock().getLendMatch();
        HttpFuseResp<RiskBizBlockExecuteResp> resp;
        if (AssetTypeEnum.HEAVY.equals(lendMatchV2Input.getAssetType())) {
            resp = loanMapService.heavyRiskBlock(() -> HttpFuseUtils.doPostWithFuse(
                    () -> riskBizBlockFeignClient.riskBizBlockExecute(req),
                    HttpFuseConfig.of(lendMatchForRiskBlock.getFusedTimeoutTime(), lendMatchForRiskBlock.getFused()),
                    RiskBizBlockV4Builder::buildDefaultRiskBizBlockExecuteResp), lendMatchV2Input.getUid(), lendMatchV2Input.getBizSerial());
        } else if (AssetTypeEnum.LIGHT.equals(lendMatchV2Input.getAssetType())) {
            resp = loanMapService.lightRiskBlock(() -> HttpFuseUtils.doPostWithFuse(
                    () -> riskBizBlockFeignClient.riskBizBlockExecute(req),
                    HttpFuseConfig.of(lendMatchForRiskBlock.getFusedTimeoutTime(), lendMatchForRiskBlock.getFused()),
                    RiskBizBlockV4Builder::buildDefaultRiskBizBlockExecuteResp), lendMatchV2Input.getUid(), lendMatchV2Input.getBizSerial());
        } else {
            resp = HttpFuseUtils.doPostWithFuse(
                    () -> riskBizBlockFeignClient.riskBizBlockExecute(req),
                    HttpFuseConfig.of(lendMatchForRiskBlock.getFusedTimeoutTime(), lendMatchForRiskBlock.getFused()),
                    RiskBizBlockV4Builder::buildDefaultRiskBizBlockExecuteResp);
        }

        return RiskBizBlockV4Builder.buildLendRiskBlockOutputForLendMatch(resp);

    }

    public LendRiskBlockOutputForLendSubmit riskBizBlockForLendSubmit(LendApplyInput lendApplyInput) {
        try {
            return doRiskBizBlockForLendSubmit(lendApplyInput);
        } catch (Exception e) {
            LELog.warn(log, e, () -> "后置风险阻断及补件出现异常");
            return null;
        }
    }

    public LendRiskBlockOutputForLendSubmit doRiskBizBlockForLendSubmit(LendApplyInput lendApplyInput) {

        if (lendApplyInput.getBizType().isApiAsset() || LendTypeCode.isPreLoan(lendApplyInput.getLendType())) {
            return null;
        }

        LendRouteV4Config.BizBlock riskBizBlock = configFunctions.lendRouteV4Config().fetchRiskBizBlock();
        LendRouteV4Config.BizBlock.LendSubmitForBlock lendSubmitForRiskBlock = riskBizBlock.fetchLendSubmitForBlock();

        HttpFuseResp<RiskBizBlockAsyncResultResp> resp = HttpFuseUtils.doPostWithFuse(
                () -> doFetchRiskBizBlockAsyncResult(lendApplyInput),
                HttpFuseConfig.of(lendSubmitForRiskBlock.getFusedTimeoutTime(), lendSubmitForRiskBlock.getFused()),
                RiskBizBlockV4Builder::buildDefaultRiskBizBlockAsyncResultResp);

        LendRiskBlockOutputForLendSubmit lendRiskBlockOutput = RiskBizBlockV4Builder.buildLendRiskBlockOutputForLendSubmit(resp);
        LeLogMonitorLendRouteV4.riskBlockForLendSubmit(lendRiskBlockOutput, lendApplyInput);
        return lendRiskBlockOutput;
    }

    private RiskBizBlockAsyncResultResp doFetchRiskBizBlockAsyncResult(LendApplyInput lendApplyInput) {
        RiskBizBlockAsyncResultResp riskBizBlockAsyncResultResp = riskBizBlockFeignClient.riskBizBlockAsyncResult(lendApplyInput.getUid(), lendApplyInput.getBizSerial());
        if (riskBizBlockAsyncResultResp == null || StringUtils.isBlank(riskBizBlockAsyncResultResp.getSubmitRiskType())) {
            LELog.warn(log, null, ErrorRspCode.RISK_BIZ_BLOCK_ASYNC_RESULT_EMPTY::getMsg);
            riskBizBlockAsyncResultResp = new RiskBizBlockAsyncResultResp();
            riskBizBlockAsyncResultResp.setSubmitRiskType("0");
        }
        return riskBizBlockAsyncResultResp;
    }
}
