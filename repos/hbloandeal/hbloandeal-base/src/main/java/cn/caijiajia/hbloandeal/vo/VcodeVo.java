package cn.caijiajia.hbloandeal.vo;

import cn.caijiajia.loanproduct.common.constant.VcodeSceneEnum;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VcodeVo {

    // 动码的seqNo
    private String seqNo;

    // 动码调用时附带参数（如：发送方）
    private VcodeSceneEnum vcodeSceneEnum;

    // 弹窗话术：如果有，则客户端弹窗
    private String popTips;

}
