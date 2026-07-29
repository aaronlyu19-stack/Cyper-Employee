package cn.caijiajia.fundcore.bo.common;

import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PreLendCheckBo {
    /**
     * 申请流水号
     */
    private String applyNo;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 借据号
     */
    private String loanNo;

    /**
     * 支持的资方类型
     */
    private String bank;

    /**
     * 资产ID
     */
    private String assetId;

    /**
     * 体系化取数结果
     */
    private JSONObject dataJson;


}
