package cn.caijiajia.customercenter.migration.synservice;


import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

public class CustomerInfoCompareServiceTest {

    @Test
    public void cardValidDateChange() {
        CustomerInfoCompareService customerInfoCompareService = new CustomerInfoCompareService();
        String s = customerInfoCompareService.cardValidDateChange("2019.8.8-");
        assert (StringUtils.equals(s, "2019.08.08-"));
    }
}