package cn.caijiajia.accountingoperation.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/11/20
 * Time:上午11:40
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TemplateFileBo {
    private String bucketName;
    private String folderName;
    private String keyName;
    // 模板扩展字段，未使用
    private String key;

    private String fileName;
}
