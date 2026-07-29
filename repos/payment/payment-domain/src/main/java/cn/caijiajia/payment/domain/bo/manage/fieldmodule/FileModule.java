package cn.caijiajia.payment.domain.bo.manage.fieldmodule;

import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.http.util.Args;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 文件模块
 *
 * @author liMingLiang
 * @date 2019-06-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileModule implements IFieldModule<FileModule> {

    /**
     * 远端路径类型
     */
    @NotNull(message = "FileModuleRemoteType 不能为空")
    private PathType remoteType;

    /**
     * 远端桶
     */
    @NotBlank(message = "FileModuleRemoteBucket 不能为空")
    private String remoteBucket;

    /**
     * 桶内路径
     */
    @NotBlank(message = "FileModuleRemotePath 不能为空")
    private String remotePath;

    /**
     * 本地绝对路径
     */
    @NotBlank(message = "FileModuleLocalPath 不能为空")
    private String localPath;

    /**
     * 是否需要进行下载
     */
    @NotNull(message = "FileModuleDownload 不能为空")
    private Boolean download;

    /**
     * 文件版本
     */
    private Integer edition;

    @Override
    public void assemble(FileModule module) {
        remoteType = TradeUtils.nvl(module.remoteType, remoteType);
        remoteBucket = TradeUtils.nvl(module.remoteBucket, remoteBucket);
        remotePath = TradeUtils.nvl(module.remotePath, remotePath);
        localPath = TradeUtils.nvl(module.localPath, localPath);
        download = TradeUtils.nvl(module.download, download);
        edition = TradeUtils.nvl(module.edition, edition);
    }

    @Override
    public void check() {
        Args.notNull(edition, "edition 不能为空");
        Args.notNull(remoteType, "remoteType 不能为空");
        Args.notBlank(remoteBucket, "remoteBucket 不能为空");
        Args.notBlank(remotePath, "remotePath 不能为空");
        Args.notNull(localPath, "localPath 不能为空");
        Args.notNull(download, "download 不能为空");
    }

    @Override
    public PayChannelFieldType type() {
        return PayChannelFieldType.FILE;
    }

    public enum PathType {
        /**
         * S3文件服务
         */
        S3
    }
}
