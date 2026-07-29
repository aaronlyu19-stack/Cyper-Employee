package cn.caijiajia.channelcore.difference.vivo.entity.webvo.filetransfer;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoFileTransferRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 66864448549668458L;
    @NotBlank(message = "vivo用户id不能为空")
    private String openId;

    @NotBlank(message = "vivo用户的授信申请案件编号不能为空")
    private String creditRefNo;

    @NotNull(message = "附件信息不能为空")
    @Valid
    private List<AttachmentInfo> attachmentInfo;

    /**
     * 附件信息
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AttachmentInfo {
        @NotBlank(message = "附件名不能为空")
        private String fileName;

        @NotBlank(message = "附件类型不能为空")
        private String attachmentType;

        @NotBlank(message = "附件内容不能为空")
        private String base64Content;
    }

}
