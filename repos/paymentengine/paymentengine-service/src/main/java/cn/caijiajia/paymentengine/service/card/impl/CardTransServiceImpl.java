package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.request.CardTransReq;
import cn.caijiajia.paymentengine.common.vo.CardTransVo;
import cn.caijiajia.paymentengine.domain.bo.card.CardFeature;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.repository.dto.TCardTrans;
import cn.caijiajia.paymentengine.repository.dto.TCardTransExample;
import cn.caijiajia.paymentengine.repository.master.TCardTransMapper;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.util.ConvertUtils;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.paymentengine.util.RepayPagingUtils;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/05 16:39
 */
@Service
@Slf4j
public class CardTransServiceImpl implements ICardTransService {

    @Autowired
    private TCardTransMapper cardTransMapper;
    @Autowired
    private ModelMapper modelMapper;


    @Override
    public boolean initAbortByBizSerial(String bizSerial,Integer hbCode, String msg) {
        Args.notNull(bizSerial, "bizSerial");
        TCardTrans tCardTransSource = getTCardTransByBizSerial(bizSerial);
        if (tCardTransSource == null || !TransStatus.INIT.name().equals(tCardTransSource.getTransStatus())) {
            return false;
        }
        Integer edition = tCardTransSource.getEdtion();
        TCardTransExample example = new TCardTransExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        TCardTrans tCardTrans = new TCardTrans();
        tCardTrans.setTransStatus(TransStatus.ABORT.name());
        String statusDesc = new StringBuilder(TransStatus.ABORT.getCaption()).append(msg).toString();
        tCardTrans.setHbCode(hbCode);
        tCardTrans.setStatusDesc(statusDesc.substring(0, Math.min(statusDesc.length(), 64)));
        tCardTrans.setEdtion(edition);
        int count = cardTransMapper.updateByExampleSelective(tCardTrans, example);
        return count > 0;
    }

    @Override
    public CardTrans getByBizSerial(String bizSerial) {
        TCardTrans tCardTrans = getTCardTransByBizSerial(bizSerial);
        if (tCardTrans == null) {
            return null;
        }
        return convertCardTrans(tCardTrans);
    }



    @Override
    public CardTrans getByTransSerial(String transSerial) {
        TCardTrans tCardTrans = getTCardTransByTransSerial(transSerial);
        if (tCardTrans == null) {
            return null;
        }
        return convertCardTrans(tCardTrans);
    }

    @Override
    public boolean insert(CardTrans cardTrans) {
        Args.notNull(cardTrans, "cardTrans");
        TCardTrans record = new TCardTrans();
        modelMapper.map(cardTrans, record);
        if(StringUtils.isBlank(record.getTransChannel())){
            record.setTransChannel(TransChannelEnum.PAYMENT.name());
        }
        if(StringUtils.isBlank(record.getTransSerial())){
            record.setTransSerial(IDUtils.genUUID());
        }
        record.setSystemNo(covertSystemNo(cardTrans.getSystemNo()));
        record.setTransStatus(TransStatus.INIT.name());
        record.setStatusDesc(cardTrans.getTransStatus().getCaption());
        record.setExtInfo(safetyExtInfo(cardTrans.getExtInfo()));
        record.setEdtion(1);
        int count = cardTransMapper.insertSelective(record);
        return count > 0;
    }


    @Override
    public boolean updateByTransSerial(CardTrans cardTrans) {
        Args.notNull(cardTrans, "cardTrans");
        TCardTrans tCardTransSource = getTCardTransByTransSerial(cardTrans.getTransSerial());
        if (tCardTransSource == null) {
            return false;
        }
        Integer edition = tCardTransSource.getEdtion();
        TCardTransExample example = new TCardTransExample();
        example.createCriteria().andTransSerialEqualTo(cardTrans.getTransSerial());
        TCardTrans record = new TCardTrans();
        modelMapper.map(cardTrans, record);
        if(StringUtils.isNotBlank(cardTrans.getStatusDesc())){
            record.setStatusDesc(cardTrans.getStatusDesc().substring(0, Math.min(cardTrans.getStatusDesc().length(), 64)));
        }
        if(MapUtils.isNotEmpty(cardTrans.getExtInfo())){
            record.setExtInfo(safetyExtInfo(cardTrans.getExtInfo()));
        }
        record.setEdtion(edition);
        record.setTransSerial(null);
        int count = cardTransMapper.updateByExampleSelective(record,example);
        return count > 0;
    }

