package cn.caijiajia.fundcore.bo.fundcorebo;

import lombok.*;

import java.util.List;

/**
 * 标准协议补传BO
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class CommonContractAndImageBo {

    /**
     * 资方
     */
    private String bank;

    /**
     * 动作执行阶段（CREDIT、LEND）
     */
    private String bizSupport;

    /**
     * 动作执行时间前后（BEFORE、AFTER）
     */
    private String timePhase;

    /**
     * 排除场景
     */
    private String excludeScene;

    /**
     * 不需要生成协议
     */
    private boolean notGenerateContract;

    /**
     * 是否需要上传协议
     */
    private boolean isUploadContract;

    /**
     * 是否需要上传影像件
     */
    private boolean isUploadImage;

    /**
     * 订单列表
     */
    private List<String> orderList;

    /**
     * OSS路径
     */
    private String ossPath;

    /**
     * OSS路径
     */
    private String ossBucket;

}