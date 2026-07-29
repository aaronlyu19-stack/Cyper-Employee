package cn.caijiajia.channelcore.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 渠道代扣提交响应
 *
 * @author liuchenglong
 * @date 2025-10-15 11:20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeDeductSubmitResponse extends BaseChannelcoreapiResp {

    /**
     * 渠道代扣流水号
     */
    private String deductSerial;

    /**
     * 提交状态：S-提交成功，F-提交失败；
     */
    private String submitStatus;
}
