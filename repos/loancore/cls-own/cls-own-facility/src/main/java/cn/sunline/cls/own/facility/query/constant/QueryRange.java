package cn.sunline.cls.own.facility.query.constant;

import lombok.Getter;

/**
 * <pre>
 * 订单查询范围
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/11
 */
@Getter
public enum QueryRange {

    /**
     * 借据条数，只返回count，不返回loan数据
     */
    LC,
    /**
     * 合同
     */
    C,
    /**
     * 合同+借据
     */
    L,
    /**
     * 合同+借据+期供
     */
    T,
    /**
     * 合同+借据+期供
     */
    B,
    ;

    /**
     * 是否查询订单
     *
     * @return
     */
    public boolean queryLoan() {
        return L.equals(this) || T.equals(this) || B.equals(this);
    }

    /**
     * 是否查询分期
     *
     * @return
     */
    public boolean queryPlan() {
        return T.equals(this) || B.equals(this);
    }

}
