package cn.caijiajia.customercenter.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 联系方式类型
 *
 * @author 林选伟
 * @date 2024/5/6 14:16
 */
@AllArgsConstructor
@Getter
public enum MobileTypeEnum {
    REIGSTER("注册号码"),
    AUDIT("审核号码"),
    APPLY("申请号码"),
    BIND_CARD("绑卡号码"),
    COMMON_USE("常用号码"),
    WORK_COMPANY("单位号码"),
    FAMILY("家庭号码"),
    BACKUP("备用号码"),
    OTHER("其他未知场景");

    // 描述
    private final String desc;
}
