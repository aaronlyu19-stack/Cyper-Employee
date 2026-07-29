package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.form.LendForm;
import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Created by huangshimin on 2019-07-08.
 */
@Getter
@Setter
@Builder
public class RepayApplyInfoBo {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 支持的资方类型
     */
    private String bank;

    /**
     * 还款申请号
     */
    private String repayNo;

    /**
     * 体系化取数结果
     */
    private JSONObject dataJson;
}
