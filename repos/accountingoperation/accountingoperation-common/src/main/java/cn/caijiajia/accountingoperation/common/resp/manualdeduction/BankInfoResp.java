package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * @program: accountingoperation-parent
 * @description: 资方信息
 * @author: moruihai
 * @create: 2021-08-03 17:49
 **/

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankInfoResp {

    private Map<String, String> bankMap= new HashMap<>();

}
