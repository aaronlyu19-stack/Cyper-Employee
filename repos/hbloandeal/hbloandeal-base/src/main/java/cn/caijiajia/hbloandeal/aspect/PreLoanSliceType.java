package cn.caijiajia.hbloandeal.aspect;

/**
 *  切面业务类型
 */
public enum PreLoanSliceType {

    INTERVAL("方法调用耗时");

    PreLoanSliceType(String caption){
        this.caption = caption;
    }

    private String caption;
}
