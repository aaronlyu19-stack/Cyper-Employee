package cn.caijiajia.repayengine.domain.bo.rebate.req;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 查询返现结果
 *
 * @author GengZhuozhuo
 * @date 2021-06-10
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryRebateBillResultReq {

    /**
     * 退款申请流水号
     */
    private String incomeSerialNo;
    private String uid;

    /**
     * 账号
     */
    private String payNo;

    /**
     * 账号类型 参考：{@link PayType}
     */
    private String payType;

}
