package cn.caijiajia.fundcore.bo.download;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DownFileResult implements IBaseResult {

    /**
     * 返回状态
     */
    private StatusEnum status;

    /**
     * 返回状态码
     */
    private String retCode;

    /**
     * 返回状态描述
     */
    private String retMsg;

    /**
     * 需要下载文件的名称
     */
    private List<String> fileNames;
}
