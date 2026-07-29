package cn.caijiajia;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermComponentChangeBO;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.mockito.MockitoAnnotations;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/23 3:57 PM
 */
@Slf4j
public class BaseTestWithoutSpring {

    private static final String BASE_PATH = "src/test/resources/";

    // 需校验对参数类型
    final static List<Class> CHECK_FILED_TYPE = Lists.newArrayList(Integer.class, BigDecimal.class, Date.class, String.class);
    // 特殊字段跳过校验
    final static List<String> NOT_CHECK_FILED_NAME =
            Lists.newArrayList("amount", "repayAmount", "totalAmt", "logUnionId", "orderId", "logId", "loanCodeId","adjustTerm","lastRepayDate");

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        initData();
    }

    public void initData() {
    }

    public static Map<String, String> loadProperties(String fileName) {
        try {
            InputStream inputStream = ClassLoader.getSystemResourceAsStream(fileName);
            Properties properties = new Properties();
            properties.load(inputStream);

            return properties.entrySet().stream().collect(Collectors.toMap(
                    e -> {
                        String key = (String) e.getKey();
                        return key.substring(key.lastIndexOf(".") + 1);
                    }, e -> (String) e.getValue()));
        } catch (IOException e) {
            return Maps.newHashMap();
        }
    }

    protected static String readFile(String fileName) {
        try {
            Path path = Paths.get(BASE_PATH + fileName);
            StringBuilder read = new StringBuilder();
            for (String line : Files.readAllLines(path)) {
                read.append(line);
            }
            return read.toString();
        } catch (Exception ex) {
//            log.error(ex.getMessage(), ex);
            return null;
        }
    }

    protected static <T> T readFile(String fileName, Class<T> clz) {
        return JSONObject.parseObject(readFile(fileName), clz);
    }

    protected static <T> List<T> readFileList(String fileName, Class<T> clz) {
        return JSONObject.parseArray(readFile(fileName), clz);
    }

    protected static <T> Map<String, T> readFileMap(String fileName, Class<T> clz) {
        Map<String, JSONObject> map = JSONObject.parseObject(readFile(fileName), Map.class);
        return map.entrySet().stream().collect(Collectors.toMap(
                        Map.Entry::getKey, ent -> JSONObject.parseObject(ent.getValue().toJSONString(), clz)
                )
        );
    }

    protected static <T> void check(T except, T actual) {
        Assert.assertNotNull("【except:" + JSONObject.toJSONString(except) + "】", actual);
        Field[] fields = except.getClass().getDeclaredFields();
        Arrays.stream(fields).filter(field -> !NOT_CHECK_FILED_NAME.contains(field.getName()))
                .filter(field -> field.getType().isPrimitive() || field.getType().isEnum() || CHECK_FILED_TYPE.contains(field.getType()))
                .forEach(field -> {
                    ReflectionUtils.makeAccessible(field);
                    Object exceptObj = ReflectionUtils.getField(field, except);
                    if (exceptObj != null) {
                        if (field.getType().equals(Integer.class)) {
                            Integer exceptInteger = IntegerUtil.null2Zero((Integer) exceptObj);
                            Integer actualInteger = IntegerUtil.null2Zero((Integer) ReflectionUtils.getField(field, actual));
                            extracted(field, exceptInteger, actualInteger);
                        } else if (field.getType().equals(BigDecimal.class)) {
                            BigDecimal exceptBigDecimal = (BigDecimal) exceptObj;
                            BigDecimal actualBigDecimal = (BigDecimal) ReflectionUtils.getField(field, actual);
                            extracted(field, exceptBigDecimal, actualBigDecimal);
                        } else if (field.getType().equals(Date.class)) {
                            Date exceptDate = (Date) exceptObj;
                            Date actualDate = (Date) ReflectionUtils.getField(field, actual);
                            extracted(field, exceptDate, actualDate);
                        } else {
                            try {
                                if (field.equals(OrderDO.class.getDeclaredField("repayInfo"))) {
                                    LoanChangeBO exceptRepayInfo = JSONObject.parseObject(exceptObj.toString(), LoanChangeBO.class);
                                    if (exceptRepayInfo != null) {
                                        LoanChangeBO actualRepayInfo = JSONObject.parseObject(ReflectionUtils.getField(field, actual).toString(), LoanChangeBO.class);
                                        checkLoanChangeBO(exceptRepayInfo, actualRepayInfo);
                                    }
                                } else {
                                    Object actualObj = ReflectionUtils.getField(field, actual);
                                    extracted(field, exceptObj, actualObj);
                                }
                            } catch (NoSuchFieldException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }
                });

    }

    private static void checkLoanChangeBO(LoanChangeBO exceptRepayInfo, LoanChangeBO actualRepayInfo) {
        check(exceptRepayInfo, actualRepayInfo);
        exceptRepayInfo.getTermChangeBOS().forEach(expectTermChangeBO -> {
            TermChangeBO actualTermChangeBO = actualRepayInfo.getTermChangeBOS().stream().filter(e -> e.getTermNo() == expectTermChangeBO.getTermNo()).findFirst().orElseThrow(RuntimeException::new);
            check(expectTermChangeBO, actualTermChangeBO);
            expectTermChangeBO.getTermComponentChangeBOS().forEach(expectTermComponentChangeBO -> {
                TermComponentChangeBO actualTermComponentChangeBO = actualTermChangeBO.getTermComponentChangeBOS().stream()
                        .filter(e ->
                                e.getTermComponentType() == expectTermComponentChangeBO.getTermComponentType() && e.getComponentAmountType() == expectTermComponentChangeBO.getComponentAmountType()
                        ).findFirst().orElseThrow(RuntimeException::new);
                check(expectTermComponentChangeBO, actualTermComponentChangeBO);
            });
        });
    }

    private static void extracted(Field field, Object exceptObj, Object actualObj) {
        Assert.assertEquals("【" + field.toString() + "】，except：" + exceptObj + "，actual：" + actualObj,
                exceptObj, actualObj);
    }

    /**
     * 获取LoanCodeDO
     * @param loanCodeDOLists tc列表
     * @param loanCode tcCode
     * @param termComponentType 成分
     * @return LoanCodeDO
     */
    public LoanCodeDO getLoanCodeDo(List<LoanCodeDO> loanCodeDOLists,String loanCode,TermComponentType termComponentType){
        if(CollectionUtils.isEmpty(loanCodeDOLists)){
            return null;
        }
        List<LoanCodeDO> filterCodes = loanCodeDOLists.stream()
                .filter(loanCodeDO -> loanCodeDO.getLoanCode().equals(loanCode)
                        && loanCodeDO.getBalanceComponent().equals(termComponentType.name()))
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(filterCodes)){
            return null;
        }
        Assert.assertEquals(1,filterCodes.size());
        return filterCodes.get(0);
    }

    /**
     * 获取TermExtDO
     * @param termExtDOS tc列表
     * @param termId tcId
     * @return TermExtDO
     */
    public TermExtDO getTermExtDO(List<TermExtDO> termExtDOS,String termId){
        if(CollectionUtils.isEmpty(termExtDOS)){
            return null;
        }
        List<TermExtDO> filterTermExtList = termExtDOS.stream()
                .filter(termExtDO -> termExtDO.getTermId().equals(termId))
                .collect(Collectors.toList());
        Assert.assertEquals(1,filterTermExtList.size());
        return filterTermExtList.get(0);
     }

    /**
     * 获取Term
     * @param termExtDOS tc列表
     * @param termId tcId
     * @return TermDO
     */
    public TermDO getTermDO(List<TermDO> termExtDOS,String termId){
        if(CollectionUtils.isEmpty(termExtDOS)){
            return null;
        }
        List<TermDO> filterTermExtList = termExtDOS.stream()
                .filter(termExtDO -> termExtDO.getTermId().equals(termId))
                .collect(Collectors.toList());
        Assert.assertEquals(1,filterTermExtList.size());
        return filterTermExtList.get(0);
    }

    /**
     * 获取TermExtDO
     * @param termExtLogDOS 扩展日志
     * @param termId tcId
     * @param eventType 日志类型
     * @return TermExtLogDO
     */
    public TermExtLogDO getTermExtLogDO(LoanEventEnum eventType,
                                        List<TermExtLogDO> termExtLogDOS,
                                        String termId){
        if(CollectionUtils.isEmpty(termExtLogDOS)){
            return null;
        }
        List<TermExtLogDO> filterTermExtList = termExtLogDOS.stream()
                .filter(termExtDO -> termExtDO.getAdjustType().equals(eventType.name()))
                .filter(termExtDO -> termExtDO.getTermId().equals(termId))
                .collect(Collectors.toList());
        Assert.assertEquals(1,filterTermExtList.size());
        return filterTermExtList.get(0);
    }

    /**
     * 获取TermExtDO
     * @param termExtLogDOS 扩展日志
     * @param termId tcId
     * @param eventType 日志类型
     * @return TermExtLogDO
     */
    public TermLogDO getTermLogDO(LoanEventEnum eventType,
                                  List<TermLogDO> termExtLogDOS,
                                        String termId){
        if(CollectionUtils.isEmpty(termExtLogDOS)){
            return null;
        }
        List<TermLogDO> filterTermExtList = termExtLogDOS.stream()
                .filter(termExtDO -> termExtDO.getAdjustType().equals(eventType))
                .filter(termExtDO -> termExtDO.getTermId().equals(termId))
                .collect(Collectors.toList());
        Assert.assertEquals(1,filterTermExtList.size());
        return filterTermExtList.get(0);
    }
}
