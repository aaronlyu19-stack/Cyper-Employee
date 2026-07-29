package cn.sunline.cls.own.batch.dataInit.impl;

import java.util.Map;

/**
 * @author zfl
 * @date 2023/6/5 10:18
 */
public interface DataInitInterface {

    void initData(Map<String, String> fileDatum);

    String getDealWithImpl();

}
