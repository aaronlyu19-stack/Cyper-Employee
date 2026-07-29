package cn.caijiajia.customercenter.base.enums;

/**
 * 联系人信息获取方式
 *
 * @author 付晓飞
 * @date 2024/5/27 4:38 下午
 */
public enum ContactSourceType {
//    R:通讯录获取,O:手填,T:推荐联系人
    R("通讯录获取"),
    O("手填"),
    T("推荐联系人"),
    ;

    ContactSourceType(String desc) {
        this.desc = desc;
    }

    /**
     * 描述
     */
    private final String desc;

}
