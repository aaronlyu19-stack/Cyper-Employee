package cn.caijiajia.repayengine.service.route.utils;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author liMingLiang
 * @date 2020/12/11
 */
public class RouteConvertUtilsTest {

    @Test
    public void jTest() {
        RouteConvertUtils.toInteger(null);
        RouteConvertUtils.toInteger("5");
        RouteConvertUtils.toInteger("4.4");
        RouteConvertUtils.toInteger("7.8");
        RouteConvertUtils.toStr(null);
        RouteConvertUtils.toStr(12);
        RouteConvertUtils.parseFact(null);
        RouteConvertUtils.parseFact(12);
        RouteConvertUtils.parseFact("qs 2");
        RouteConvertUtils.toBoolean(null);
        RouteConvertUtils.toBoolean("");
        RouteConvertUtils.toBoolean(new Object());
    }

}
