package cn.caijiajia.fundcore.bo.prelend;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 胡彪
 * @date 2020-03-10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsureInfo implements IBaseResult {

    /**
     * 状态
     */
    private StatusEnum status;


    /**
     * 返回码
     */
    private String retCode;


    /**
     * 返回描述
     */
    private String retMsg;

    /**
     * 资方返回的url
     */
    private String url;

    /**
     * 资方的申请号
     */
    private String fundApplyNo;

}
