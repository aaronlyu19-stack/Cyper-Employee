package cn.caijiajia.payment.service.datamanage;

import cn.caijiajia.payment.repository.dto.TransFailedMessageInfo;
import cn.caijiajia.payment.repository.dto.TransFailedMessageInfoExample;
import cn.caijiajia.payment.repository.master.TransFailedMessageInfoMapper;
import com.github.pagehelper.PageHelper;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.List;

/**
 * Created by LiLinZhi
 * Date: 17/9/25
 * Time: 上午11:58
 * Version: 1.0
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@PropertySource("classpath:spring-config.properties")
@ContextConfiguration(locations = {"classpath:applicationContext.xml"})
public class TransMessageServiceTest {

    @Autowired
    private TransFailedMessageInfoMapper transFailedMessageInfoMapper;

    @Autowired
    private TransMessageService transMessageService;

    @Test
    public void getFailedMessageList() throws Exception {
        TransFailedMessageInfoExample example = new TransFailedMessageInfoExample();
        example.setOrderByClause("channel, updated_at DESC");
        PageHelper.startPage(1, 10, false);
        List<TransFailedMessageInfo> list = transFailedMessageInfoMapper.selectByExample(example);

        System.out.println(list.size());
    }

}
