package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.request.CardTransReq;
import cn.caijiajia.paymentengine.common.vo.CardTransVo;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/05 16:38
 */
public interface ICardTransService {

    boolean initAbortByBizSerial(String bizSerial,Integer hbCode,String msg);

    CardTrans getByBizSerial(String bizSerial);

    CardTrans getByTransSerial(String transSerial);

    boolean insert(CardTrans cardTrans);

    boolean updateByTransSerial(CardTrans cardTrans);

    boolean updateStatusByTransSerial(TransStatus transStatus,String statusDesc, String transSerial);

    PagingResult<CardTransVo> getCardTransList(CardTransReq cardTransReq);

    /**
     * 根据流水号列表查询记录
     * @param bizSerialList 流水号列表
     * @return 记录列表
     */
    List<CardTrans> getByBizSerialList(List<String> bizSerialList);

    /**
     * 根据流水号更新状态和卡ID
     * @param transStatus 交易状态
     * @param cardId 卡ID
     * @param uid 用户标识
     * @param bizSerialList 流水号列表
     * @return 更新结果
     */
    boolean updByBizSerialList(TransStatus transStatus, String cardId, String uid, List<String> bizSerialList);
}
