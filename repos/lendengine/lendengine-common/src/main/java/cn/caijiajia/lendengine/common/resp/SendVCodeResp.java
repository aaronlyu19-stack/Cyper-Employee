package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.constant.VcodeSceneCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 接口已删除
 *
 * @deprecated 接口已删除
 */
@Deprecated
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendVCodeResp extends LendengineBaseResp {

    // 动码的seqNo
    private String vcodeSeqNo;

    // 动码调用时附带参数（如：发送方）
    @Deprecated
    private VcodeSceneCode vcodeScene;

    private boolean showVoiceOpt;

}
