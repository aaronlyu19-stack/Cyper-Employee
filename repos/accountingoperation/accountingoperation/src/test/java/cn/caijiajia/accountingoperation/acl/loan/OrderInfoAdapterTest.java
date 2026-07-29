package cn.caijiajia.accountingoperation.acl.loan;

import org.assertj.core.api.Assertions;
import org.junit.Ignore;
import org.junit.Test;
@Ignore
public class OrderInfoAdapterTest {
    @Test
    public void testSimpleTransform() {
        StageOrder.LendStatus lendStatus = OrderInfoAdapter.toLendStatus("LEND");
        Assertions.assertThat(lendStatus).isEqualTo(StageOrder.LendStatus.UNKNOWN);
    }
}