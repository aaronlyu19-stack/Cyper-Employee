package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 接口已删除
 *
 * @deprecated 接口已删除
 */
@Deprecated
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeamlessRouteReq {

    private  String uid;

    /**
     * 借款金额，一键贷参数
     */
    private Integer lendAmount;

    /**
     * 借款期数，一键贷参数
     */
    private Integer stage;

    /**
     * 借款渠道
     */
    private LendSourceCode lendSource;
    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 是否为一键贷二期
     */
    private Boolean ttNoCredit;

    /**
     * 是否为预借款
     */
    private Boolean preLoan;
}
