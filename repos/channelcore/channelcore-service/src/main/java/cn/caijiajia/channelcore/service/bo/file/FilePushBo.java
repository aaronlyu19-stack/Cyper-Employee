package cn.caijiajia.channelcore.service.bo.file;

import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 文件上传请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/7/21
 */
@Getter
@Setter
public class FilePushBo {

    /**
     * 批次
     */
    private String batchNo;
    /**
     * 渠道
     */
    private String channel;
}
