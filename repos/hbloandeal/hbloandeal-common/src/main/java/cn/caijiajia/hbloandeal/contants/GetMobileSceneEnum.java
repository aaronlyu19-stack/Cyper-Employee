package cn.caijiajia.hbloandeal.contants;

/**
 * 获取手机号的场景
 * @author chenyeting
 * @date 20230601
 */
public enum GetMobileSceneEnum {
    ADD_DEBIT_CARD("添加储蓄卡"),
    RETRY_AUTH("重新认证卡");

    private String desc;

    GetMobileSceneEnum(String desc) {
        this.desc = desc;
    }
}