    @Override
    public boolean updateStatusByTransSerial(TransStatus transStatus, String statusDesc, String transSerial) {
        Args.notNull(transStatus, "transStatus");
        Args.notNull(transSerial, "transSerial");
        TCardTransExample example = new TCardTransExample();
        example.createCriteria().andTransSerialEqualTo(transSerial);
        TCardTrans record = new TCardTrans();
        record.setTransStatus(transStatus.name());
        if(StringUtils.isNotBlank(statusDesc)){
            record.setStatusDesc(statusDesc.substring(0, Math.min(statusDesc.length(), 64)));
        }
        int count = cardTransMapper.updateByExampleSelective(record,example);
        return count > 0;
    }

    @Override
    public PagingResult<CardTransVo> getCardTransList(CardTransReq cardTransReq) {
        TCardTransExample example = new TCardTransExample();
        example.setOrderByClause("created_at DESC");
        TCardTransExample.Criteria criteria = example.createCriteria().andUidEqualTo(cardTransReq.getUid());
        if(StringUtils.isNotBlank(cardTransReq.getStartDatetime())){
            criteria.andCreatedAtGreaterThanOrEqualTo(DateUtil.parseStr2Date(cardTransReq.getStartDatetime()));
        }
        if(StringUtils.isNotBlank(cardTransReq.getEndDatetime())){
            criteria.andCreatedAtLessThanOrEqualTo(DateUtil.parseStr2Date(cardTransReq.getEndDatetime()));
        }
        if(StringUtils.isNotBlank(cardTransReq.getBizSerial())){
            criteria.andBizSerialEqualTo(cardTransReq.getBizSerial());
        }
        if(StringUtils.isNotBlank(cardTransReq.getTransSerial())){
            criteria.andTransSerialEqualTo(cardTransReq.getTransSerial());
        }
        if(cardTransReq.getTransType() != null){
            criteria.andTransTypeEqualTo(cardTransReq.getTransType().name());
        }
        if(StringUtils.isNotBlank(cardTransReq.getCardId())){
            criteria.andCardIdEqualTo(cardTransReq.getCardId());
        }
        if(StringUtils.isNotBlank(cardTransReq.getCardNo())){
            criteria.andCardNoEqualTo(cardTransReq.getCardNo());
        }
        if(StringUtils.isNotBlank(cardTransReq.getCardChannel())){
            criteria.andSystemNoEqualTo(cardTransReq.getCardChannel());
        }
        if(StringUtils.isNotBlank(cardTransReq.getAssetBank())){
            criteria.andAssetBankEqualTo(cardTransReq.getAssetBank());
        }
        if(StringUtils.isNotBlank(cardTransReq.getAssetId())){
            criteria.andAssetIdEqualTo(cardTransReq.getAssetId());
        }
        if(cardTransReq.getTransStatus() != null){
            criteria.andTransStatusEqualTo(cardTransReq.getTransStatus().name());
        }
        if(CollectionUtils.isNotEmpty(cardTransReq.getPayChannelList())){
            criteria.andPayChannelIn(cardTransReq.getPayChannelList().stream().map(PayChannelEnum::name).collect(Collectors.toList()));
        }
        if(CollectionUtils.isNotEmpty(cardTransReq.getSubTransTypeList())){
            criteria.andSubTransTypeIn(cardTransReq.getSubTransTypeList().stream().map(SignCardTypeEnum::name).collect(Collectors.toList()));
        }
        PageInfo<TCardTrans> pageInfo = PageHelper.startPage(cardTransReq.getPageNum(), cardTransReq.getPageSize())
                .doSelectPageInfo(() -> cardTransMapper.selectByExample(example));
        PagingResult<TCardTrans> rawResult = RepayPagingUtils.convertToPagingResult(pageInfo);
        return PagingUtils.typedQueryResult(rawResult, cardTrans -> {
            CardTransVo vo = modelMapper.map(cardTrans, CardTransVo.class);
            vo.setResExtInfo(ConvertUtils.convertExtInfo(cardTrans.getExtInfo()));
            return vo;
        });
    }

