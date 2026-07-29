package cn.caijiajia.fundcore.enums;

/**
 * 转存方式枚举
 *
 * @author chenyeting
 */
public enum TransferTypeEnum {
    F2S("fileGw转存到s3"), S2S("s3转存到s3");

    String desc;

    TransferTypeEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }}
