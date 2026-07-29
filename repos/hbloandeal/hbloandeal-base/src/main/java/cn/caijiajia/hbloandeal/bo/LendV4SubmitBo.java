package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendV4SubmitBo {

    //借款4.0 - Le借款提交返回
    private LendSubmitResp lendSubmitResp;

    //借款4.0 - 借款提交返回
    private PreLendV2Resp preLendV2Resp;
}
