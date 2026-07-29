package cn.caijiajia.accountingoperation.common.dto;

import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentQueryResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 协商还款查询结果
 * @Date:Create: in 2023/11/16 13:36
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NegotiateRepayQueryDto {

    /**
     * 协商还款记录明细
     */
    private List<NegotiateRepaymentQueryResp.NegotiateRecord> negotiateRecordList;


}
