package cn.caijiajia.hbloandeal.common.enums;

/**
 * 借款试算页面-整合区组件公告展示位置每局
 *
 * @author 郭永康
 * @date 2024-07-13 11:34
 **/
public enum NoticePositionEnum {

    UP("上方"),

    DOWN("下方")
    ;

    private final String description;

    NoticePositionEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }

}
