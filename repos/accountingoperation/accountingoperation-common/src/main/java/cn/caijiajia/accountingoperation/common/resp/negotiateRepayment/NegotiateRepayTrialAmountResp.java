package cn.caijiajia.accountingoperation.common.resp.negotiateRepayment;


import cn.caijiajia.accountingoperation.common.constants.NegotiateRepaymentResultEnum;
import cn.caijiajia.accountingoperation.common.dto.NegotiateRepayTrialAmountDto;
import cn.caijiajia.accountingoperation.common.dto.NegotiateRepayTrialDto;
import com.alibaba.fastjson.JSONObject;
import lombok.*;


/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 15:00
 */

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NegotiateRepayTrialAmountResp extends NegotiateRepayBaseResp{

    private static final long serialVersionUID = -5006754113251263211L;

    private NegotiateRepayTrialAmountDto data;

}
