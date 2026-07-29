package cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VivoRepayAccessResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -8555714276046080177L;
    private boolean allowed;

    /**
     * allowed为false时，status返回需要补录其他信息
     * 00：通过（不需要其他流程）
     * 01：活体检测（需要人脸识别）
     * 02：短信验证（需要短信验证）
     */
    private String status;
}
