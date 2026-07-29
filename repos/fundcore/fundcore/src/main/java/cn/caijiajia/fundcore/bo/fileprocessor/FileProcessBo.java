package cn.caijiajia.fundcore.bo.fileprocessor;

import cn.caijiajia.fundcore.enums.fileprocessor.FileProcessorTypeEnum;
import lombok.*;
import org.apache.commons.lang.CharEncoding;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileProcessBo {

    // 资方
    private String bank;

    // 读取文件日期
    private String fileDate;

    // 文件处理器类型
    private FileProcessorTypeEnum fileType;

    // 文件重新生成
    private Boolean reset = false;
    /**
     * 指定文件编码方式
     */
    private String encoding = CharEncoding.UTF_8;
}
