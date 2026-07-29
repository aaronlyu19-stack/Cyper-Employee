package cn.caijiajia.repayengine.domain.bo.rebate.resp;


import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Builder
@Getter
@Setter
public class RebateInvokerResponse {

    /**
     * 退款状态
     */
    private RebateStatus rebateStatus;
    /**
     * 退款结果描述信息
     */
    private String rebateDesc;
    /**
     * 返现成功时间
     */
    private Date rebateTime;
    
}
