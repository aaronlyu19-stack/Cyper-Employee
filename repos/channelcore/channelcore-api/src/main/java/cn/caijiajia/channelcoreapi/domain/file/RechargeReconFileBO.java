package cn.caijiajia.channelcoreapi.domain.file;

import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcoreapi.constants.contract.ContractSubScene;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import cn.hutool.core.map.MapBuilder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <strong> 账务回灌文件 </strong>
 *
 * @author shaowei.duan
 * @date 2025-06-10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RechargeReconFileBO extends BaseBO {
    /**
     * 渠道
     */
    @NotEmpty(message = "channel不能为空")
    private String channel;
    /**
     * 批次号
     * <p>
     * 渠道-日期-序号(当手动修复序号+1)，例：RD_JSYH-20250601-1
     */
    @NotEmpty(message = "batchNo不能为空")
    private String batchNo;
    /**
     * 文件类型
     */
    private List<TradeBatchFileType> fileType;
    /**
     * 回传协议场景
     */
    private List<ContractSubScene> postbackContractScene;
    /**
     * 回传协议模版Code
     */
    private List<String> postbackContractTemplateCode = new ArrayList<String>();
    /**
     * 是否手动修复场景
     */
    private Indicator fixScene;
    /**
     * 分片总数
     */
    private int shardingTotal;
    /**
     * 分片索引，从0开始
     */
    private int shardingIndex;
    /**
     * 是否分片
     */
    private Indicator isSharding;
    /**
     * 回灌|回传
     * <p>
     * 回灌 （I）、回传（O）
     */
    @NotNull(message = "fileTransfer不能为空")
    private TradeBatchFileTransfer fileTransfer;
    /**
     * 文件网关配置
     */
    //@NotNull(message = "fileGwTransConfigur不能为空")
    private Map<TradeBatchFileType, FileGwTransConfigur> fileGwTransConfigur =
            MapBuilder.<TradeBatchFileType, FileGwTransConfigur>create()
                    .put(TradeBatchFileType.CONTRACT_FILE, new FileGwTransConfigur())
                    .put(TradeBatchFileType.CREDIT_CONTRACT_FILE, new FileGwTransConfigur())
                    .put(TradeBatchFileType.COMPENSATE_FILE, new FileGwTransConfigur())
                    .put(TradeBatchFileType.REPAY_PLAN_FILE, new FileGwTransConfigur())
                    .put(TradeBatchFileType.CREDIT_FILE, new FileGwTransConfigur())
                    .put(TradeBatchFileType.REPAY_FILE, new FileGwTransConfigur())
                    .put(TradeBatchFileType.LEND_FILE, new FileGwTransConfigur())
                    .build();

    /**
     * 文件头
     */
    private Map<TradeBatchFileType, List<String>> fileHeader;

    /**
     * 手动修复数据指定开始时间
     */
    private LocalDateTime startDate;
    /**
     * OSS桶目录下返回最大执行分页数
     */
    private Integer ossMaxPageKeys = 300;

    /**
     * 手动修复数据指定结束时间
     */
    private LocalDateTime endDate;

    /**
     * <strong>文件网关配置</strong>
     *
     * @author shaowei.duan
     * @date 2025-06-11
     */
    @Getter
    @Setter
    @ToString
    @Accessors(chain = true)
    public static class FileGwTransConfigur {
        /**
         * 文件网关接口
         */
        private String interfaceId;
        /**
         * 目标文件地址
         */
        private String srcPath;
    }
}
