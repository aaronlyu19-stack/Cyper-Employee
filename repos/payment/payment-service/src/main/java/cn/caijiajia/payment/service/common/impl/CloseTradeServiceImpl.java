package cn.caijiajia.payment.service.common.impl;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.BizResponseCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.CloseTradeBo;
import cn.caijiajia.payment.domain.bo.common.CloseTradeResultBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCloseTradeBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCloseTradeResultBo;
import cn.caijiajia.payment.repository.manager.master.impl.TransLogXdRepository;
import cn.caijiajia.payment.service.common.ICloseTradeService;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 关单服务实现
 *
 * @date 2021-09-30 14:33
 */
@Slf4j
@Service
public class CloseTradeServiceImpl implements ICloseTradeService {

    @Autowired
    private IUserPayService userPayServiceImpl;

    @Autowired
    private IUserPayService smbWechatPayUserPayServiceImpl;

    @Autowired
    private ModelMapper modelMapper;


    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public CloseTradeResultBo closeTrade(CloseTradeBo closeTradeBo) {
        switch (closeTradeBo.getTransType()) {
            case USER_PAY:
                UserPayCloseTradeBo userPayCloseTradeBo = modelMapper.map(closeTradeBo, UserPayCloseTradeBo.class);
                // 代扣关单  因为获取不到主体信息 会去做两次查询 优先查询数禾主体的数据
                TransLogInfo unknownTransLogInfo = mulEntityDataShardingTableService.getUnknownTransByBizSerialTransType(userPayCloseTradeBo.getBizSerial(), TransType.USER_PAY);
                UserPayCloseTradeResultBo userPayCloseTradeResultBo;
                if (unknownTransLogInfo == null) {
                    // 关单失败
                    userPayCloseTradeResultBo = UserPayCloseTradeResultBo.buildCloseTradeFailedResult(BizResponseCodeEnum.NOT_UNKNOWN_TRADE_CAN_NOT_CLOSE.getCode(), BizResponseCodeEnum.NOT_UNKNOWN_TRADE_CAN_NOT_CLOSE.getMessage(), null, null);
                    return modelMapper.map(userPayCloseTradeResultBo, CloseTradeResultBo.class);
                }
                if (ThirdPartyChannel.WEIXINSMBPAY.name().equals(unknownTransLogInfo.getThirdPartyChannel())) {
                    userPayCloseTradeResultBo = smbWechatPayUserPayServiceImpl.closeTrade(unknownTransLogInfo);
                } else {
                    userPayCloseTradeResultBo = userPayServiceImpl.closeTrade(unknownTransLogInfo);
                }
                return modelMapper.map(userPayCloseTradeResultBo, CloseTradeResultBo.class);
            default:
                throw new UnsupportedOperationException("closeTrade 不支持此操作");
        }
    }
}
