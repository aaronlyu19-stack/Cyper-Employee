package cn.caijiajia.accountingoperation.service.dockingcenter;

import org.joda.time.DateTime;
import org.joda.time.format.DateTimeParser;

import static org.junit.Assert.*;

public class DockingAllocationCenterServiceTest {

    public static void main(String[] args) {
        DateTime dateTime = new DateTime();
        DateTime endTime1 = new DateTime(2019, 10, 9, 0, 0, 0);
        DateTime endTime2 = new DateTime(2019, 10, 10, 0, 0, 0);
        DateTime endTime3 = new DateTime(2019, 10, 11, 0, 0, 0);
        System.out.println("dateTime = " + endTime1.isBefore(dateTime));
        System.out.println("dateTime = " + endTime2.isBefore(dateTime));
        System.out.println("dateTime = " + endTime3.isBefore(dateTime));
    }

}