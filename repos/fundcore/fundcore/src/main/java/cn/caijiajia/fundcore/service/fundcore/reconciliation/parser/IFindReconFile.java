package cn.caijiajia.fundcore.service.fundcore.reconciliation.parser;

import org.apache.poi.ss.formula.functions.T;

import java.util.List;

/**
 * Created by zhanghao on 2019/11/15.
 */
public interface IFindReconFile {
    String findReconFile(String dateStr, String type);

    List<T> parseFile(String fileStr, Class T);
}
