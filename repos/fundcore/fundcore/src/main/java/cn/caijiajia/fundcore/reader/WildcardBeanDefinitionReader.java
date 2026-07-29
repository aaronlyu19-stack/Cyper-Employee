package cn.caijiajia.fundcore.reader;

import cn.caijiajia.framework.exceptions.CjjServerException;
import org.apache.commons.lang3.StringUtils;
import org.apache.tools.ant.filters.StringInputStream;
import org.springframework.beans.factory.BeanDefinitionStoreException;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.xml.XmlBeanDefinitionReader;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.PlaceholdersResolver;
import org.springframework.boot.context.properties.bind.PropertySourcesPlaceholdersResolver;
import org.springframework.core.io.Resource;
import org.springframework.util.StreamUtils;
import org.xml.sax.InputSource;

import java.io.IOException;
import java.nio.charset.Charset;

public class WildcardBeanDefinitionReader extends XmlBeanDefinitionReader {
    private static final Bindable fundList = Bindable.listOf(String[].class);

    /**
     * Create new XmlBeanDefinitionReader for the given bean factory.
     *
     * @param registry the BeanFactory to load bean definitions into,
     *                 in the form of a BeanDefinitionRegistry
     */
    public WildcardBeanDefinitionReader(BeanDefinitionRegistry registry) {
        super(registry);
    }


    @Override
    protected int doLoadBeanDefinitions(InputSource inputSource, Resource resource) throws BeanDefinitionStoreException {
        PlaceholdersResolver placeholdersResolver = new PropertySourcesPlaceholdersResolver(getEnvironment());
        String encoding = inputSource.getEncoding();
        Charset charset;
        if (StringUtils.isBlank(encoding)) {
            charset = Charset.defaultCharset();
        } else {
            charset = Charset.forName(encoding);
        }
        String newXml;
        try {
            String xml = StreamUtils.copyToString(inputSource.getByteStream(), charset);
            newXml = (String) placeholdersResolver.resolvePlaceholders(xml);
        } catch (IOException e) {
            throw new CjjServerException(1001, "读取通配符文件:" + resource.getDescription());
        }
        StringInputStream stringInputStream = new StringInputStream(newXml, charset.name());
        InputSource inputSourceCopy = new InputSource(stringInputStream);
        return super.doLoadBeanDefinitions(inputSourceCopy, resource);
    }
}
