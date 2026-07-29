package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.RepayResultHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 标准流程-还款失败
 *
 * @author liuchenglong
 * @date 2021/12/30 下午2:57
 */
@Slf4j
@Service
public class FundStandardRepayFailProcess extends AbstractStandardFundFlowControlProcess<RepayTransBo> {

    @Autowired
    private RepayResultHandlerFactory repayResultHandlerFactory;

    @Autowired
    private CreditInfoService creditInfoService;

    @Resource
    private AccountLimitQueryService accountLimitQueryService;

    @Resource
    private FundConfigService fundConfigService;

    private static final String FUND_STANDARD_REPAY_FAIL_PROCESS_ERROR = "还款失败处理异常";

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.REPAY, FundTransFLowStatusEnum.DONE);
    }


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            // 纪录还款日志
            repayResultHandlerFactory.getRepayResultService(repayTransBo).recordRepayLog(processContext, repayTransBo);
            // 还款失败若为轻资产资方，查询资方额度汇总信息查询接口，更新授信额度信息，有更新则通知额度系统
            lightAssetSyncFundAccountInfoAndNoticeRiskEngineCreditChange(repayTransBo.getUid(), repayTransBo.getBank(), repayTransBo.getAssetId());
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn(FUND_STANDARD_REPAY_FAIL_PROCESS_ERROR, e);
            return createPausedProcessResult(FUND_STANDARD_REPAY_FAIL_PROCESS_ERROR);
        }
    }

    /**
     * 轻资产资方，查询资方额度汇总信息查询接口，更新授信信息，通知额度系统
     * @param uid 用户id
     * @param bank 资方code
     * @param assetId 资金包id
     */
    private void lightAssetSyncFundAccountInfoAndNoticeRiskEngineCreditChange(String uid, String bank, String assetId){
        try {
            if (!fundConfigService.ifLightAsset(bank)) {
                return;
            }
            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                    .uid(uid).bank(bank)
                    .assetId(assetId).build());
            // 查询资方额度汇总信息查询接口，更新授信信息，通知额度系统
            AccountInfoResp accountInfo = accountLimitQueryService.getAccountInfo(creditInfo);
            log.info("FundStandardRepayFailProcess调用资方查询额度汇总信息接口，结果为：{}", JSON.toJSONString(accountInfo));
        } catch (Exception e) {
            log.warn("FundStandardRepayFailProcess通知额度系统更新额度数据异常，uid：{}，bank：{}，assetId：{}", uid, bank, assetId, e);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
