package cn.caijiajia.fundcore.service.fundcore.file.parser;

import java.util.List;

/**
 * Created by wangzhiwei on 2020/1/16.
 */
public interface IFileParserDelegator {
    List<String> parseFile(String fileStr);

    String getBank();
}
