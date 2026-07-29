package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xishang;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@SupportBank(value = BankEnum.XISHANG)
public class XishangRepayFileGenerateServiceImpl extends AbstractRepayAnalysisService {

    private static final String SPLIT_SYMBOL_3 = "#";

    /**
     * 生成还款文件内容
     */
    @Override
    public String analysis(String bank, String stageOrderWithSuffix) {
        return stageOrderWithSuffix.split(SPLIT_SYMBOL_3)[0];
    }
}
