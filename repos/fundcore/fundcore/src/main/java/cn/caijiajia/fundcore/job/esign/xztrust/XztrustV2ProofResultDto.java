package cn.caijiajia.fundcore.job.esign.xztrust;

import cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofEnum;
import lombok.*;

/**
 * @author liuhai
 * @Date : 2024/1/31
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class XztrustV2ProofResultDto {
    private String date;
    private CommonProofEnum commonProofEnum;
    private String assetId;
}
