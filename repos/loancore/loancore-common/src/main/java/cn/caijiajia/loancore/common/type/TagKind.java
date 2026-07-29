package cn.caijiajia.loancore.common.type;


/**
 * @author gaomeiling
 */
public enum TagKind {

    /**
     * 过程标
     */
    P,
    /**
     * 处置标
     */
    H,
    /**
     * 核销标
     */
    W,
    /**
     * 获取标
     */
    O;

    /**
     * 获取TagKind
     * @param str 传入参数
     * @return TagKind
     */
    public static TagKind valueFrom(String str){
        for (TagKind value : values()) {
            if (value.name().equals(str)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 获取TagKind
     * @param statusComponentType 状态组件类型
     * @return TagKind
     */
    public static TagKind getTagKind(StatusComponentType statusComponentType){
        for (TagKind value : values()) {
            if (value.name().equals(statusComponentType.name())) {
                return value;
            }
        }
        return null;
    }

}
