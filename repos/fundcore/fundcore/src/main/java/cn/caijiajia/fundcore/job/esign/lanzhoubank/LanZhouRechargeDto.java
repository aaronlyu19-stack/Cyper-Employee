package cn.caijiajia.fundcore.job.esign.lanzhoubank;

import lombok.*;

import java.util.List;

/**
 * @author liuhai
 * @Date : 2023/3/10
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class LanZhouRechargeDto {
    private String date;
    private List<String> orders;
}
