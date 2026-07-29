package cn.caijiajia.customercenter.base.util;


import org.junit.Assert;
import org.junit.Test;

public class IdCardUtilTest {

    @Test
    public void getAgeByIdCardNo() {
        Assert.assertEquals(35, (int) IdCardUtil.getAgeByIdCardNo("110101199001011234"));
    }

    @Test
    public void getBirthByIdCardNo() {
        Assert.assertEquals("199001-01", IdCardUtil.getBirthByIdCardNo("110101199001011234"));
    }

    @Test
    public void getGenderByIdCardNo() {
        String gender = IdCardUtil.getGenderByIdCardNo("110101199001011234");
        Assert.assertEquals("男", gender);
        gender = IdCardUtil.getGenderByIdCardNo("410512199808276215");
        Assert.assertEquals("男", gender);
        gender = IdCardUtil.getGenderByIdCardNo("120123199201042360");
        Assert.assertEquals("女", gender);
        gender = IdCardUtil.getGenderByIdCardNo("120123199201042");
        Assert.assertNull(gender);
        gender = IdCardUtil.getGenderByIdCardNo(null);
        Assert.assertNull(gender);
    }
}