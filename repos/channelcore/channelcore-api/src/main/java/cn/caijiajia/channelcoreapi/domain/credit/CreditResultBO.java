package cn.caijiajia.channelcoreapi.domain.credit;

import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyReq;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.joda.time.DateTime;

import java.time.LocalDateTime;

/**
 * <pre>
 * 授信结果业务务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditResultBO extends CreditLimitBO {

    /**
     * 授信状态
     */
    private CreditApplyStatus creditStatus;

    /**
     *  授信冷静期后的可申请时间
     */
    private LocalDateTime nextApplyTimeAfterReject;


    /**
     * 渠道个性化扩展参数
     */
    private CreditApplyReq.CreditApplyChannelExtendFacts creditApplyExtendFacts;

}
