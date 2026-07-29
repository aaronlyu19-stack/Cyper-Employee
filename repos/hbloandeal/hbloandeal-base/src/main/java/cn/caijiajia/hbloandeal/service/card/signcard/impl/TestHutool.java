/**
 * @author Alex.Liu
 * @date 2022/4/25
 */
package cn.caijiajia.hbloandeal.service.card.signcard.impl;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Console;

import java.util.Date;

public class TestHutool {
    public static void main(String[] args) {
        String dateStr1 = "2017-04-02 22:33:23";
        Date date1 = DateUtil.parse(dateStr1,"yyyy-MM-dd");

        String dateStr2 = "2017-04-03 12:33:23";
        Date date2 = DateUtil.parse(dateStr2,"yyyy-MM-dd");

//相差一个月，31天
        long betweenDay = DateUtil.between(date1, date2, DateUnit.DAY);
        Console.log(betweenDay);
    }
}
