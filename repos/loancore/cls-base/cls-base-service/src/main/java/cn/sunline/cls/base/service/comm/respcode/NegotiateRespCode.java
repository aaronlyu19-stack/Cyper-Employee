package cn.sunline.cls.base.service.comm.respcode;


/**
 * <pre>
 * 工单调账响应数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/7/19
 */
public enum NegotiateRespCode implements BaseRespCode {

    // ------------ 协商还款校验 -----------------
    /**
     * 协商还款订单金额自平衡校验
     */
    XSHK_001("negotiate loan amt check error"),
    /**
     * 协商还款分期金额自平衡校验
     */
    XSHK_002("negotiate plan amt check error");

    private String desc;

    NegotiateRespCode(String desc) {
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
