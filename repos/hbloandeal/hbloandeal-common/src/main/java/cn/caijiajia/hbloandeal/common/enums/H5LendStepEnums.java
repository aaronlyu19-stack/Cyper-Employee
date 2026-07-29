package cn.caijiajia.hbloandeal.common.enums;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/2/24 下午2:01
 */
public enum H5LendStepEnums {
    COMPLETE_LEND_INFO("填写借款信息"),
    CONFIRM_LEND("确认借款");

    private String describe;

    H5LendStepEnums(String describe) {
        this.describe = describe;
    }

    public String getDescribe() {
        return describe;
    }
}
