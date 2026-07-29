package cn.caijiajia.hbloandeal.aspect;

/**
 * 借款5.0方法调用耗时枚举
 *
 * @author gyk
 * @date 2024/08/07 10:32 AM
 */
public enum CostTimeType {

    INTERVAL("方法调用耗时");

    CostTimeType(String caption){
        this.caption = caption;
    }

    private String caption;
}
