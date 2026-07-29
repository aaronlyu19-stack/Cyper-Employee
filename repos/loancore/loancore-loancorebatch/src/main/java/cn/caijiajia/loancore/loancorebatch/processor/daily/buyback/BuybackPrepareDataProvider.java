package cn.caijiajia.loancore.loancorebatch.processor.daily.buyback;

import cn.caijiajia.loancore.loancorebatch.processor.daily.compensate.CompensatePrepareDataProvider;
import org.springframework.stereotype.Component;

/**
 * 日切数据准备
 *
 * @author zfl
 * @date 2024/10/29 10:16
 */
@Component
public class BuybackPrepareDataProvider extends CompensatePrepareDataProvider {

    private static final String FIND_CUT_DAY_DATA = "select distinct uid,`bill_no` from cls_term_tableIndex where bill_no>:minOffset AND buyback='P' order by bill_no asc limit :selectSize";

    @Override
    public String getFundDataSql() {
        return FIND_CUT_DAY_DATA;
    }

}
