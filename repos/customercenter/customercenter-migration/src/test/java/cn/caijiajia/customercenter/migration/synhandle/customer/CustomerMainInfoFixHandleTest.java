package cn.caijiajia.customercenter.migration.synhandle.customer;


import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

public class CustomerMainInfoFixHandleTest {

    @Test
    public void applyAddressSave() {
    }

    @Test
    public void cardValidDateFix() {
        CustomerMainInfoFixHandle handle = new CustomerMainInfoFixHandle();
        UserApplyInfo userApplyInfo = new UserApplyInfo();
        CustomerMainInfo mainInfo = new CustomerMainInfo();
        handle.cardValidDateFix(mainInfo, userApplyInfo);
        assert (mainInfo.getCertificateValidTo() == null);
        userApplyInfo.setCardValidDate("2020.03.01-2030.03.01");
        handle.cardValidDateFix(mainInfo, userApplyInfo);
        assert (StringUtils.equals(mainInfo.getCertificateValidTo(), "2030.03.01")
                && StringUtils.equals(mainInfo.getCertificateValidFrom(), "2020.03.01"));
        mainInfo = new CustomerMainInfo();
        userApplyInfo.setCardValidDate("20200301-2030.03.01");
        handle.cardValidDateFix(mainInfo, userApplyInfo);
        assert (StringUtils.equals(mainInfo.getCertificateValidTo(), "2030.03.01")
                && StringUtils.equals(mainInfo.getCertificateValidFrom(), "2020.03.01"));
        mainInfo = new CustomerMainInfo();
        userApplyInfo.setCardValidDate("20200301-长期");
        handle.cardValidDateFix(mainInfo, userApplyInfo);
        assert (StringUtils.equals(mainInfo.getCertificateValidTo(), "长期")
                && StringUtils.equals(mainInfo.getCertificateValidFrom(), "2020.03.01"));
        mainInfo = new CustomerMainInfo();
        userApplyInfo.setCardValidDate("2020.0301-");
        try {
            handle.cardValidDateFix(mainInfo, userApplyInfo);
        }catch (Exception e) {
            assert true;
        }
        mainInfo = new CustomerMainInfo();
        userApplyInfo.setCardValidDate("2020.03.01-");
        handle.cardValidDateFix(mainInfo, userApplyInfo);
        assert (StringUtils.equals(mainInfo.getCertificateValidFrom(), "2020.03.01")
                && mainInfo.getCertificateValidTo() == null);
        mainInfo = new CustomerMainInfo();
        userApplyInfo.setCardValidDate("-2020.03.01");
        handle.cardValidDateFix(mainInfo, userApplyInfo);
        assert (StringUtils.equals(mainInfo.getCertificateValidTo(), "2020.03.01")
                && mainInfo.getCertificateValidFrom() == null);

        mainInfo = new CustomerMainInfo();
        userApplyInfo.setCardValidDate("-长期");
        handle.cardValidDateFix(mainInfo, userApplyInfo);
        assert (StringUtils.equals(mainInfo.getCertificateValidTo(), "长期")
                && mainInfo.getCertificateValidFrom() == null);

        mainInfo = new CustomerMainInfo();
        userApplyInfo.setCardValidDate("-2055.01.03");
        handle.cardValidDateFix(mainInfo, userApplyInfo);
        assert (StringUtils.equals(mainInfo.getCertificateValidTo(), "长期")
                && mainInfo.getCertificateValidFrom() == null);

        mainInfo = new CustomerMainInfo();
        userApplyInfo.setCardValidDate("2010.3.1-2020.3.1");
        handle.cardValidDateFix(mainInfo, userApplyInfo);
        assert (StringUtils.equals(mainInfo.getCertificateValidTo(), "2020.03.01")
                && StringUtils.equals(mainInfo.getCertificateValidFrom(), "2010.03.01"));

        mainInfo = new CustomerMainInfo();
        userApplyInfo.setCardValidDate("2010.3.1-2099.3.1");
        handle.cardValidDateFix(mainInfo, userApplyInfo);
        assert (StringUtils.equals(mainInfo.getCertificateValidTo(), "长期")
                && StringUtils.equals(mainInfo.getCertificateValidFrom(), "2010.03.01"));
    }
}