package cn.caijiajia.customercenter.base.util;

import org.junit.Test;

import java.util.Date;

public class DateUtilTest {

    @Test
    public void parseDate() {
        Date date = DateUtil.parseDate("1988-04-10", DateStyle.YYYY_MM_DD);
        System.out.println(date);
        date = DateUtil.parseDate("1991-04-14", DateStyle.YYYY_MM_DD);
        System.out.println(date);
    }

    @Test
    public void checkFormat() {
    }

    @Test
    public void dateFormat() {
        Date date = DateUtil.parseDate("1947-04-18 00:00:00", DateStyle.YYYY_MM_DD_HH_MM_SS);
        System.out.println(DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD));
        assert DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD).equals("1947-04-18");
        date = DateUtil.parseDate("1997-04-13 00:00:00", DateStyle.YYYY_MM_DD_HH_MM_SS);
        System.out.println(DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD));
        assert DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD).equals("1997-04-13");
        date = DateUtil.parseDate("1997-04-13 23:59:59", DateStyle.YYYY_MM_DD_HH_MM_SS);
        System.out.println(DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD));
        assert DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD).equals("1997-04-13");
        date = DateUtil.parseDate("2009-01-12", DateStyle.YYYY_MM_DD);
        System.out.println(DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD));
        assert DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD).equals("2009-01-12");
    }

    @Test
    public void testParseDate() {
    }

    @Test
    public void dateToLocalDateTime() {
    }

    @Test
    public void calculateDiffDays() {
    }

    @Test
    public void stringToLocalDateTime() {
    }

    @Test
    public void localDateTimeToString() {
    }
}