package cn.caijiajia.accountingoperation.common.resp.negotiateRepayment;


import cn.caijiajia.accountingoperation.common.constants.NegotiateRepaymentResultEnum;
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
public class NegotiateRepayTrialResp extends NegotiateRepayBaseResp{

    private static final long serialVersionUID = -5006754113251263211L;

    private NegotiateRepayTrialDto data;

    public static void main(String[] args) {
        NegotiateRepayTrialDto repayTrialBo = NegotiateRepayTrialDto.builder().negotiateAmount(100).build();
        NegotiateRepayTrialResp repayTrialResp = NegotiateRepayTrialResp.builder().data(repayTrialBo).build();
        repayTrialResp.setStatus(NegotiateRepaymentResultEnum.SUCCESS);

        System.out.println(JSONObject.toJSONString(repayTrialResp));
    }
}
