package cn.caijiajia.fundcore.bo.cert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件申请配置
 *
 * @author wanweiying
 * @className CertFileApplyConfigBo
 * @date 2025/10/23 14:06
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertFileApplyConfigBo {

    /**
     * 申请数据路径
     */
    private String ossFilePath;

    /**
     * 申请文件行模版
     */
    private String fileLineTemplate;

    /**
     * 申请文件名模版
     */
    private String fileNameTemplate;

    /**
     * 申请文件路径模版
     */
    private String filePathTemplate;

    /**
     * 产品编码
     */
    private String productCode;

    /**
     * 产品编号
     */
    private String channelNo;

    /**
     * 结果文件路径
     */
    private String ossResultFilePath;

    /**
     * 申请日期偏移量 默认D-1 dp分区日期
     */
    private Integer applyOffsetDay;

    /**
     * 申请结果处理日期偏移量 默认D-2 资方D日处理D-1申请文件
     */
    private Integer applyResultOffsetDay;
}
