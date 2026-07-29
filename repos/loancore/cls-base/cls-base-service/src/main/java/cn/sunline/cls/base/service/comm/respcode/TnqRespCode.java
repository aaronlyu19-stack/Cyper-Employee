package cn.sunline.cls.base.service.comm.respcode;

/**
 * <pre>
 * 查询接口响应数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
public enum TnqRespCode implements BaseRespCode {

    /**
     * 订单快照查询响应
     */
    TQLS_000("成功"),
    TQLS_001("用户id不能为空"),
    TQLS_002("订单号列表不能为空"),
    TQLS_003("快照类型不能为空"),
    TQLS_004("查询订单数超过限制"),

    ;

    private String desc;

    TnqRespCode(String desc) {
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
