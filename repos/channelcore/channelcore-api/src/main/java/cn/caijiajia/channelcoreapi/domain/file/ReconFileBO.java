package cn.caijiajia.channelcoreapi.domain.file;

import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <pre>
 * 对账文件业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/4/22
 */
@Getter
@Setter
@ToString
public class ReconFileBO {

    /**
     * 渠道
     */
    @NotEmpty(message = "channel不能为空")
    private String channel;
    /**
     * 批次号
     */
    @NotEmpty(message = "batchNo不能为空")
    private String batchNo;
    /**
     * 桶名
     */
    @NotEmpty(message = "bucketName不能为空")
    private String bucketName;
    /**
     * 文件地址
     */
    @NotNull(message = "fileNames不能为空")
    private List<String> fileNames;
    /**
     * 文件类型
     */
    @NotNull(message = "fileType不能为空")
    private TradeBatchFileType fileType;
    /**
     * 是否支持空文件上传
     */
    private Indicator supportEmptyFile;
    /**
     * 是否手动修复场景
     */
    private Indicator fixScene;
    /**
     * 文件分隔符
     */
    private String delimiter;

    /**
     * 协议是否直接传输，即添加完任务后，直接查询并传输协议
     */
    private Indicator contractDirectTransfer;

    /**
     * 批次处理数据量
     */
    private Integer limit = 500;
}
