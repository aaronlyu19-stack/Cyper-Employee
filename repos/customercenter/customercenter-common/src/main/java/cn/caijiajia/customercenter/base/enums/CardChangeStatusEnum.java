package cn.caijiajia.customercenter.base.enums;

/**
 * 卡变更操作结果状态
 *
 * @author 黄昊
 * @date 2024/5/1 12:00 PM
 */
public enum CardChangeStatusEnum {

    SUCCESS("成功"), FAIL("失败");

    private final String desc;

    CardChangeStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
