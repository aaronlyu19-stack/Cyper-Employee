package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.bqdbank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 青岛银行新系统还款文件生成
 *
 * @author wangyue
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.BQDBANK)
public class BqdBankRepayFileGenerateServiceImpl extends AbstractRepayAnalysisService {

    private static final String SPLIT_SYMBOL_3 = "#";

    /**
     * 生成还款文件内容
     */
    @Override
    public String analysis(String bank, String stageOrderWithSuffix) {
        log.info("BqdBankRepayFileGenerateServiceImpl#analysis入参 bank=[{}], stageOrderWithSuffix=[{}]", bank, stageOrderWithSuffix);
        String stageOrderNo = stageOrderWithSuffix.split(SPLIT_SYMBOL_3)[0];
        log.info("BqdBankRepayFileGenerateServiceImpl#analysis#stringBuilder=[{}]", stageOrderNo);
        return stageOrderNo;
    }
}
