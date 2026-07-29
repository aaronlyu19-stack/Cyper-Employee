package cn.caijiajia.accountingoperation.util;

import org.junit.Ignore;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Date;
@Ignore
public class DateTransUtilTest {
    @Test
    public void testDate() {
        Long i = 100000L;
        System.out.println("100000L = " + i.intValue());
        LocalDate localDate = DateTransUtil.stringToLocalDate("20180212", "yyyyMMdd");
        Date date = DateTransUtil.localDateToDate(localDate);
        date.setTime(date.getTime() - 1000);
        System.out.println("auditDate = " + date);
//        System.out.println("localDateTime = " + DateTransUtil.localDateToDate(localDate));
//        LocalDateTime localDateTime1 = DateTransUtil.dateToLocalDateTime(auditDate);
//        System.out.println("DateTransUtil.localTimeToString(localDateTime.toLocalTime()) = " + DateTransUtil.localTimeToString(localDateTime.toLocalTime(),"HHmmss"));

//        System.out.println("DateTransUtil.localDateTimeToString(localDateTime1,\"yyyyMMdd HHmmss\") = " + DateTransUtil.localDateTimeToString(localDateTime1, "yyyyMMdd HHmmss"));
//        System.out.println("localDateTime1.toLocalTime().toString() = " + localDateTime1.toLocalTime().toString());
//        System.out.println("DateTransUtil.localDateTimeToString(localDateTime1,\"yyyyMMdd HHmmss\") = " + DateTransUtil.localDateTimeToString(localDateTime1, "yyyyMMdd HHmmss"));

//        System.out.println("auditDate = " + auditDate);
//
//        LocalDate localDate = DateTransUtil.stringToLocalDate("20180212", "yyyyMMdd");
//        Date date1 = DateTransUtil.localDateToDate(localDate);
//        System.out.println("auditDate = " + date1);

    }

    @Test
    public void testInteget() {
        Integer i = 123456788;
        Integer j = 123456789;
        System.out.println("(i>j = " + (i > j));
        System.out.println("(j<i) = " + (i < j));
        System.out.println("i==1000000 = " + (i == 1000000000));
        System.out.println("i = " + i.equals(j));
        System.out.println("i.intValue()==j.intValue() = " + (i.intValue() > j.intValue()));
        System.out.println("i.compareTo(j) = " + i.compareTo(j));

    }

}