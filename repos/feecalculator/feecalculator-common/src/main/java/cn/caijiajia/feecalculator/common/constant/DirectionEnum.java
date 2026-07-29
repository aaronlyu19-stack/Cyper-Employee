package cn.caijiajia.feecalculator.common.constant;

/**
 * @author zhangxin
 * @date 2019-07-16 16:59
 */
public enum  DirectionEnum {

    DOWN("调减"),
    UP("调增");

    private String desc;

    DirectionEnum(String desc){
        this.desc = desc;
    }
}
