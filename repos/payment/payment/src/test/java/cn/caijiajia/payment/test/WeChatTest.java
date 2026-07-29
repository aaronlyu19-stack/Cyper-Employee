package cn.caijiajia.payment.test;

import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.paychannel.constants.ThirdAppPayEnum;
import cn.caijiajia.payment.util.BizCodeEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.sql.Date;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by chencheng on 2017/10/25.
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@PropertySource("classpath:spring-config.properties")
@ContextConfiguration(locations = {"classpath:applicationContext.xml"})
public class WeChatTest {

    @Autowired
    private TransLogMapper transLogMapper;

    @Test
    public void test() {
        List<TransLog> transLogList = transLogMapper.selectWeChatAppPaySync(ThirdAppPayEnum.WeChat.toString(), 100, Date.from(ZonedDateTime.now().minusDays(30).toInstant()), Date.from(ZonedDateTime.now().toInstant()));
        transLogList = transLogList.stream().filter(item -> !BizCodeEnum.WECHAT_PAY_REFUND.toString().equals(item.getBizCode())).collect(Collectors.toList());
        System.out.println(transLogList);
    }
}
