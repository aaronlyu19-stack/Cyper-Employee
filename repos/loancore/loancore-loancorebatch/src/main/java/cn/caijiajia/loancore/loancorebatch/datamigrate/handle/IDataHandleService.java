package cn.caijiajia.loancore.loancorebatch.datamigrate.handle;

import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import cn.caijiajia.loancore.utils.DefaultUtil;
import com.alibaba.fastjson.JSONObject;

import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/12/5 6:31 PM
 */
public interface IDataHandleService {

    /**
     * 执行数据处理
     * @param dataMigrateDetail 迁移数据
     */
    void handle(DataMigrateDetailDO dataMigrateDetail);

    /**
     * 数据转换，并将数据库字段转换为驼峰
     * @param str
     * @param clz
     * @return
     * @param <T>
     */
    default JSONObject transferObj(String str) {
        JSONObject loanJson = JSONObject.parseObject(str);
        // 数据库字段转换驼峰 & 去除空值
        JSONObject loanMap = new JSONObject();
        for (Map.Entry<String, Object> entry : loanJson.entrySet()) {
            if (DefaultUtil.nullStr(entry.getValue()) != null) {
                loanMap.put(ObjectUtil.toCamelStr(entry.getKey()), entry.getValue());
            }
        }
        return loanMap;
    }

    /**
     * 数据转换，并将数据库字段转换为驼峰
     * @param str
     * @param clz
     * @return
     * @param <T>
     */
    default <T> T transferObj(String str, Class<T> clz) {
        return JSONObject.parseObject(transferObj(str).toJSONString(), clz);
    }
}
