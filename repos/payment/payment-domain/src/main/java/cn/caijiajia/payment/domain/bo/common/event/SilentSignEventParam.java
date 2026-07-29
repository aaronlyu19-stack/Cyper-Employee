package cn.caijiajia.payment.domain.bo.common.event;

import cn.caijiajia.payment.common.enums.SilentSignEventTag;
import lombok.Data;

/**
 * 协议撞库事件参数
 * @version 1.0.0
 * @date 2021/11/22
 */
@Data
public class SilentSignEventParam {

    /**
     * 活动引擎任务批次号
     */
    private String batchCode;

    /**
     * 商户号
     */
    private String merchId;

    /**
     * 事件标记
     */
    private SilentSignEventTag eventTag;

    /**
     * 渠道方需要的签约文件名
     */
    private String fileName;

    /**
     * 发起签约前归档的文件路径
     */
    private String reqFilePath;

    /**
     * 下载签约结果后归档的文件路径
     */
    private String resFilePath;

    /**
     * 最小签约记录id
     */
    private Long minId;
    /**
     * 最大签约记录id
     */
    private Long maxId;

    /**
     * 当前事件期望签约的数量
     */
    private Integer expectCount;

    /**
     * 实际包含的签约记录数
     */
    private Integer actualCount;

}
