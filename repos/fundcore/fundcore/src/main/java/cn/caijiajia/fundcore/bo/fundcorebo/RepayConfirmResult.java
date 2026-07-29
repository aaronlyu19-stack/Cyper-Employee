package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by huangshimin on 2022-03-30.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayConfirmResult implements IBaseResult {

    /**
     * 还款状态
     */
    private StatusEnum status;

    /**
     * 返回状态码
     */
    private String retCode;

    /**
     * 返回状态描述
     */
    private String retMsg;
}
