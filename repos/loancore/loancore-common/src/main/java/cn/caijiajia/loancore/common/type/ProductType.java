package cn.caijiajia.loancore.common.type;


/**
 * 产品配型
 *
 * @author wangtaotao
 */

public enum ProductType {
    /**
     * 订单制
     */
    D,
    /**
     * 账单制
     */
    Z
    ;

    /**
     * 判断产品是否账单制
     * @return
     */
    public static Indicator isStmt(ProductType productType) {
        return Z.equals(productType) ? Indicator.Y : Indicator.N;
    }
}
