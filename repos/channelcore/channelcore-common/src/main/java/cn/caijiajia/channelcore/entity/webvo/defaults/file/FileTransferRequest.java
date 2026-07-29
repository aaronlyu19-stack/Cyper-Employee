package cn.caijiajia.channelcore.entity.webvo.defaults.file;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileTransferRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1266518532176197L;
    @NotBlank(message = "用户id不能为空")
    private String cuid;

    @NotBlank(message = "渠道进件交易号不能为空")
    private String serial;

    @NotNull(message = "文件内容不能为空")
    private List<FileTransferReq> files;

}
