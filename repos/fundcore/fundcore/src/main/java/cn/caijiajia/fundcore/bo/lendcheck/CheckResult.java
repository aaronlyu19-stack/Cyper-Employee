package cn.caijiajia.fundcore.bo.lendcheck;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 胡彪
 * @date 2020-03-06
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckResult {

    private Boolean result;

    private String msg;

    private String code;
}
