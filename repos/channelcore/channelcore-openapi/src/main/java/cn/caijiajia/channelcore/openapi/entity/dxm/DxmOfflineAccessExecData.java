package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.Data;

/**
 * 度小满离线撞库执行数据
 *
 * @author liuchenglong
 * @date 2025-05-26 10:39
 */
@Data
public class DxmOfflineAccessExecData {

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 限制条数
     */
    private Integer limit = 1000;

    /**
     * 类型
     */
    private String type;

    public static final String UPLOAD = "upload";
    public static final String DOWNLOAD = "download";
}
