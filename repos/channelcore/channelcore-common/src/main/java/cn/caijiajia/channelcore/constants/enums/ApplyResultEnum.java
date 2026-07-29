package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;

/**
 * 矩阵审核状态
 *
 * @author weiguangshuai
 * @date 2022/8/31 18:15
 */
@AllArgsConstructor
public enum ApplyResultEnum {
    NOT_FUND("未找到用户信息"),
    CREATED("已创建"),
    AUDITING("审核中"),
    ACCEPTED("审核通过"),
    DENIED("审核拒绝");
    private final String desc;

    /**
     * 根据名称获取审计结果枚举
     *
     * @param name 审计结果的名称
     * @return 对应的AuditResultEnum枚举值如果找不到匹配的名称，返回AUDITING
     */
    public static ApplyResultEnum getAuditResult(String name){
        // 遍历AuditResultEnum的所有值
        for (ApplyResultEnum value : ApplyResultEnum.values()) {
            // 比较枚举名称和传入的名称是否一致
            if(value.name().equals(name)){
                // 如果一致，返回对应的枚举值
                return value;
            }
        }
        // 如果没有找到匹配的名称，返回AUDITING
        return AUDITING;
    }

    /**
     * 判断给定的状态名称是否为最终状态
     * 最终状态是指状态名称为ACCEPTED或DENIED，这两个状态是预定义的，代表了处理结果的有效状态
     *
     * @param name 待检查的状态名称
     * @return 如果给定的状态名称是最终状态，则返回true；否则返回false
     */
    public static boolean isFinalStatus(String name){
        return ACCEPTED.name().equals(name) || DENIED.name().equals(name);
    }
}
