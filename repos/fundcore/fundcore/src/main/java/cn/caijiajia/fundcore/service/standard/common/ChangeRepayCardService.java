package cn.caijiajia.fundcore.service.standard.common;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedChangeBindCardService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.standard.bo.ChangeRepayCardResult;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChangeRepayCardService implements ICheckNeedChangeBindCardService {

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainCardService obtainCardService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public ChangeRepayCardResult changeRepayCard(RepayTransBo repayTransBo) {
        // 换卡自身取数
        JSONObject data = obtainDataService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.CHANGE_BIND_CARD, repayTransBo);

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());

        CardVo creditCardVo = obtainCardService.getCardInfo(repayTransBo.getRepayReq().getCardNo());

        CardVo lendCardVo = obtainCardService.getCardInfo(stageOrder.getLendCardNo());

        // 脚本所需参数
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.STAGE_ORDER, JSONObject.toJSONString(stageOrder));
        dataJson.put(GwParamKeyConstant.CARD_INFO, JSONObject.toJSONString(creditCardVo));
        dataJson.put(GwParamKeyConstant.LEND_CARD_INFO, JSONObject.toJSONString(lendCardVo));
        dataJson.put(GwParamKeyConstant.CREDIT_CONTRACT_INFO, repayTransBo.getCreditContractInfo());
        dataJson.put(GwParamKeyConstant.DATA, data);

        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.CHANGE_BIND_CARD,
                JSONObject.toJSONString(dataJson), ChangeRepayCardResult.class);

    }

}
