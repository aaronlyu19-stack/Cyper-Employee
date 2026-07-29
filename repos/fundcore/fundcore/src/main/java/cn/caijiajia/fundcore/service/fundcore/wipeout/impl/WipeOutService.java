package cn.caijiajia.fundcore.service.fundcore.wipeout.impl;

import cn.caijiajia.fundcore.bo.common.WipeOutResult;
import cn.caijiajia.fundcore.bo.trans.IWipeOutTransBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.wipeout.IWipeOutService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.*;

/**
 * 抹账服务类实现
 *
 * @Author wangjingyuan
 * @Date 2019-09-20 09:49
 * @Version 1.0
 **/
@Slf4j
@Service
public class WipeOutService implements IWipeOutService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 判断订单是否可抹账
     *
     * @param bank
     * @param orderNo
     * @return
     */
    @Override
    public Boolean canWipeOut(String bank, String orderNo) {
        // 获取订单的放款日期
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        Instant instant = order.getBizDate().toInstant();
        LocalDate orderDt = LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toLocalDate();
        // 获取当前日期
        LocalDate localDate = LocalDate.now();
        // 如果是同一天则可抹账-资方不同可能需要变动
        if (localDate.isEqual(orderDt)) {
            return true;
        }
        return false;
    }

    /**
     * 抹账处理
     *
     * @param transBo
     * @return
     */
    @Override
    public WipeOutResult handle(IWipeOutTransBo transBo) {
        String bank = transBo.getBank();
        JSONObject subDataJson = obtainDataFlowService.obtainDate(bank, ObtainTypeEnum.WIPE_OUT, transBo);
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.DATA, subDataJson);
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.WIPE_OUT, JSONObject.toJSONString(dataJson), WipeOutResult.class);
    }

    /**
     * 抹账查询
     *
     * @param wipeOutTransBo
     * @return
     */
    @Override
    public WipeOutResult query(IWipeOutTransBo wipeOutTransBo) {
        String bank = wipeOutTransBo.getBank();
        JSONObject subDataJson = obtainDataFlowService.obtainDate(bank, ObtainTypeEnum.WIPE_OUT_QUERY, wipeOutTransBo);
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.DATA, subDataJson);
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.WIPE_OUT_QUERY, JSONObject.toJSONString(dataJson), WipeOutResult.class);
    }

}
