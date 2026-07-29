package cn.caijiajia.channelcore.service.bo.file;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 对账文件相关对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/7/21
 */
@Getter
@Setter
@ToString
public class ReconFileBO {

    /**
     * 批次
     */
    private String batchNo;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 对账文件类型
     */
    private String tradeFileType;
    /**
     * 分隔符
     */
    private String delimiter;
    /**
     * 渠道是否支持空文件
     */
    private String supportEmptyFile;
}
