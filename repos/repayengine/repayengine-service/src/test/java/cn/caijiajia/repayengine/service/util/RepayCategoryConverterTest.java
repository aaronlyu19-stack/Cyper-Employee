package cn.caijiajia.repayengine.service.util;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/12 18:02
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayCategoryConverterTest {
    @InjectMocks
    private RepayCategoryConverter repayCategoryConverter;

    @Test
    public void jTest() {
        repayCategoryConverter.repayCategory(RepayType.BY_AMOUNT);
        repayCategoryConverter.repayCategory(RepayType.BY_STAGE_PLAN);
        repayCategoryConverter.repayCategory("");
        repayCategoryConverter.repayCategory(RepayType.BY_STAGE_PLAN.name());
        repayCategoryConverter.repayCategory(RepayType.BY_AMOUNT.name());
        repayCategoryConverter.repayCategory("ORDER");

        repayCategoryConverter.repayType(RepayCategory.ORDER);
        repayCategoryConverter.repayType(RepayCategory.BILL);
        repayCategoryConverter.repayType("");
        repayCategoryConverter.repayType(RepayCategory.STAGE);
        repayCategoryConverter.repayType(RepayCategory.ORDER);
        repayCategoryConverter.repayType(RepayCategory.BILL);

        List<RepayCategory> repayCategoryList = Lists.newArrayList(RepayCategory.STAGE,RepayCategory.BILL);
        repayCategoryConverter.repayTypeStringList(repayCategoryList);

        repayCategoryConverter.repayTypeStringList(RepayType.BY_AMOUNT);
        repayCategoryConverter.repayTypeStringList(RepayType.BY_STAGE_PLAN);

        repayCategoryConverter.dedcutFailCode(Lists.newArrayList());
        repayCategoryConverter.dedcutFailCode(Lists.newArrayList(DeductBill.builder().deductStatus(DeductStatus.DEDUCT_FAILED).extInfo(DeductBillExtInfo.builder().standardCode("P0001").build()).build()));


    }
}
