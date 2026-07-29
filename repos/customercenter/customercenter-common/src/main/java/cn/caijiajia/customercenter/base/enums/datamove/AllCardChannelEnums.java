package cn.caijiajia.customercenter.base.enums.datamove;

/**
 * 数据迁移-所有卡绑定渠道bo
 *
 * @author 黄昊
 * @date 2024/6/27 3:58 PM
 */
public enum AllCardChannelEnums {
    BALANCE_TRANSFER, FUNDTT, P2P, ZDT, PPD, TCJR, VIVO, BRYC, WYD, DDJR, ELMAPI, ZAXD, JDJQ, TCKJ, TCFQ, SKZX, AQY, FQL, YQG, XYKD, DXM, NWD, YXH, KSQB, MSXJ, HTJR, HB, HELLO, RD_VIVO, KSJQ, JXH, LXJ;

    public static Boolean belongTo(String channel) {
        AllCardChannelEnums[] allCardChannelEnums = AllCardChannelEnums.values();
        for (AllCardChannelEnums enumValue : allCardChannelEnums) {
            if (enumValue.name().equals(channel)) {
                return true;
            }
        }
        return false;
    }
}
