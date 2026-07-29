package cn.sunline.cls.base.service.comm.respcode;

/**
 * <pre>
 * 放款接口响应数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
public enum WithdrawRespCode implements BaseRespCode {

    // ------------ 放款校验 -----------------
    /**
     * 放款金额超限
     */
    WDCS_001("放款金额超限"),
    /**
     * 放款定价利率超限
     */
    WDCS_002("放款定价利率超限"),
    /**
     * 放款定价利率超限
     */
    WDCS_003("算费LPR配置为空"),

    // ------------ 放款入账校验 -----------------

    /**
     * 还款计划列表为空
     */
    PPSY_001("还款计划列表为空"),
    /**
     * 保费子成分为空
     */
    PPSY_002("保费子成分为空"),
    /**
     * 保费子成分金额不正确
     */
    PPSY_003("保费子成分金额不正确"),
    /**
     * 订单不支持amc但存在amc成分
     */
    PPSY_004("订单不支持amc但存在amc成分"),
    /**
     * amc成分金额不正确
     */
    PPSY_005("amc成分金额不正确"),

    ;

    private String desc;

    WithdrawRespCode(String desc) {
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
