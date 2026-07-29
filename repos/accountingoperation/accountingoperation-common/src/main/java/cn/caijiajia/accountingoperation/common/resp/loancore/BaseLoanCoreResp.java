package cn.caijiajia.accountingoperation.common.resp.loancore;

import lombok.Data;

@Data
public class BaseLoanCoreResp  {

    /**
     * 成功返回码
     */
    public static final String SUC_CODE = "S_000";

    /**
     * 返回码
     */
    private String respCode;
    /**
     * 返回信息
     */
    private String respDesc;

    public boolean success(){
        return SUC_CODE.equals(respCode);
    }
}