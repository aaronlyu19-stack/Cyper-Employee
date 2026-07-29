package cn.sunline.cls.base.service.comm.respcode;

/**
 * <pre>
 * 还款入账接口响应数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
public enum RepayRespCode implements BaseRespCode {

    /**
     * 还款校验
     */
    REIC_001("入账试算分期对象不存在"),
    REIC_002("入账试算分期扩展对象不存在"),

    ;

    private String desc;

    RepayRespCode(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    @Override
    public String code() {
        return this.name();
    }

    @Override
    public String message() {
        return this.getDesc();
    }


}
