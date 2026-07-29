package cn.caijiajia.channelcore.entity.webvo.defaults.file;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileTransferReq extends RestFulRequestBody {
    private static final long serialVersionUID = 126852332176197L;

    @NotNull(message = "文件类型不能为空")
    private FileTypeEnum type;

    //内容必须为文件的base64格式
    @NotBlank(message = "文件内容不能为空")
    private String content;

}
