package cn.caijiajia.fundcore.service.standard.adapter;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.fundcore.credit.availablelimit.ICreditLimitService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import static cn.caijiajia.fundcore.constant.CommonConstant.CREDIT_LIMIT_REFRESH_AFTER_LEND;

/**
 * @author liuchenglong
 * @date 2025/01/16 下午6:55
 */
@Service
public class NcxwdbankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private List<ICreditLimitService> creditAvailableLimitServices;

    @Autowired
    private Configs configs;

    /**
     * 放款成功刷新额度和有效期
     * @param context
     */
    @Override
    public void doAfterLendFinish(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        boolean willRefreshAfterCredit = configs.getBankAssetidList().containsKey(CREDIT_LIMIT_REFRESH_AFTER_LEND)
                && configs.getBankAssetidList().get(CREDIT_LIMIT_REFRESH_AFTER_LEND).contains(lendTransBo.getBank());
        if (willRefreshAfterCredit) {
            // 放款后是否更新额度
            availableLimitRefresh(lendTransBo.getBank(),lendTransBo.getUid(), BigDecimal.ZERO,lendTransBo.getAssetId());
        }
    }

    /**
     * 指定资方
     *
     * @return bank
     */
    @Override
    public String getBank() {
        return BankEnum.NCXWDBANK.name();
    }

    /**
     * 更新授信表额度信息和有效期
     *
     * @param bank 资方
     * @param uid 用户id
     * @param amount 金额
     * @param assetId 资金包
     */
    private void availableLimitRefresh(String bank, String uid, BigDecimal amount, String assetId) {
        ICreditLimitService analysisService = ServiceSupportUtils.getAnalysisService(creditAvailableLimitServices, BankEnum.valueOf(bank), null);
        if(analysisService == null){
            return;
        }
        analysisService.availableLimitRefresh(bank, uid, amount, assetId);
    }
}