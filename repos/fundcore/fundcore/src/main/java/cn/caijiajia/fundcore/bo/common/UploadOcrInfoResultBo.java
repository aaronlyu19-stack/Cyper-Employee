package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.util.List;

/**
 * Created by zhanghao on 2019/6/17.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadOcrInfoResultBo implements IBaseResult {
    /**
     * 上传结果
     */
    private StatusEnum status;

    /**
     * 返回码
     */
    private String retCode;

    /**
     * 返回描述
     */
    private String retMsg;
    /**
     * 文件返回list
     */
    private List<FileInfo> fileList;
}
