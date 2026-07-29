package cn.caijiajia.repayengine.domain.bo.rebate.req;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 合并返现单
 *
 * @author GengZhuozhuo
 * @date 2021-06-10
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MergeRebateBillReq {

    /**
     * 退款申请流水号
     */
    private String bizSerial;

    private String uid;

    /**
     * 账号
     */
    private String payNo;

    /**
     * 账号类型 参考：{@link PayType}
     */
    private String payType;

    /**
     * 合并后退款金额
     */
    private Integer rebateMergeAmount;
    /**
     * 助贷主体
     */
    private String loanSubject;

}
