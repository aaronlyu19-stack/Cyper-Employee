package cn.caijiajia.fundcore.service.fundcore.file.parser;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Created by wangzhiwei on 2020/1/16.
 */
@Slf4j
@Component
public class FileParserFactory implements ApplicationContextAware {

    private final static Map<String, IFileParserDelegator> FILE_PARSER_DELEGATOR_MAP_MAP = new ConcurrentHashMap<>();

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, IFileParserDelegator> fileParsers = applicationContext.getBeansOfType(IFileParserDelegator.class);
        fileParsers.values().forEach(fileParser -> FILE_PARSER_DELEGATOR_MAP_MAP.putIfAbsent(fileParser.getBank(), fileParser));
    }

    public List<String> doParseFile(String bank, String fileStr) {
        return Optional.ofNullable(FILE_PARSER_DELEGATOR_MAP_MAP.get(bank))
                .map(service -> service.parseFile(fileStr)).orElse(null);
    }
}
