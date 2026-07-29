package cn.caijiajia.fundcore.service.standard.credit.check;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.PreLendInfoService;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.CreditBeforeCheckResult;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CREDIT_CHECK_STATUS;

/**
 * @author liuhai
 * @Date : 2023/2/20
 */
@Service
public class PreLendCheckService extends AbstractCreditBeforeCheckService{
    @Autowired
    private PreLendInfoService preLendInfoService;
    @Autowired
    private Configs configs;

    @Override
    public CreditBeforeCheckResult check(LendTransBo lendTransBo) {
        if (configs.getBankAssetidList().containsKey(CommonConstant.PRE_LEND_BEFORE_CHECK) && configs.getBankAssetidList().get(CommonConstant.PRE_LEND_BEFORE_CHECK).contains(lendTransBo.getBank())
            && preLendInfoService.getUserPreLendInfoByBizSerial(lendTransBo.getBizSerial()) == null) {
                // 根据策略，输出流程下一步状态
                Pair<String, String> creditCheckStatus = Pair.of(FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL.name());
                return buildCreditBeforeCheckResult(lendTransBo, getBizFlowStatus(), creditCheckStatus, "无成功的前置签约记录");
            }
            return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, null, null);
        }

    @Override
    public String getCheckItemName() {
        return CommonConstant.PRE_LEND_BEFORE_CHECK;
    }
}
