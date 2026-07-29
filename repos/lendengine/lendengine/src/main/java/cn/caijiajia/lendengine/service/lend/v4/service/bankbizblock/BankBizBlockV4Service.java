package cn.caijiajia.lendengine.service.lend.v4.service.bankbizblock;

import cn.caijiajia.bankgateway.common.req.SupplementItemsReq;
import cn.caijiajia.bankgateway.common.resp.SupplementItemsResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitorLendRouteV4;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.service.bankbizblock.util.BankBizBlockV4Builder;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.HttpFuseUtils;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseConfig;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author fuxiaofei
 */
@Slf4j
@Service
public class BankBizBlockV4Service {

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private ConfigFunctions configFunctions;

    public LendRiskBlockOutputForLendSubmit bankBizBlockForLendSubmit(LendApplyInput lendApplyInput) {
        if (lendApplyInput.getUserAccTypeCode() != UserAccTypeCode.LIGHT_ASSET) {
            return new LendRiskBlockOutputForLendSubmit();
        }
        try {
            return doBankBizBlockFoLendSubmit(lendApplyInput);
        } catch (Exception e) {
            LELog.warn(log, e, () -> "后置风险阻断及补件出现异常");
            return null;
        }
    }

    /**
     * 资方阻断信息处理
     *
     * @param lendApplyInput 借款提交信息
     * @return 资方阻断信息
     */
    public LendRiskBlockOutputForLendSubmit doBankBizBlockFoLendSubmit(LendApplyInput lendApplyInput) {
        LendRouteV4Config.BizBlock bankBizBlock = configFunctions.lendRouteV4Config().fetchBankBizBlock();
        LendRouteV4Config.BizBlock.LendSubmitForBlock lendSubmitForBankBlock = bankBizBlock.fetchLendSubmitForBlock();

        HttpFuseResp<SupplementItemsResp> resp = HttpFuseUtils.doPostWithFuse(
                () -> doFetchBankBizBlockAsyncResult(lendApplyInput),
                HttpFuseConfig.of(lendSubmitForBankBlock.getFusedTimeoutTime(), lendSubmitForBankBlock.getFused()),
                BankBizBlockV4Builder::buildDefaultBankBizBlockResultResp);

        LendRiskBlockOutputForLendSubmit lendBankBlockOutput = BankBizBlockV4Builder.buildLendBankBlockOutputForLendSubmit(resp);
        LeLogMonitorLendRouteV4.bankBlockForLendSubmit(lendBankBlockOutput, lendApplyInput);
        return lendBankBlockOutput;
    }

    /**
     * 通过资方接口获取资方阻断信息
     *
     * @param lendApplyInput 借款提交输入信息
     * @return 资方阻断信息
     */
    private SupplementItemsResp doFetchBankBizBlockAsyncResult(LendApplyInput lendApplyInput) {
        SupplementItemsReq req = new SupplementItemsReq();
        req.setUid(lendApplyInput.getUid());
        req.setBank(lendApplyInput.getAssetBank());
        SupplementItemsResp supplementItemsResp = bankGatewayProxyService.querySupplementItems(req);
        if (supplementItemsResp == null || StringUtils.isBlank(supplementItemsResp.getBlockType())) {
            LELog.warn(log, null, ErrorRspCode.BANK_BIZ_BLOCK_ASYNC_RESULT_EMPTY::getMsg);
            supplementItemsResp = BankBizBlockV4Builder.buildDefaultBankBizBlockResultResp();
        }
        return supplementItemsResp;
    }
}
