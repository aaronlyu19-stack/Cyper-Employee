package cn.caijiajia.loancore.loancorebatch.processor.daily.compensate;

import cn.caijiajia.loancore.component.bo.compensate.CompensateIncomeBO;
import cn.caijiajia.loancore.component.service.cutday.CompensateService;
import cn.caijiajia.loancore.loancorebatch.context.CompensateContext;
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
public class CompensateDataItemWriter extends AbstractBatchJobDataItemWriter<CompensateContext, CompensateContext> {

    @Autowired
    private CompensateService compensateService;


    @Override
    protected void doWrite(List<? extends CompensateContext> list) {
        list.forEach(
                context -> context.getTermDOList()
                        .forEach(termDO -> {
                            CompensateIncomeBO incomeBO = new CompensateIncomeBO()
                                    .setBizDate(context.getBizDate())
                                    .setLoanDO(context.getLoanDO())
                                    .setLoanCodeConfigMap(context.getLoanCodeConfigMap())
                                    .setTermDO(termDO);
                            compensateService.compensate(incomeBO);
                        })
        );


    }
}
