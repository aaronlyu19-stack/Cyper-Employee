package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xmgj;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CompensatoryReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

@Slf4j
@Service
public class XmgjCompensatoryReconService extends CompensatoryReconService {

    @Resource
    private Configs configs;

    /**
     * 默认宽限期3天
     */
    private static final Integer DEFAULT_FREE_FEE_DAYS = 3;

    @Override
    protected BankEnum getBank() {
        return BankEnum.XMGJBANK;
    }

    @Override
    public Integer getFreeFeeDays() {
        Map<String, Integer> freeFeeDays = configs.getFundcoreRepayGracePeriod();
        if (MapUtils.isNotEmpty(freeFeeDays) && freeFeeDays.get(BankEnum.XMGJBANK.name()) != null) {
            return freeFeeDays.get(BankEnum.XMGJBANK.name());
        }
        return DEFAULT_FREE_FEE_DAYS;
    }

    /**
     * 跟还款对账文件为同一文件
     */
    protected String assembFileName(String dateStr, String type) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/");
        fileNameBuilder.append(ReconciliationConstant.TYPE_REPAY).append("/");
        fileNameBuilder.append(dateStr);
        // S3对账文件路径
        return fileNameBuilder.toString();
    }

    //资方金额 = 实际还款金额
    @Override
    protected Integer getHbNeedCompensatoryAmount(StagePlan stagePlan) {
        return stagePlan.getActualAmount();
    }
}