    /**
     * 根据流水号列表查询记录
     * @param bizSerialList 流水号列表
     * @return 记录列表
     */
    @Override
    public List<CardTrans> getByBizSerialList(List<String> bizSerialList) {
        TCardTransExample example = new TCardTransExample();
        example.createCriteria().andBizSerialIn(bizSerialList);
        List<TCardTrans> tCardTransList = cardTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tCardTransList)) {
            return null;
        }
        return convertCardTransList(tCardTransList);
    }

    /**
     * 根据流水号更新状态和卡ID
     * @param transStatus 交易状态
     * @param cardId 卡ID
     * @param uid 用户标识
     * @param bizSerialList 流水号列表
     * @return 更新结果
     */
    @Override
    public boolean updByBizSerialList(TransStatus transStatus, String cardId, String uid, List<String> bizSerialList) {
        Args.notNull(transStatus, "transStatus");
        Args.notNull(cardId, "cardId");
        TCardTransExample example = new TCardTransExample();
        example.createCriteria().andBizSerialIn(bizSerialList);
        TCardTrans record = new TCardTrans();
        record.setUid(uid);
        record.setCardId(cardId);
        record.setTransStatus(transStatus.name());
        record.setStatusDesc(transStatus.getCaption());
        int count = cardTransMapper.updateByExampleSelective(record,example);
        return count == bizSerialList.size();
    }

    private TCardTrans getTCardTransByBizSerial(String bizSerial) {
        TCardTransExample example = new TCardTransExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        List<TCardTrans> tCardTransList = cardTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tCardTransList)) {
            return null;
        }
        return tCardTransList.get(0);
    }

    private TCardTrans getTCardTransByTransSerial(String transSerial) {
        TCardTransExample example = new TCardTransExample();
        example.createCriteria().andTransSerialEqualTo(transSerial);
        List<TCardTrans> tCardTransList = cardTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tCardTransList)) {
            return null;
        }
        return tCardTransList.get(0);
    }

    private CardTrans convertCardTrans(TCardTrans tCardTrans) {
        CardTrans cardTrans = new CardTrans();
        modelMapper.map(tCardTrans, cardTrans);
        if(StringUtils.isNotBlank(tCardTrans.getExtInfo())){
            cardTrans.setExtInfo(JSON.parseObject(tCardTrans.getExtInfo()));
        }
        if(StringUtils.isNotBlank(tCardTrans.getSystemNo())){
            cardTrans.setSystemNo(covertSystemNo(tCardTrans.getSystemNo()));
        }
        return cardTrans;
    }

    /**
     * 集合对象装换
     * @param tSourceList 原对象列表
     * @return 新对象列表
     */
    public List<CardTrans> convertCardTransList(List<TCardTrans> tSourceList){
        List<CardTrans> targeList = Lists.newArrayList();
        tSourceList.forEach(item -> {
            CardTrans cardTrans = new CardTrans();
            modelMapper.map(item, cardTrans);
            if(StringUtils.isNotBlank(item.getExtInfo())){
                cardTrans.setExtInfo(JSON.parseObject(item.getExtInfo()));
            }
            if(StringUtils.isNotBlank(item.getSystemNo())){
                cardTrans.setSystemNo(covertSystemNo(item.getSystemNo()));
            }
            targeList.add(cardTrans);
        });
        return targeList;
    }


    private void checkUpdateResult(int count) {
        if (count < 1) {
            throw PEExceptionUtils.newServerException(HBCode.DB_APPLY_DEAL_ERROR);
        }
    }


    private String safetyExtInfo(Map<String, Object> extInfo) {
        if (MapUtils.isEmpty(extInfo)) {
            return "{}";
        }
        return JSON.toJSONString(extInfo);
    }

    private String covertSystemNo(Function systemNo) {
        if(systemNo == null){
            return CommonConst.HB;
        }
        if(Function.BALANCE_TRANSFER == systemNo){
            return CommonConst.HB;
        }
        return systemNo.name();
    }
    private Function covertSystemNo(String systemNo) {
        if(CommonConst.HB.equals(systemNo)){
            return Function.BALANCE_TRANSFER;
        }
        return Function.valueOf(systemNo);
    }
}
