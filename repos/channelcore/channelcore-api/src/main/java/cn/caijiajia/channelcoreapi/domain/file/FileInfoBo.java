package cn.caijiajia.channelcoreapi.domain.file;


import cn.caijiajia.channelcoreapi.common.file.bean.FileInfo;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import lombok.*;

import java.util.Date;

/**
 * 文件信息
 * @Author: Xia Yu
 * @Date:Create: in 2024/8/30 16:11
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileInfoBo {
    /**
     * 文件类型
     */
    private ImageType fileTypeEnum;


    /**
     * 原始文件路径
     */
    private String originalFilePath;


    /**
     * OSS文件信息
     */
    private FileInfo fileInfo;


    private ContractInfoBO contractInfo;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 对客采集时间
     */
    private Date collectAt;


}
