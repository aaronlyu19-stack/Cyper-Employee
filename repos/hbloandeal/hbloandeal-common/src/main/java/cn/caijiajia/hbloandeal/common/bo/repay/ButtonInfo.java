package cn.caijiajia.hbloandeal.common.bo.repay;

import cn.caijiajia.hbloandeal.common.bo.BtnVo;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ButtonInfo {

    /** 返回首页按钮*/
    private BtnVo negativeInfo;

    /** 借款按钮*/
    private BtnVo positiveInfo;
}
