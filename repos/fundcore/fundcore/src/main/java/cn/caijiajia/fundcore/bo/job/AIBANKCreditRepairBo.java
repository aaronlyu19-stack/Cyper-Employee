package cn.caijiajia.fundcore.bo.job;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class AIBANKCreditRepairBo {
    private String stageOrderNo;
    private List<Integer> stageNoList;
    private BigDecimal amount;
}