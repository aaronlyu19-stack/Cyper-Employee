package cn.caijiajia.accountingoperation.common.resp.remittance;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.InputStream;

/**
 * date 2019/8/21
 * time 下午2:58
 *
 * @author lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("确认退汇订单下载附件响应参数")
public class RemittancerAttachmentResp {

    private String fileName;
    private String fileId;
    private String url;

    @JSONField(serialize = false)
    private InputStream inputStream;    // 原始文件流（来自 S3 服务器）
}
