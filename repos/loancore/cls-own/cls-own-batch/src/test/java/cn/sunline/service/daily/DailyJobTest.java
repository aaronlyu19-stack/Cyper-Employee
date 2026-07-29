package cn.sunline.service.daily;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.own.batch.daily.SpecialProductProcessCommonService;
import cn.sunline.cls.own.batch.daily.s6000.LoanInfoService;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * <pre>
 * 特殊产品免息处理单测
 * </pre>
 * Created by wangtaotao on 2022/9/6.
 */
@Ignore
public class DailyJobTest extends BaseTest {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInfoService loanInfoService;
    @Autowired
    private SpecialProductProcessCommonService specialProductProcessCommonService;

    @Test
    public void p6056SpecProductProcTest() {
        List<LoanInfo> loanInfos = loanInfoService.loadItemByKey(Lists.newArrayList(10132899L));
        List<Long> billNos = null;
        List<Long> procBillNos = null;
        specialProductProcessCommonService.processFreeCoupon(loanInfos, billNos, procBillNos);
        logger.info("testBatch1执行完成");
    }

}
