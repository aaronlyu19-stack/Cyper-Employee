package cn.caijiajia.xd;


import cn.caijiajia.PrepareDataUtil;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.zhx.ZhxApplicationTest;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Profile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {XdApplicationTest.class}, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Slf4j
@ActiveProfiles("local")
@TestPropertySource(locations = {"classpath:xd.properties","classpath:config-processor.properties", "classpath:config-product.properties"})
public abstract class XdBaseTest {
  final static List<String> NOT_CHECK_FILED_NAME =
          Lists.newArrayList("amount", "repayAmount","totalAmt","logUnionId","orderId","logId","loanCodeId");
  @MockBean
  protected Configs configs;
  @Autowired
  protected PrepareDataUtil prepareDataUtil;
  @Autowired
  private XdDaoTestExtService daoTestExtService;
  @Autowired
  protected ConfigsProxy configsProxy;

  protected void initAndClean(String uid, String assetId, String channel, String productCd) {
    mock();
    //初始化系统配置和账户
    prepareDataUtil.initSystemStatus();
    prepareDataUtil.initAccountConfig();
    prepareDataUtil.openAccount(uid, assetId, channel, productCd);
    //初始化config plus
    prepareDataUtil.initLoanCodeConfig(configs);
    configsProxy.setConfigs(configs);
    //清理数据
    daoTestExtService.clearLoanData(uid);
  }

  protected void initAndClean(String uid,
                              String customerNo,
                              String assetId,
                              String channel,
                              String productCd) {
    mock();
    //初始化系统配置和账户
    prepareDataUtil.initSystemStatus();
    prepareDataUtil.initAccountConfig();
    prepareDataUtil.openAccount(
            uid,
            customerNo,
            assetId,
            channel,
            productCd
    );
    //初始化config plus
    prepareDataUtil.initLoanCodeConfig(configs);
    configsProxy.setConfigs(configs);
    //清理数据
    daoTestExtService.clearLoanData(uid);
  }

  protected  abstract void mock();
  protected static  <T> void check(T except, T actual) {
    final List<Class> CHECK_FILED_TYPE = Lists.newArrayList(Integer.class, BigDecimal.class, Date.class, String.class);

    Field[] fields = except.getClass().getDeclaredFields();
    Arrays.stream(fields).filter(field -> !NOT_CHECK_FILED_NAME.contains(field.getName()))
            .filter(field -> field.getType().isPrimitive() || field.getType().isEnum() || CHECK_FILED_TYPE.contains(field.getType()))
            .forEach(field -> {
              ReflectionUtils.makeAccessible(field);
              Object exceptObj = ReflectionUtils.getField(field, except);
              if (field.getType().equals(Integer.class)) {
                Integer exceptInteger = IntegerUtil.null2Zero((Integer) exceptObj);
                Integer actualInteger = IntegerUtil.null2Zero((Integer) ReflectionUtils.getField(field, actual));
                Assert.assertEquals(field.getName() + "，except：" + exceptInteger + "，actual：" + actualInteger,
                        exceptInteger, actualInteger);
              } else if (field.getType().equals(BigDecimal.class)) {
                BigDecimal exceptBigDecimal = (BigDecimal) exceptObj;
                if (exceptBigDecimal != null) {
                  BigDecimal actualBigDecimal = (BigDecimal) ReflectionUtils.getField(field, actual);
                  assert actualBigDecimal != null;
                  Assert.assertTrue(field.getName() + "，except：" + exceptBigDecimal + "，actual：" + actualBigDecimal,
                          BigDecimalUtil.equals(exceptBigDecimal, actualBigDecimal));
                }
              } else if (field.getType().equals(Date.class)) {
                Date exceptDate = (Date) exceptObj;
                if (exceptDate != null) {
                  Date actualDate = (Date) ReflectionUtils.getField(field, actual);
                  assert actualDate != null;
                  Assert.assertEquals(field.getName() + "，except：" + exceptDate + "，actual：" + actualDate,
                          actualDate, exceptDate);
                }
              } else {
                if (exceptObj != null) {
                  Object actualObj = ReflectionUtils.getField(field, actual);
                  assert actualObj != null;
                  Assert.assertEquals(field.getName() + "，except：" + exceptObj + "，actual：" + actualObj,
                          actualObj, exceptObj);
                }
              }
            });

  }
}
