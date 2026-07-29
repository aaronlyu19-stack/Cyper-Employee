package cn.sunline.cls.base.service.comm.respcode;


/**
 * <pre>
 * 工单调账响应数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/7/19
 */
public enum TxnAdjRespCode implements BaseRespCode {

    // ------------ 双保费校验 -----------------
    /**
     * 双保费调整入参校验错误
     */
    SGAJ_001("subGuar txnAdj param error");

    private String desc;

    TxnAdjRespCode(String desc) {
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
