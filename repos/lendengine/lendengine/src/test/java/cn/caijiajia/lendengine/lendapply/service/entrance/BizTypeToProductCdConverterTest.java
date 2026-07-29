package cn.caijiajia.lendengine.lendapply.service.entrance;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.repayengine.common.constant.BizTypeTag;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class BizTypeToProductCdConverterTest {

    private static String calcProductCd(BizTypeCode bizType, String product, String bizTypeTag) {
        return BizTypeToProductCdConverter.calcProductCd(null, bizType, product, bizTypeTag, null);
    }

    @Test
    public void testCalcProductCd() {
        BizTypeToProductCdConverter.switchForPlanRepay("");
        BizTypeToProductCdConverter.switchForPlanRepay("单元测试用");
        BizTypeToProductCdConverter.switchForAnyRepay("");
        BizTypeToProductCdConverter.switchForAnyRepay("单元测试用");

        Assert.assertEquals("FLASH_PAY", calcProductCd(BizTypeCode.FLASH_PAY, null, null));
        Assert.assertEquals("ECOM_PAY", calcProductCd(BizTypeCode.ECOM_PAY, null, null));
        Assert.assertEquals("BALANCE_TRANSFER", calcProductCd(BizTypeCode.BALANCE_TRANSFER, null, null));
        Assert.assertEquals("BALANCE_TRANSFER_ANY_REPAY", calcProductCd(BizTypeCode.BALANCE_TRANSFER, null, BizTypeTag.REPAY_ANY));
        Assert.assertEquals("BALANCE_TRANSFER_SUPER", calcProductCd(BizTypeCode.BALANCE_TRANSFER, ProductEnum.BALANCE_TRANSFER_SUPER.name(), null));
        Assert.assertEquals("CASH", calcProductCd(BizTypeCode.CASH, null, null));
        Assert.assertEquals("CASH_ANY_REPAY", calcProductCd(BizTypeCode.CASH, null, BizTypeTag.REPAY_ANY));
        Assert.assertEquals("CASH_SUPER", calcProductCd(BizTypeCode.CASH, ProductEnum.CASH_SUPER.name(), null));
        Assert.assertEquals("BUSINESS_LOAN", calcProductCd(BizTypeCode.BUSINESS_LOAN, null, null));
        Assert.assertEquals("HUGE_LOAN", calcProductCd(BizTypeCode.HUGE_LOAN, null, null));
        Assert.assertEquals("HB_IMPREST", calcProductCd(BizTypeCode.HB_IMPREST, null, null));
    }
}