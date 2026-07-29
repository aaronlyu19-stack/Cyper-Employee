package cn.caijiajia.hbloandeal.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.resp
 * @BelongsProject: hbloandeal
 * @Description：凭证申请提交req
 * @date 6/27/23 3:03 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CertIssueSubmitResp {

    /**
     * 提交结果提示信息
     */
    private String resultTips;

}
