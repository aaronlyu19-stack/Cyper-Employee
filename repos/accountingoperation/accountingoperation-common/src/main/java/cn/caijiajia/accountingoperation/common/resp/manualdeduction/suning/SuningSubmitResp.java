package cn.caijiajia.accountingoperation.common.resp.manualdeduction.suning;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <pre>
 * 苏宁银行线下还款提交响应
 * </pre>
 * Created by maxinyu on 2022-03-25.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuningSubmitResp {

    private String code;

    private String message;

}
