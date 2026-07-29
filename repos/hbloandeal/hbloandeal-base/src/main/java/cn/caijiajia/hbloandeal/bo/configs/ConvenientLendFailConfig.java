package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConvenientLendFailConfig {

    private ConvenientLendFaiSwitchBo preLoan;

    private ConvenientLendFaiSwitchBo loan;

    private List<String> loanBizTypeList;
}
