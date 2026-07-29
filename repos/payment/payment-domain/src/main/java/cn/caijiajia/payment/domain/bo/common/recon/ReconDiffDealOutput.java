package cn.caijiajia.payment.domain.bo.common.recon;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReconDiffDealOutput {

    private TransResultStatus transResultStatus;

    private String desc;

    /**
     * 无需修复
     *
     * @return
     */
    public static ReconDiffDealOutput noRepair() {
        return ReconDiffDealOutput.builder()
                .transResultStatus(TransResultStatus.SUCCESS)
                .desc("无需修复")
                .build();
    }

    /**
     * 修复完成
     *
     * @return
     */
    public static ReconDiffDealOutput repairFinish() {
        return ReconDiffDealOutput.builder()
                .transResultStatus(TransResultStatus.SUCCESS)
                .desc("修复成功")
                .build();
    }
}
