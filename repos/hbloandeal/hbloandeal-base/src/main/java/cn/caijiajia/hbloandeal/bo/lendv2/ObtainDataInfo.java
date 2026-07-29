package cn.caijiajia.hbloandeal.bo.lendv2;

import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CardService;
import cn.caijiajia.insure.common.Resp.InsureQueryResp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import lombok.*;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.bo.lendv2
 * @date:2020/3/12
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ObtainDataInfo {

    private InsureQueryResp insureQueryResp;

    private LendSchemeTrailResp lendSchemeTrailResp;

    private LendV2CardService.LendAndRepayCardDto lendAndRepayCardDto;

    /**
     * 当前试算类型 NORMAL/EQUITY
     */
    private String currentTrialType;

}
