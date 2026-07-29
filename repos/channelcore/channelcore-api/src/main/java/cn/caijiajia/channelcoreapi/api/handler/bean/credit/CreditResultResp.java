package cn.caijiajia.channelcoreapi.api.handler.bean.credit;

import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <pre>
 * 进件申请响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditResultResp extends CreditLimitQueryResp {

    private static final long serialVersionUID = -8993807006492705063L;
    /**
     * 授信状态
     */
    private String creditStatus;

    /**
     *  授信冷静期后的可申请时间
     */
    private LocalDateTime nextApplyTimeAfterReject;

    /**
     * 渠道个性化扩展参数
     */
    private CreditApplyReq.CreditApplyChannelExtendFacts creditApplyExtendFacts;
}
