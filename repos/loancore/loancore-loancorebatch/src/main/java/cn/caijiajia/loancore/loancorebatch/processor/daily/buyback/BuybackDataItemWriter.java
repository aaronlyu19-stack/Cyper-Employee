package cn.caijiajia.loancore.loancorebatch.processor.daily.buyback;

import cn.caijiajia.loancore.component.bo.buyback.BuybackIncomeBO;
import cn.caijiajia.loancore.component.bo.cutday.BuybackBO;
import cn.caijiajia.loancore.component.service.cutday.BuybackService;
import cn.caijiajia.loancore.loancorebatch.context.BuybackContext;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 日切数据保存
 *
 * @author zfl
 * @date 2024/10/29 15:08
 */
@Component
public class BuybackDataItemWriter extends AbstractBatchJobDataItemWriter<BuybackContext, BuybackContext> {

    @Autowired
    private BuybackService buybackService;

    @Override
    protected void doWrite(List<? extends BuybackContext> list) {
        list.forEach(
                context -> {
                    BuybackIncomeBO buybackBO = BuybackIncomeBO.builder()
                            .bizDate(context.getBizDate())
                            .loanDO(context.getLoanDO())
                            .termDOList(context.getTermDOList())
                            .loanCodeConfigMap(context.getLoanCodeConfigMap())
                            .build();
                    buybackService.buyback(buybackBO);
                }
        );
    }
}
