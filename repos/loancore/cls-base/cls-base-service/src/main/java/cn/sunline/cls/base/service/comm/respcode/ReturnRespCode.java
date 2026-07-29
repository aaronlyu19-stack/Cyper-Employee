package cn.sunline.cls.base.service.comm.respcode;

/**
 * <pre>
 * 退货接口响应数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
public enum ReturnRespCode implements BaseRespCode {

    /**
     * 退货校验
     */
    RENO_001("分明扩展对象不存在"),
    /**
     * 退货后分期余额成分平衡校验异常
     */
    RENO_002("退货后分期余额成分平衡校验异常"),
    /**
     * 退货后分期扩展余额成分平衡校验异常
     */
    RENO_003("退货后分期扩展余额成分平衡校验异常"),

    ;

    private String desc;

    ReturnRespCode(String desc) {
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
