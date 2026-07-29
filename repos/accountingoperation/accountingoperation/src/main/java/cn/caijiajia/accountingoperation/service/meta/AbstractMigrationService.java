package cn.caijiajia.accountingoperation.service.meta;

import cn.caijiajia.accountingoperation.datamarket.marketmapper.BcpCommonMapper;
import com.google.common.base.CaseFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.ibatis.mapping.ResultMap;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeansException;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Name: AbstractMigrationService<br>
 * Date: 2018/6/19<br>
 * Time: 下午4:49<br>
 *
 * @author yaocheng
 * @watch 数仓超市中表字段需要与ao中表字段一致。
 */
public abstract class AbstractMigrationService<T> implements ApplicationContextAware, InitializingBean {
    @Resource(name = "sqlSession0")
    protected SqlSessionTemplate sqlSession;
    @Autowired
    protected BcpCommonMapper bcpCommonMapper;
    protected ApplicationContext applicationContext;
    private Set<String> baseFields;
    private Class<T> beanType;
    private MigrationServiceConfig config;

    @Override
    public void afterPropertiesSet() {
        config = getConfig();
        Object mapper = applicationContext.getBean(config.getDstMapperBeanName());
        // https://stackoverflow.com/a/28762771/4680436
        List<ResultMap> resultMaps =
                sqlSession.getConfiguration().getMappedStatement(mapper.getClass().getInterfaces()[0].getName() + ".selectByExample").getResultMaps();
        // selectByExample 的第一个返回必然是带需要bean 的信息
        ResultMap resultMap = resultMaps.get(0);
        baseFields = resultMap.getMappedColumns().stream().map(s -> CaseFormat.UPPER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, s)).collect(Collectors.toSet());
        beanType = beanTypeFrom(resultMap);
    }

    @SuppressWarnings("unchecked")
    private Class<T> beanTypeFrom(ResultMap resultMap) {
        return (Class<T>) resultMap.getType();
    }

    public List<T> selectByDay(String day) {
        return toBeanList(bcpCommonMapper.selectByCriteria(day, config.getSrcTableName()));
    }

    public List<T> selectByDay(Date date) {
        // 格式是数仓那边的
        return selectByDay(dataMarketDateStringFrom(date));
    }

    public static String dataMarketDateStringFrom(Date date) {
        return DateFormatUtils.ISO_DATE_FORMAT.format(date);
    }

    protected abstract MigrationServiceConfig getConfig();


    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {

        this.applicationContext = applicationContext;
    }


    protected T toBean(Map<String, Object> props) {
        final T resp = BeanUtils.instantiateClass(beanType);
        final BeanWrapper beanWrapper = PropertyAccessorFactory.forBeanPropertyAccess(resp);
        for (Map.Entry<String, Object> entry : props.entrySet()) {
            final Object value = entry.getValue();
            if (value == null) {
                continue;
            }
            // column is underscore
            final String propertyName = CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, entry.getKey());
            if (baseFields.contains(propertyName)) {
                try {
                    beanWrapper.setPropertyValue(propertyName, value);
                } catch (BeansException e) {
                    if (beanWrapper.getPropertyType(propertyName).equals(Date.class)) {
                        beanWrapper.setPropertyValue(propertyName,DateTime.parse((String) value,DateTimeFormat.forPattern("yyyy-MM-dd")).toDate());
                    }
                }
            }
        }
        return resp;
    }

    protected List<T> toBeanList(Iterable<Map<String, Object>> mapList) {
        return StreamSupport.stream(mapList.spliterator(), false).map(this::toBean).collect(Collectors.toList());
    }

    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class MigrationServiceConfig {

        /**
         * accounting operation 这边的 mbg 生成的 mapper
         */
        @NonNull
        private String dstMapperBeanName;
        /**
         * datamarket 表名
         */
        @NonNull
        private String srcTableName;

    }
}
