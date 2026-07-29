package cn.caijiajia.fundcore.enums;

/**
 * 是否授信许可
 *
 * @Author wangjingyuan
 * @Date 2019-10-25 19:27
 * @Version 1.0
 **/
public enum CreditAccessEnum {
    // 可授信
    ACCESS,
    // 不可授信
    UNACCESS,
    // 授信存疑
    UNKNOWN,
    // 直接去查询授信额度
    QUERY_LIMIT

}
