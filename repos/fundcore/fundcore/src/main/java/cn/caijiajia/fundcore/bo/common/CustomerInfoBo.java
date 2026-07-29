package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.form.LendForm;
import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CustomerInfoBo {
    /**
     * 用户ID
     */
    private String uid;

    /**
     * 放款订单号
     */
    private String orderNo;

    /**
     * 支持的资方类型
     */
    private String bank;

    /**
     * 申请号
     */
    private String applyNo;
    /**
     * lendForm
     */
    private LendForm lendForm;
    /**
     * 体系化取数结果
     */
    private JSONObject dataJson;
}
