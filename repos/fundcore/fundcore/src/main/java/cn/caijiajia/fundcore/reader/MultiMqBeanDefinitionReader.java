package cn.caijiajia.fundcore.reader;

import cn.caijiajia.framework.exceptions.CjjServerException;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.tools.ant.filters.StringInputStream;
import org.springframework.beans.factory.BeanDefinitionStoreException;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.xml.XmlBeanDefinitionReader;
import org.springframework.boot.context.properties.bind.*;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.Resource;
import org.springframework.util.StreamUtils;
import org.xml.sax.InputSource;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Map;

public class MultiMqBeanDefinitionReader extends XmlBeanDefinitionReader {
    private static final Bindable<String[]> FUND_LIST = Bindable.of(String[].class);
    private static final String WILDCARD_NAME = "fundcore.wildcard";
    private static final String NAME = "wildcardMq";

    /**
     * Create new XmlBeanDefinitionReader for the given bean factory.
     *
     * @param registry the BeanFactory to load bean definitions into,
     *                 in the form of a BeanDefinitionRegistry
     */
    public MultiMqBeanDefinitionReader(BeanDefinitionRegistry registry) {
        super(registry);
    }

    @Override
    protected int doLoadBeanDefinitions(InputSource inputSource, Resource resource) throws BeanDefinitionStoreException {
        Map<String, Object> stringStringMap = Maps.newHashMap();
        BindResult<String[]> bind = Binder.get(getEnvironment()).bind("fundcore.v2.mq.fund", FUND_LIST);
        String[] fund = bind.orElse(new String[0]);
        ConfigurableEnvironment environment = (ConfigurableEnvironment) getEnvironment();
        MapPropertySource mapPropertySource = new MapPropertySource(NAME, stringStringMap);
        PlaceholdersResolver placeholdersResolver = new PropertySourcesPlaceholdersResolver(getEnvironment());
        Pair<String, Charset> extract = extract(inputSource, resource);
        environment.getPropertySources().addLast(mapPropertySource);
        Integer count = 0;
        for (String fundName : fund) {
            stringStringMap.put(WILDCARD_NAME, fundName);
            StringInputStream stringInputStream = new StringInputStream(replace(extract.getLeft(),
                    placeholdersResolver), extract.getRight().name());
            InputSource inputSourceCopy = new InputSource(stringInputStream);
            count += super.doLoadBeanDefinitions(inputSourceCopy, resource);
        }
        environment.getPropertySources().remove(NAME);
        //处理多数据验
        return count;
    }


    private String replace(String xml, PlaceholdersResolver placeholdersResolver) {

        return (String) placeholdersResolver.resolvePlaceholders(xml);
    }

    private Pair<String, Charset> extract(InputSource inputSource, Resource resource) {
        String encoding = inputSource.getEncoding();
        Charset charset;
        if (StringUtils.isBlank(encoding)) {
            charset = Charset.defaultCharset();
        } else {
            charset = Charset.forName(encoding);
        }
        try {
            return Pair.of(StreamUtils.copyToString(inputSource.getByteStream(), charset), charset);
        } catch (IOException e) {
            throw new CjjServerException(1001, "读取通配符文件:" + resource.getDescription());
        }
    }
}
