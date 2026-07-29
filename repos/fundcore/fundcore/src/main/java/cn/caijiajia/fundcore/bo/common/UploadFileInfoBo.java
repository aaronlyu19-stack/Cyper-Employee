package cn.caijiajia.fundcore.bo.common;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UploadFileInfoBo {

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件Id(新网)
     */
    private String fileId;

    /**
     * 文件类型名称
     */
    private String fileTypeName;

}
