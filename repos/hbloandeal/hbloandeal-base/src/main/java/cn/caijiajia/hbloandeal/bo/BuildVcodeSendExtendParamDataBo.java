package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 获取动码发送扩展参数bo
 *
 * @author hh～～
 * @date 2022/8/24 3:15 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuildVcodeSendExtendParamDataBo {

    private VCodeSendInput input;

    private PreBindDebitCardReq req;

    private List<String> repayList;

    private String paramKey;

    private List<StagePlanDom> stagePlanDomList;

    private Boolean hasUsedEquity;
}
