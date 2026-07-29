package cn.caijiajia.repayfront.consumer;

import cn.caijiajia.repayfront.ApplicationTest;
import cn.caijiajia.repayfront.middleware.mq.consumer.dto.RepayAuditBpmResultMsg;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/4/23 18:00
 **/
@Ignore
@SpringBootTest
@ActiveProfiles("local")
@RunWith(SpringRunner.class)
@SpringBootApplication
@ComponentScan({"cn.caijiajia", "cn.sunline"})
@ImportResource({"classpath:applicationContext.xml"})
@ComponentScan(value = {"cn.caijiajia", "cn.sunline"})
//@ConfigurationProperties(value = "application-local.properties")
@ContextConfiguration(loader = ApplicationTest.class)
public class RepayAuditSubmitConsumerTest {

    @Autowired
    public RepayAuditSubmitConsumer repayAuditSubmitConsumer;

    @Test
    public void accepted() {
        repayAuditSubmitConsumer.accepted(initRepayAuditBpmResultMsg());
    }

    @Test
    public void rejected() {
        repayAuditSubmitConsumer.rejected(initRepayAuditBpmResultMsg());
    }

    @Test
    public void expired() {
        repayAuditSubmitConsumer.expired(initRepayAuditBpmResultMsg());
    }

    private RepayAuditBpmResultMsg initRepayAuditBpmResultMsg() {
        RepayAuditBpmResultMsg repayAuditBpmResultMsg = new RepayAuditBpmResultMsg();
        repayAuditBpmResultMsg.setBizSerial("0000000000000000000000");
        repayAuditBpmResultMsg.setOperator("lujie");
        repayAuditBpmResultMsg.setOrderNo("BT202107131000068");
        repayAuditBpmResultMsg.setStartName("路杰");
        repayAuditBpmResultMsg.setStartUid("5ef72e95-29bc-46a2-908c-7ff620617693");
        repayAuditBpmResultMsg.setStatus("INIT");
        return repayAuditBpmResultMsg;
    }
}