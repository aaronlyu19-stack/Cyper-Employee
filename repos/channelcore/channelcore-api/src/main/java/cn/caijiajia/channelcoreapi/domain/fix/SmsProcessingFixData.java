package cn.caijiajia.channelcoreapi.domain.fix;

import cn.caijiajia.channelcoreapi.domain.ExternalData;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotEmpty;
import java.time.temporal.ChronoUnit;

/**
 * <pre>
 * 短信验证失败卡单修复参数
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/8/19
 */
@Getter
@Setter
@ToString
public class SmsProcessingFixData extends ExternalData {

    /**
     * 渠道
     */
    @NotEmpty(message = "渠道不能为空")
    private String channel;
    /**
     * 修数开始时间与当前时间差值
     */
    private Integer startDiff;
    /**
     * 修数结束时间与当前时间差值
     */
    private Integer endDiff;
    /**
     * 时间单位
     */
    private ChronoUnit unit;
}
