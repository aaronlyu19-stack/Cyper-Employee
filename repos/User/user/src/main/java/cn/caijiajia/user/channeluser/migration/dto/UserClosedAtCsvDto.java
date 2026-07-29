package cn.caijiajia.user.channeluser.migration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户关闭账户CSV数据传输对象
 *
 * @author : claude
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserClosedAtCsvDto {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 关闭时间
     */
    private String closedAt;

    /**
     * 从CSV行解析
     *
     * @param line CSV行内容 (格式: uid,closedAt)
     * @return UserClosedAtCsvDto对象, 解析失败返回null
     */
    public static UserClosedAtCsvDto parseLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        // 去除BOM头(如果存在)
        if (line.startsWith("\uFEFF")) {
            line = line.substring(1);
        }

        String[] fields = line.split(",");
        if (fields.length != 2) {
            return null;
        }

        String uid = removeQuotes(fields[0].trim());
        String closedAt = removeQuotes(fields[1].trim());

        if (uid.isEmpty() || closedAt.isEmpty()) {
            return null;
        }

        return new UserClosedAtCsvDto(uid, closedAt);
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