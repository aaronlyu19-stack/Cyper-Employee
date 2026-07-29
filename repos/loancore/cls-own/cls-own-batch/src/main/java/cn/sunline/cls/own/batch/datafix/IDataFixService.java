package cn.sunline.cls.own.batch.datafix;

import cn.sunline.cls.infrastructure.shared.model.DataMigrateDetail;

/**
 * <pre>
 * 数据修复服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/30
 */
public interface IDataFixService {
    // DP中null值
    String DP_NULL = "\\N";

    /**
     * dp中null值转null
     * @param val  待转换的值
     * @return  转换后结果
     */
    default String nullStr(String val) {
        return val.equals(DP_NULL) ? null : val;
    }


    /**
     * 执行数据修复
     * @param dataMigrateDetail
     */
    void doFix(DataMigrateDetail dataMigrateDetail);
}
