package cn.caijiajia.hbloandeal.bo;

import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendV4SupplementControlBo {

    //借款4.0 - 前置补件是否只支持通讯录 1代表仅支持通讯录（最终阶段仅支持补通讯录）
    private Integer lendV4PreRiskContactSupplement = 0;

    //借款4.0 - 是否支持补件后阻断 0代表不支持（H5未上线，兼容客户端）
    private Integer lendV4SupportRiskAndBlockSupplement = 0;

    //借款4.0 - 是否支持极速借款和借款倒计时 (0 代表不支持，1支持)
    private Integer lendV4SupportConvenientCountDown = 0;

    //借款4.0 - 是否支持后置补件纯阻断 (0 代表不支持，1支持)
    private Integer lendV4SupportPostBlock = 0;

    //借款4.0 - 是否支持借款提交异常弹框处理 (0 代表不支持，1支持)
    private Integer lendV4SupportLendSubmitExceptionAlert = 0;
}
