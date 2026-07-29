package cn.caijiajia.lendengine.service.s3service;

import cn.caijiajia.awsservice.S3JsonStoreMapper;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @Auther: handian
 * @Date: 2021/1/4 2:07 下午
 * @Description:
 */
@Service
public class S3JsonStoreService {

    private static final String OSS_JSON_KEY = "key";
    private static final String OSS_JSON_DATA_KEY = "data";

    @Autowired
    private S3JsonStoreMapper s3JsonStoreMapperLeCommon;

    /**
     * 插入对象
     *
     * @param data      数据列表
     * @param tableName 表名
     * @param key       唯一标识
     */
    public String insert(Object data, String tableName, String key) {
        if (data == null) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(OSS_JSON_DATA_KEY, data);
        jsonObject.put(OSS_JSON_KEY, key);
        s3JsonStoreMapperLeCommon.insert(jsonObject, tableName, OSS_JSON_KEY);
        return key;
    }

    /**
     * 获取对象
     *
     * @param tableName 表名
     * @param key       唯一标识
     * @param type      对象类型
     */
    public <T> T getObject(String tableName, String key, Class<T> type) {
        JSONObject jsonObject = s3JsonStoreMapperLeCommon.getJson(tableName, key);
        if (jsonObject != null) {
            return jsonObject.getObject(OSS_JSON_DATA_KEY, type);
        }
        return null;
    }

}
