package cn.caijiajia.fundcore.service.fundcore.filetransform;

import cn.caijiajia.fundcore.Application;
import cn.caijiajia.fundcore.bo.filetransform.FileReTransBo;
import cn.caijiajia.fundcore.service.fundcore.converter.ConverterService;
import cn.caijiajia.fundcore.service.fundcore.filetransform.exception.FileReTransParseException;
import cn.caijiajia.fundcore.service.fundcore.filetransform.executor.DefaultChainExecutor;
import cn.caijiajia.fundcore.service.fundcore.filetransform.executor.FileTransExecutor;
import cn.caijiajia.fundcore.service.fundcore.filetransform.extactor.*;
import cn.caijiajia.fundcore.service.fundcore.filetransform.notifier.FileResultNotifier;
import cn.caijiajia.fundcore.service.fundcore.filetransform.parser.FileReTransParser;
import cn.caijiajia.fundcore.util.FundCoreUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ClassUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.OrderComparator;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

import static cn.caijiajia.fundcore.service.fundcore.filetransform.extactor.FileSourceExtractor.JSON_SERVICE;
import static cn.caijiajia.fundcore.service.fundcore.filetransform.extactor.FileSourceExtractor.S3_SERVICE;
import static cn.caijiajia.fundcore.service.fundcore.filetransform.extactor.FileSourceExtractor.STRING_SERVICE;

@Service
public class DefaultFileTransParser implements FileReTransParser, InitializingBean {
    @Autowired
    private ApplicationContext applicationContext;
    /**
     * 基于某些原因这个方式 只能支持beanName的映射
     */
    private Map <String, String> extractMap = new ConcurrentHashMap <>();

    private Map <String, Class <? extends FileSourceExtractor>> extractInitMap = new HashMap <>();


    @Override
    public FileSourceExtractor parserExtractor(FileReTransBo fileReTransBo) throws FileReTransParseException {
        String service = null;
        String source = fileReTransBo.getSource();
        if (StringUtils.isBlank(source)) {
            return null;
        }
        if (source.contains(":")) {
            int i = source.indexOf(":");
            service = source.substring(0, i).trim();
            source = source.substring(i+1, source.length());
        } else {
            if (source.startsWith("(") && source.endsWith(")")) {
                service = JSON_SERVICE;
            } else {
                service = STRING_SERVICE;
            }
        }

        return findFileSourceExtractor(service, source, fileReTransBo);
    }

    @Override
    public FileTransExecutor parserExecutor(FileReTransBo fileReTransBo) throws FileReTransParseException {
        DefaultChainExecutor defaultChainExecutor = new DefaultChainExecutor(applicationContext.getBean(ConverterService.class), applicationContext);
        defaultChainExecutor.parser(fileReTransBo.getExecWay());
        return defaultChainExecutor;
    }

    /**
     * TODO 还为实现 有需要的实现即可
     *
     * @param fileReTransBo
     * @return
     * @throws FileReTransParseException
     */
    @Override
    public FileResultNotifier parserNotifier(FileReTransBo fileReTransBo) throws FileReTransParseException {
        if (StringUtils.isBlank(fileReTransBo.getResultNoticeWay())) {
            return result -> null;
        }
        throw new UnsupportedOperationException();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        initExtract();
        refresh();
    }

    private void refresh() {
        Map <String, FileSourceExtractor> beansOfType = applicationContext.getBeansOfType(FileSourceExtractor.class);
        beansOfType.forEach((s, fileSourceExtractor) -> {
            ExtractorRegister annotation = AnnotationUtils.findAnnotation(fileSourceExtractor.getClass(), ExtractorRegister.class);
            String service;
            if (annotation == null) {
                //如果没有配置 这个注解 方式基于名字去配置
                service = FundCoreUtils.namedPrefix(fileSourceExtractor, "FileSourceExtractor");
            } else {
                service = annotation.value();
            }
            if (StringUtils.isNotBlank(service)) {
                //说明存在
                service=service.toLowerCase();
                String beanName = s;
                if (extractMap.containsKey(service)) {
                    String oldName = extractMap.get(service);
                    if (oldName.equals(s)) {
                        beanName = s;
                    } else {
                        beanName = compare(s, oldName);
                    }
                }
                ;
                extractMap.put(service, beanName);
            }
        });
    }

    /**
     * 比较规则 order顺序 order相同动态运行类在前
     *
     * @param newBean
     * @param oldBean
     * @return
     */
    private String compare(String newBean, String oldBean) {
        Object oldObject;
        Object newObject;
        try {
            oldObject = applicationContext.getBean(oldBean);
        } catch (BeansException e) {
            return newBean;
        }
        try {
            newObject = applicationContext.getBean(newBean);
        } catch (BeansException e) {
            return newBean;
        }
        int compare = new OrderComparator().compare(newObject, oldObject);
        if (compare >= 0) {
            return newBean;
        } else {
            return oldBean;
        }
    }

    private void initExtract() {
        extractInitMap.put(S3_SERVICE, DefaultS3FileSourceExtractor.class);
        extractInitMap.put(JSON_SERVICE, JsonObjectSourceExtractor.class);
        extractInitMap.put(STRING_SERVICE, StringSourceExtractor.class);
    }


    protected FileSourceExtractor findFileSourceExtractor(String service, String context, FileReTransBo fileReTransBo) throws FileReTransParseException {
        String beanName = extractMap.get(service);
        FileSourceExtractor bean;
        if (StringUtils.isNotBlank(beanName)) {
            bean = applicationContext.getBean(beanName, FileSourceExtractor.class);
        } else {
            Class <? extends FileSourceExtractor> beanClass = extractInitMap.get(service);
            if (beanClass != null) {
                bean = applicationContext.getAutowireCapableBeanFactory().createBean(beanClass);
            } else {
                if (fileReTransBo.getSource().contains(":")) {
                    bean = applicationContext.getAutowireCapableBeanFactory().createBean(URLFIleSourceExtractor.class);
                } else {
                    bean = null;
                }
            }
        }
        if (bean instanceof SettableFileSourceExtractor) {
            SettableFileSourceExtractor settableFileSourceExtractor = (SettableFileSourceExtractor) bean;
            if (settableFileSourceExtractor instanceof URLFIleSourceExtractor) {
              return   settableFileSourceExtractor.setSource(fileReTransBo.getSource());
            } else {
                return settableFileSourceExtractor.setSource(context);
            }
        }
        return bean;
    }

}
