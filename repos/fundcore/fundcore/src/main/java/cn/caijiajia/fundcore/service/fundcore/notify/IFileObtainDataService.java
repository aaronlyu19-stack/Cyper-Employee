package cn.caijiajia.fundcore.service.fundcore.notify;

import com.alibaba.fastjson.JSONObject;

import java.util.Map;

/**
 * @Author wangjingyuan
 * @Date 2019-09-07 16:50
 * @Version 1.0
 **/
public interface IFileObtainDataService {

    /**
     * 获取资方文件传输数据
     *
     * @param type
     * @param exts
     * @return
     */
    JSONObject getDataJson(String type, Map<String, Object> exts);
}
