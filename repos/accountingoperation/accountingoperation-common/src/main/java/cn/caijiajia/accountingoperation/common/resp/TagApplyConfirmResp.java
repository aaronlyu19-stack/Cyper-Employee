package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/19 13:54
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TagApplyConfirmResp {

    private String returnCode;

    private String returnMsg;
}
