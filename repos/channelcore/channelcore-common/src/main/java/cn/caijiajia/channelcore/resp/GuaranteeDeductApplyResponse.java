package cn.caijiajia.channelcore.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 渠道代扣申请响应
 *
 * @author liuchenglong
 * @date 2025-10-10 14:55
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeDeductApplyResponse extends BaseChannelcoreapiResp {

    /**
     * 渠道代扣流水号
     */
    private String deductSerial;

    /**
     * 扣款状态，S：扣款成功；F：扣款失败；P：扣款处理中
     */
    private String deductStatus;
}
