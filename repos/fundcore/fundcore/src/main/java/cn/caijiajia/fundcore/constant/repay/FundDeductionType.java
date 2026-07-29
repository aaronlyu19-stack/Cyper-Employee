package cn.caijiajia.fundcore.constant.repay;

/**
 * 资方扣款类型
 * @author zengxiaojie
 */

public enum FundDeductionType {

    SHARE_AGREEMENT_NO("共享协议号"),
    PROXY_OPERATION("代运营"),
    CARD("传给资方卡号进行扣款"),
    ;


    private String desc;


    FundDeductionType(String desc) {
        this.desc = desc;
    }
}
