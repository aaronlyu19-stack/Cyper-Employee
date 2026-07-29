package cn.caijiajia.hbloandeal.aspect;

/**
 *  切面业务类型
 */
public enum SliceType {

    INTERVAL("方法调用耗时"),DEFAULT("测试默认类型");

    SliceType(String caption){
        this.caption = caption;
    }

    private String caption;
}
