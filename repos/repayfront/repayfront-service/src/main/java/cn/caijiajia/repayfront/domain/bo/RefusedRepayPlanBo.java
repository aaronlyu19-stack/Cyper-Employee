package cn.caijiajia.repayfront.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by zengxiaojie on 2019/7/1.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefusedRepayPlanBo {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 资金方
     */
    private String assetId;

    /**
     * 所属资方
     */
    private String bank;

    /**
     * 分期号
     */
    private String planNo;

    /**
     * 置灰code
     */
    private int code;

    /**
     * 置灰信息
     */
    private String msg;

    /**
     * 置灰标记
     */
    private String tag;

}
