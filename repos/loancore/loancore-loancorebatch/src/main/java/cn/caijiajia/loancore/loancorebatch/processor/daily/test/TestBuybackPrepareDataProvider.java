package cn.caijiajia.loancore.loancorebatch.processor.daily.test;

import org.springframework.stereotype.Component;

/**
 * 回购捞数，测试用
 */
@Component
public class TestBuybackPrepareDataProvider extends TestCompensatePrepareDataProvider {


    private static final String FIND_CUT_DAY_DATA = "select uid,bill_no from cls_loantableIndex where bill_no>:minOffset AND bill_no=:billNo limit :selectSize";

    @Override
    protected String getFundDataSql(){
        return FIND_CUT_DAY_DATA;
    }
}
