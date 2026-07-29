package cn.caijiajia.channelcoreapi.service.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.card.UnBindCardResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.CardOperationEnum;
import cn.caijiajia.channelcoreapi.constants.card.PaymentBindCardCode;
import cn.caijiajia.channelcoreapi.constants.card.UnBindCardStatus;
import cn.caijiajia.channelcoreapi.constants.loan.OrderStatus;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.BaseBindCardSubmitBO;
import cn.caijiajia.channelcoreapi.domain.card.UnBindCardBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.CardOperationRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 解绑卡处理类
 *
 * @author 黄士民
 * @date 2025/2/24 14:27
 */
@Service("apiUnBindCardService")
public class UnBindCardService {

    @Autowired
    private CardService cardService;
    @Autowired
    private LendRecordRepository lendRecordRepository;
    @Autowired
    private RepayPlanQueryService repayPlanQueryService;
    @Autowired
    private UserService userService;
    @Autowired
    private CheckBindCardService checkBindCardService;
    @Autowired
    private DelegatorFactory delegatorFactory;

    /**
     * 调用paymentengine进行解绑卡
     *
     * @param unBindCardBO
     * @return
     */
    public UnBindCardResp unBindCard(UnBindCardBO unBindCardBO) {
        String cuid = unBindCardBO.getCuid();
        // 获取还呗uid，获取不到抛异常
        String uid = userService.getUidOrThrow(unBindCardBO.getChannel(), unBindCardBO.getChannelCreditSerial(), cuid);
        unBindCardBO.setUid(uid);

        // 校验绑卡记录是否存在，从新客户中心获取
        checkBindCardService.checkCustomerCardIsExist(unBindCardBO.getChannel(), uid, unBindCardBO.getBankCardNo());

        // 查询用户轻资产在贷订单，后续做处理
        List<LendRecord> lendRecordList = lendRecordRepository.findLightLendingLendRecordByChannelAndUid(unBindCardBO.getChannel(), uid);
        for (LendRecord lendRecord : lendRecordList) {
            StageOrderBO stageOrderBO = repayPlanQueryService.stageOrderQuery(lendRecord.getUid(), lendRecord.getOrderNo(),null);
            // todo 待确认结清状态
            if (stageOrderBO != null && !OrderStatus.PAY_OFF.equals(stageOrderBO.getOrderStatus())) {
                throw new ApiBizException(ResponseEnum.DELETE_BIND_CARD_ERROR, "存在未结清订单");
            }
        }

        // 提交解绑卡
        BaseBindCardSubmitBO unBindCardSubmitBO = delegatorFactory.getPaymentEngineDelegator().unBindCard(unBindCardBO);

        // 校验返回是否未空
        ValidateUtil.checkArgument(unBindCardSubmitBO != null, ResponseEnum.DELETE_BIND_CARD_ERROR);

        // 返回结果
        covertUnBindCardResultCode(unBindCardBO, unBindCardSubmitBO);

        return BindCardMapping.INSTANCE.convertUnbIndCardResp(unBindCardBO);
    }

    /**
     * 转换返回结果
     *
     * @param unBindCardBO
     * @param unBindCardSubmitBO
     * @return
     */
    private void covertUnBindCardResultCode(UnBindCardBO unBindCardBO, BaseBindCardSubmitBO unBindCardSubmitBO) {
        if (PaymentBindCardCode.paymentBindCardSuccess(unBindCardSubmitBO.getHbCode())) {
            unBindCardBO.setUnBindCardStatus(UnBindCardStatus.S);
            unBindCardBO.setCode(ResponseEnum.SUCCESS.getCode());
            unBindCardBO.setMsg(ResponseEnum.SUCCESS.getMsg());

            // 保存卡操作记录表 card_operation_record
            saveUnBindCardOperationRecord(unBindCardBO);
        } else {
            unBindCardBO.setUnBindCardStatus(UnBindCardStatus.F);
            unBindCardBO.setCode(ResponseEnum.DELETE_BIND_CARD_ERROR.getCode());
            unBindCardBO.setMsg(ResponseEnum.DELETE_BIND_CARD_ERROR.getMsg());
        }
    }

    /**
     * 保存解绑卡操作记录
     *
     * @param unBindCardBO
     */
    private void saveUnBindCardOperationRecord(UnBindCardBO unBindCardBO) {
        CardOperationRecord cardOperationRecord = new CardOperationRecord();
        cardOperationRecord.setBizSerial(unBindCardBO.getUnBindCardSerial());
        cardOperationRecord.setChannel(unBindCardBO.getChannel());
        cardOperationRecord.setCuid(unBindCardBO.getCuid());
        cardOperationRecord.setUid(unBindCardBO.getUid());
        cardOperationRecord.setBankCardNo(unBindCardBO.getBankCardNo());
        cardOperationRecord.setOperationType(CardOperationEnum.DELETE);
        cardOperationRecord.setCode(ResponseEnum.getErrorResponseEnum(unBindCardBO.getCode()));
        cardOperationRecord.setMessage(unBindCardBO.getMsg());
        cardOperationRecord.setCreatedAt(LocalDateTime.now());
        cardOperationRecord.setUpdatedAt(LocalDateTime.now());
        cardService.saveCardOperationRecord(cardOperationRecord);
    }
}
