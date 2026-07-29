package cn.caijiajia.user.channeluser.migration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户迁移CSV数据传输对象
 *
 * @author : claude
 * @date : 2025/10/29
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserMigrationCsvDto {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 渠道标识
     */
    private String channel;

    /**
     * 从CSV行解析
     *
     * @param line CSV行内容 (格式: uid,channel)
     * @return UserMigrationCsvDto对象, 解析失败返回null
     */
    public static UserMigrationCsvDto parseLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        String[] fields = line.split(",");
        if (fields.length != 2) {
            return null;
        }

        String uid = removeQuotes(fields[0].trim());
        String channel = removeQuotes(fields[1].trim());

        if (uid.isEmpty() || channel.isEmpty()) {
            return null;
        }

        return new UserMigrationCsvDto(uid, channel);
    }

    /**
     * 移除字符串两端的引号
     *
     * @param str 原始字符串
     * @return 移除引号后的字符串
     */
    private static String removeQuotes(String str) {
        if (str != null && str.length() >= 2) {
            if ((str.startsWith("\"") && str.endsWith("\"")) ||
                (str.startsWith("'") && str.endsWith("'"))) {
                return str.substring(1, str.length() - 1);
            }
        }
        return str;
    }
}
