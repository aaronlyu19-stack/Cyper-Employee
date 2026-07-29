package cn.caijiajia.fundcore.bo.confirm;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmPageGwResp implements IBaseResult {

    private StatusEnum status;
    private String retCode;
    private String retMsg;
    private String url;
}
