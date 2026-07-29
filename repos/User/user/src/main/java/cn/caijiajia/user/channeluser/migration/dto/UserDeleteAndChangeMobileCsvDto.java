package cn.caijiajia.user.channeluser.migration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户UID迁移CSV数据传输对象
 * 处理正常UID（需要更新手机号）和异常UID（需要删除）
 *
 * @author : claude
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDeleteAndChangeMobileCsvDto {

    /**
     * 正常用户ID（需要更新手机号）
     */
    private String uid;

    /**
     * 异常用户ID1（需要删除）
     */
    private String uid1;

    /**
     * 异常用户ID2（需要删除）
     */
    private String uid2;

    /**
     * 手机号(当异常用户都不存在时使用)
     */
    private String mobile;

    /**
     * 从CSV行解析
     *
     * @param line CSV行内容 (格式: uid,uid1,uid2,mobile)
     * @return UserUidMigrationCsvDto对象, 解析失败返回null
     */
    public static UserDeleteAndChangeMobileCsvDto parseLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        // 去除BOM头(如果存在)
        if (line.startsWith("\uFEFF")) {
            line = line.substring(1);
        }

        String[] fields = line.split(",");
        if (fields.length != 4) {
            return null;
        }

        String uid = removeQuotes(fields[0].trim());
        String uid1 = removeQuotes(fields[1].trim());
        String uid2 = removeQuotes(fields[2].trim());
        String mobile = removeQuotes(fields[3].trim());

        // uid不能为空,但uid1、uid2和mobile可以为空
        if (uid.isEmpty()) {
            return null;
        }

        UserDeleteAndChangeMobileCsvDto dto = new UserDeleteAndChangeMobileCsvDto();
        dto.setUid(uid);
        dto.setUid1(uid1);
        dto.setUid2(uid2);
        dto.setMobile(mobile);
        return dto;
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