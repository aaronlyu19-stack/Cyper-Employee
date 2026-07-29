package cn.caijiajia.repayfront.configuration.dto;

import lombok.Data;

import java.util.List;

/**
 * Created by luzhenyu on 2018/05/21
 */
@Data
public class NotPackageRepayConfig {

    private String notPackageRepayMsg;

    private List<String> notPackageRepayBankList;
}
