package cn.caijiajia.channelcoreapi.domain.fix;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.ExternalData;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 融担额度恢复数据
 * 字段: channel-渠道, tradeBatchFileType-文件类型, batchNo-批次号
 * </pre>
 * Created by wangtaotao on 2025/11/7.
 */
@Getter
@Setter
@ToString(callSuper = true)
public class GuaranteeLimitRecoverData extends ExternalData {

    /**
     * 渠道
     */
    @NotEmpty(message = "渠道不能为空")
    private String channel;

    /**
     * 文件类型
     */
    @NotNull(message = "文件类型不能为空")
    private TradeBatchFileType tradeBatchFileType;

    /**
     * 批次号
     */
    private String batchNo;
}
