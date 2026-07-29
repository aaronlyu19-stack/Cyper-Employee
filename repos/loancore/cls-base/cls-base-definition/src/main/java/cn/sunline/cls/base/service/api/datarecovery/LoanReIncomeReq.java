package cn.sunline.cls.base.service.api.datarecovery;

import lombok.Data;

import java.util.List;

/**
 * <pre>
 * 重新入账请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2020/8/13
 */
@Data
public class LoanReIncomeReq {

    /**
     * 是否试算
     */
    private boolean trialFlag;
    /**
     * 是否查询资方
     */
    private boolean queryBank;
    /**
     * 重新入账明细
     */
    private List<String> reIncomeDetails;
}
