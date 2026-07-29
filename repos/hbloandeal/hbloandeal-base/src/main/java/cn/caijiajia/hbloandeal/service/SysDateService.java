package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.util.DateUtil;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Created by roderickWang on 12/29/15.
 */
@Service
public class SysDateService {

    @Autowired
    private Configs configs;

    private AtomicInteger addDays = new AtomicInteger(0);

    public Date getDate() {
        //aws数据库和ec2时间差不多
        if (configs.getMockCutDay() == null || configs.getMockCutDay() != 1) {
            return new Date();
        } else {
            return new DateTime(DateUtil.getMockDate(addDays.get(), 1.0f, "2017-01-10"))
                    .withHourOfDay(configs.getCutDayStartHour())
                    .toDate();
        }
    }

}
