package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayConfig;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStagePlanResp;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
@Ignore
public class OfflineRepayServiceTest {

    @InjectMocks
    private OfflineRepayService offlineRepayService;

    @Test
    public void testJava8() {
        ArrayList<String> arrayList = Lists.newArrayList("test1", "test2", "1", "12", "1", "12", "test1", "test4", "test2", "test5");

        long count = arrayList.stream().distinct().count();
        System.out.println("arrayList = " + arrayList.size());
        System.out.println("count = " + count);

        Set<String> collect = arrayList.stream().filter(input -> StringUtils.equals(input, "1")).collect(Collectors.toSet());
        System.out.println("collect.toString() = " + collect.toString());
        List<String> collect1 = arrayList.stream().limit(2).collect(Collectors.toList());
        System.out.println(collect1);
        System.out.println("arrayList = " + arrayList);

//        arrayList.removeIf(string -> StringUtils.equals(string, "1"));

        System.out.println("arrayList = " + arrayList);

    }

    @Test
    public void orderByRepaymentDateAndPlanNoTest() {
        String dateStr1 = "2018-12-20 19:44:58";
        String dateStr2 = "2018-12-20 19:42:58";

        OfflineStagePlanResp offlineStagePlanResp1 = new OfflineStagePlanResp();
        offlineStagePlanResp1.setRepaymentDate(DateTime.parse(dateStr1).toDate());
        offlineStagePlanResp1.setStagePlanNo("001");

        OfflineStagePlanResp offlineStagePlanResp2 = new OfflineStagePlanResp();
        offlineStagePlanResp1.setRepaymentDate(DateTime.parse(dateStr2).toDate());
        offlineStagePlanResp2.setStagePlanNo("001");

        List<OfflineStagePlanResp> offlineStagePlanResps = Lists.newArrayList();
        System.out.println("offlineStagePlanResps = " + offlineStagePlanResps);

    }


    @Test
    public void checkByBank () throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        OrdersInfo ordersInfo = OrdersInfo.builder().bank("TEST1").build();
        OfflineRepayConfig offlineRepayConfig = new OfflineRepayConfig();
        offlineRepayConfig.setNotAllowOffLineRepayBanks(com.google.common.collect.Lists.newArrayList("TEST"));

        Class aClass = OfflineRepayService.class;
        Method method = aClass.getDeclaredMethod("checkByBank",  List.class, OfflineRepayConfig.class );//获得method.注意,这里不能使用getMethod方法,因为这个方法只能获取public修饰的方法..
        method.setAccessible(true);
        method.invoke(new OfflineRepayService(), Lists.newArrayList(ordersInfo), offlineRepayConfig);

//        offlineRepayService.checkByBank(com.google.common.collect.Lists.newArrayList(ordersInfo), offlineRepayConfig);
    }

}