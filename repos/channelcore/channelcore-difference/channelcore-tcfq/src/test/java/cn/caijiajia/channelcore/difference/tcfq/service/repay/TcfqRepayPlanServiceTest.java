package cn.caijiajia.channelcore.difference.tcfq.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.service.common.CommonService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;


/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqRepayPlanServiceTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqRepayPlanService service;
    @Mock
    private CommonService commonService;

    @Test
    public void test() throws Exception {
        service.convertLoanCloseNotify(new LendOrder());
        service.convertLoanExceedNotify(new LendOrder());
        service.convertLoanStatusNotify(new LendOrder());
    }

}