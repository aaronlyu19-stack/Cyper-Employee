package cn.caijiajia.fundcore.bo.fileprocessor;

import cn.caijiajia.fundcore.enums.fileprocessor.FileProcessorTypeEnum;
import lombok.*;
import org.apache.commons.lang.CharEncoding;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileProcessContext {

    // 资方
    private String bank;

    // 读取文件日期
    private Date fileDate;

    // 文件处理器类型
    private FileProcessorTypeEnum fileType;

    // 文件重新生成
    private Boolean reset;
    /**
     * 指定文件编码方式
     */
    private String encoding = CharEncoding.UTF_8;

    private List<String> heads;

}
