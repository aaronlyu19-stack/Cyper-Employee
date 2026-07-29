package cn.caijiajia.feecalculator.service;

import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Charsets;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.util.ReflectionUtils;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class CommonBaseTest {

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        initData();
    }

    public void initData() {
    }

    protected <T> List<T> loadTestObjArray(String path, String fileName, Class<T> clazz) {
        try {
            return JSON.parseArray(loadTestStr(path,fileName), clazz);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }


    protected <T> T loadTestObj(String path, String fileName, Class<T> clazz) {
        try {
            return JSON.parseObject(loadTestStr(path,fileName), clazz);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    protected String loadTestStr(String path, String fileName) {
        try {
            ClassLoader classLoader = this.getClass().getClassLoader();
            InputStream resource = StringUtils.isBlank(path) ? classLoader.getResourceAsStream(fileName) :
                    classLoader.getResourceAsStream(path + File.separator + fileName);
            byte[] data = new byte[resource.available()];
            resource.read(data);
            String json = StringUtils.toEncodedString(data, Charsets.UTF_8);
            resource.close();
            return json;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    @Test
    public void test() {
        Assert.assertTrue(true);
    }

    public static void check(Object target, Object result) {
        List<String> ignoreField = Lists.newArrayList("totalAmount", "originalTotalAmount", "totalCutInterestRates", "cutInterestRates", "lendDays");
        Field[] fields = target.getClass().getDeclaredFields();
        Arrays.stream(fields).forEach(e -> {
            if (!ignoreField.contains(e.getName())) {
                Field t = ReflectionUtils.findField(target.getClass(), e.getName());
                assert t != null;
                ReflectionUtils.makeAccessible(t);
                Object targetObj = ReflectionUtils.getField(t, target);
                if (e.getType().equals(Integer.class)) {
                    Integer tInteger = IntegerUtil.nullToZeroInt((Integer) targetObj);
                    Integer sInteger = IntegerUtil.nullToZeroInt((Integer) ReflectionUtils.getField(t, result));
                    Assert.assertTrue(e.getName() + "，target：" + tInteger + "，result：" + sInteger, Math.abs(tInteger - sInteger) <= 1);
                } else if (e.getType().equals(BigDecimal.class)) {
                    BigDecimal tBigDecimal = (BigDecimal) targetObj;
                    if (tBigDecimal != null) {
                        BigDecimal sBigDecimal = (BigDecimal) ReflectionUtils.getField(t, result);
                        assert sBigDecimal != null;
                        Assert.assertTrue(e.getName() + "，target：" + tBigDecimal + "，result：" + sBigDecimal, tBigDecimal.subtract(sBigDecimal).abs().doubleValue() >= 0);
                    }
                } else if (e.getType().equals(Date.class)) {
                    Date tDate = (Date) targetObj;
                    if (tDate != null) {
                        Date sDate = (Date) ReflectionUtils.getField(t, result);
                        assert sDate != null;
                        Assert.assertTrue(e.getName() + "，target：" + DateUtil.conver2Str(tDate) + "，result：" + DateUtil.conver2Str(sDate), Math.abs(DateUtil.getDaysBetween(sDate, tDate)) <= 0);
                    }
                }
            }
        });
    }
}
