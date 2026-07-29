package cn.caijiajia.channelcore.difference.liantong.entity.webvo.filetransfer;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongFileTransferRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 66864448549668458L;
    @NotBlank(message = "图片base64二进制文件不能为空")
    private String picture;

    @NotBlank(message = "图片格式不能为空")
    private String suffix;

    @NotBlank(message = "图片类别不能为空")
    private String type;

}
