package cn.caijiajia.fundcore.bo.contract;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FixContractDpBo {

    private String ossPath;

    private String ossBucket;

    private String fixType;

    private String separator;
}
