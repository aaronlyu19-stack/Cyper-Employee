package cn.caijiajia.loancore.dal.dao.impl.zhx.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.UpdateProvider;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 通用数据库操作接口
 *
 * @author zfl
 * @date 2025/3/8 18:00
 */

public interface BizBaseMapper<T> extends BaseMapper<T> {

    String UPDATED_AT = "`updated_at`";
    String JPA_VERSION = "`jpa_version`";
    String ID = "`id`";
    String UID = "`uid`";

    /**
     * 批量插入
     *
     * @param list      批量保存对象
     * @param tableName 表明
     * @param columns   列
     */
    @InsertProvider(type = BatchInsertProvider.class, method = "batchSaveSql")
    void batchInsert(@Param("list") List<Map<String, Object>> list, String tableName, List<String> columns);

    /**
     * 保存对象
     *
     * @param map       保存对象
     * @param tableName 表明
     * @param columns   列
     */
    @InsertProvider(type = BatchInsertProvider.class, method = "saveSql")
    @Options(useGeneratedKeys = true, keyProperty = "map.`id`", keyColumn = "id")
    Long insert(@Param("map") Map<String, Object> map, String tableName, List<String> columns);


    /**
     * 批量更新带乐观锁
     *
     * @param list      批量更新对象
     * @param tableName 表名
     * @return 更新数量
     */
    @UpdateProvider(type = BatchUpdateSqlProvider.class, method = "batchUpdateWithVersion")
    int batchUpdateWithVersion(@Param("list") List<Map<String, Object>> list, String tableName);

    /**
     * 批量插入SQL
     */
    class BatchInsertProvider {
        /**
         * 单条插入
         *
         * @param map       保存对象
         * @param tableName 表名
         * @param columns   列
         * @return sql
         */
        public String saveSql(@Param("map") Map<String, Object> map, String tableName, List<String> columns) {
            StringBuilder sql = new StringBuilder();
            sql.append("INSERT INTO ").append(tableName).append(" (");
            for (int i = 0; i < columns.size(); i++) {
                sql.append(columns.get(i));
                if (i < columns.size() - 1) {
                    sql.append(", ");
                }
            }
            sql.append(") VALUES (");
            for (int j = 0; j < columns.size(); j++) {
                sql.append("#{map.").append(columns.get(j)).append("}");
                if (j < columns.size() - 1) {
                    sql.append(", ");
                }
            }
            sql.append(");");
            return sql.toString();
        }

        /**
         * 批量插入
         *
         * @param list      批量保存对象
         * @param tableName 表名
         * @param columns   列
         * @return 插入数量
         */
        public String batchSaveSql(@Param("list") List<Map<String, Object>> list, String tableName, List<String> columns) {
            StringBuilder sql = new StringBuilder();
            sql.append("INSERT INTO ").append(tableName).append(" (");
            for (int i = 0; i < columns.size(); i++) {
                sql.append(columns.get(i));
                if (i < columns.size() - 1) {
                    sql.append(", ");
                }
            }
            sql.append(") VALUES ");
            for (int i = 0; i < list.size(); i++) {
                sql.append("(");
                for (int j = 0; j < columns.size(); j++) {
                    sql.append("#{list[").append(i).append("].").append(columns.get(j)).append("}");
                    if (j < columns.size() - 1) {
                        sql.append(", ");
                    }
                }
                sql.append(")");
                if (i < list.size() - 1) {
                    sql.append(", ");
                }
            }
            return sql.toString();
        }
    }

    /**
     * 批量更新SQL预计更新
     */
    class BatchUpdateSqlProvider {

        /**
         * 批量更新
         *
         * @param list      批量更新对象
         * @param tableName 表名
         * @return 更新数量
         */
        public String batchUpdateWithVersion(@Param("list") List<Map<String, Object>> list, String tableName) {
            StringBuilder sql = new StringBuilder();
            for (int i = 0; i < list.size(); i++) {
                String singleUpdate = buildSingleUpdate(list.get(i), tableName, i);
                sql.append(singleUpdate).append(";");
            }
            return sql.toString();
        }

        /**
         * 构建单个更新语句
         *
         * @param map       更新对象
         * @param tableName 表名
         * @param index     索引
         * @return 更新语句
         */
        private String buildSingleUpdate(Map<String, Object> map, String tableName, int index) {
            return new SQL() {{
                UPDATE(tableName);
                // 动态 SET 子句（排除空字段）
                map.forEach((key, value) -> {
                    switch (key) {
                        case ID:
                        case UPDATED_AT:
                            break;
                        case UID:
                            break;
                        case JPA_VERSION:
                            SET("jpa_version = jpa_version + 1");
                            break;
                        default:
                            if (value != null) {
                                SET(key + " = #{list[" + index + "]." + key + "}");
                            }
                            break;
                    }
                });
                // ~ 更新条件
                WHERE("id = #{list[" + index + "]." + ID + "}");
                if (Objects.nonNull(map.get(UID))) {
                    WHERE("uid = #{list[" + index + "]." + UID + "}");
                }
                if (Objects.nonNull(map.get(JPA_VERSION))) {
                    WHERE("jpa_version = #{list[" + index + "]." + JPA_VERSION + "}");
                }

            }}.toString();
        }
    }

}
