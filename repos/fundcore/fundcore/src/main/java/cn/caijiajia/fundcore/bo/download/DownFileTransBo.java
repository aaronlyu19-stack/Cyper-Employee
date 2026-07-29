package cn.caijiajia.fundcore.bo.download;

import cn.caijiajia.fundcore.bo.trans.IBankBizSupport;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DownFileTransBo implements IBankBizSupport {
    private String bank;

    // 业务类型
    private BizSupportEnum bizSupport;

    // 查询某一天的文件
    private String date;

    // 桶名
    private String bucketName;

    // 交易流水
    private String bizSerial;

    // 文件类型
    private String fileType;

    // 文件名称
    private List<String> fileNames;

    // 准备下载的文件名称
    private String prepareFileName;

    // 已下载好的文件名称
    private List<String> downFileNames;
}
