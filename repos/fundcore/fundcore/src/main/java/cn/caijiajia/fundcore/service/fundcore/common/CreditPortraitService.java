package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.CreditPortraitRespBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.CreditPortraitExample;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;
import cn.caijiajia.fundcore.enums.HBAuditStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.CreditPortraitMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.MoreCollectionUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.CommonConstant.FUND_CORE;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.CREDIT_APPLY_NO;

/**
 * creditPortrait 用于接入人行
 */
@Slf4j
@Service
public class CreditPortraitService extends BaseDbService {
    @Autowired
    private CreditPortraitMapper creditPortraitMapper;

    public CreditPortrait queryCreditPortraitByUid(String uid) {
        CreditPortraitExample creditPortraitExample = createCreditPortraitExampleByUid(uid);
        List<CreditPortrait> creditPortraits = creditPortraitMapper.selectByExample(creditPortraitExample);
        return CollectionUtils.isNotEmpty(creditPortraits) ? creditPortraits.get(0) : null;
    }

    public List<CreditPortrait> listByUid(String uid) {
        CreditPortraitExample creditPortraitExample = new CreditPortraitExample();
        initCreditPortraitExampleCriteria().apply(creditPortraitExample).andUidEqualTo(uid).andFlagEqualTo(true);
        List<CreditPortrait> creditPortraits = creditPortraitMapper.selectByExample(creditPortraitExample);
        return creditPortraits;
    }


    public CreditPortraitWithBLOBs queryCreditPortraitWithBlobsByUid(String uid) {
        CreditPortraitExample creditPortraitExample = createCreditPortraitExampleByUid(uid);
        List<CreditPortraitWithBLOBs> creditPortraits = creditPortraitMapper.selectByExampleWithBLOBs(creditPortraitExample);
        return CollectionUtils.isNotEmpty(creditPortraits) ? creditPortraits.get(0) : null;
    }

    public CreditPortraitWithBLOBs queryCreditPortraitWithBlobsByUidAndStatus(String uid, List<String> statusList) {
        CreditPortraitExample creditPortraitExample = createCreditPortraitExampleByUidAndStatus(uid, statusList);
        List<CreditPortraitWithBLOBs> creditPortraits = creditPortraitMapper.selectByExampleWithBLOBs(creditPortraitExample);
        return CollectionUtils.isNotEmpty(creditPortraits) ? creditPortraits.get(0) : null;
    }

    public CreditPortraitWithBLOBs queryCreditPortraitWithBlobsByLawId(String lawId) {
        CreditPortraitExample creditPortraitExample = createCreditPortraitExampleByLawId(lawId);
        List<CreditPortraitWithBLOBs> creditPortraits = creditPortraitMapper.selectByExampleWithBLOBs(creditPortraitExample);
        return CollectionUtils.isNotEmpty(creditPortraits) ? creditPortraits.get(0) : null;
    }

    public CreditPortraitWithBLOBs queryCreditPortraitByApplyNo(String applyNo) {
        CreditPortraitExample creditPortraitExample = createCreditPortraitExampleByApplyNo(applyNo);
        List<CreditPortraitWithBLOBs> creditPortraits = creditPortraitMapper.selectByExampleWithBLOBs(creditPortraitExample);
        return CollectionUtils.isNotEmpty(creditPortraits) ? creditPortraits.get(0) : null;
    }

    public CreditPortraitWithBLOBs queryCreditPortraitByBizSerial(String bizSerial) {
        CreditPortraitExample creditPortraitExample = createCreditPortraitExampleByBizSerial(bizSerial);
        List<CreditPortraitWithBLOBs> creditPortraits = creditPortraitMapper.selectByExampleWithBLOBs(creditPortraitExample);
        return CollectionUtils.isNotEmpty(creditPortraits) ? creditPortraits.get(0) : null;
    }
    public CreditPortraitWithBLOBs queryCreditPortraitByBizSerialAndCreditType(String bizSerial) {
        CreditPortraitExample creditPortraitExample = createCreditPortraitExampleByBizSerial(bizSerial);
        List<CreditPortraitWithBLOBs> creditPortraits = creditPortraitMapper.selectByExampleWithBLOBs(creditPortraitExample);
        return CollectionUtils.isNotEmpty(creditPortraits) ? creditPortraits.get(0) : null;
    }


    public CreditPortraitWithBLOBs queryCreditPortraitByBizSerialAndCreditType(String bizSerial, String creditType) {
        CreditPortraitExample creditPortraitExample = createCreditPortraitExampleByBizSerialAndCreditType(bizSerial, creditType);
        List<CreditPortraitWithBLOBs> creditPortraits = creditPortraitMapper.selectByExampleWithBLOBs(creditPortraitExample);
        return CollectionUtils.isNotEmpty(creditPortraits) ? creditPortraits.get(0) : null;
    }

    public CreditPortraitStatusEnum queryCreditPortraitStatusByUid(String uid) {
        CreditPortrait creditPortrait = queryCreditPortraitByUid(uid);
        return Optional.ofNullable(creditPortrait).map(portrait -> CreditPortraitStatusEnum.valueOf(portrait.getStatus()))
                .orElse(CreditPortraitStatusEnum.UNCREATED);
    }

    public CreditPortraitExample createCreditPortraitExampleByApplyNo(String applyNo) {
        CreditPortraitExample creditPortraitExample = new CreditPortraitExample();
        initCreditPortraitExampleCriteria().apply(creditPortraitExample).andApplyNoEqualTo(applyNo).andFlagEqualTo(true);
        creditPortraitExample.setOrderByClause("updated_at limit 1");
        return creditPortraitExample;
    }

    public CreditPortraitExample createCreditPortraitExampleByBizSerial(String bizSerial) {
        CreditPortraitExample creditPortraitExample = new CreditPortraitExample();
        initCreditPortraitExampleCriteria().apply(creditPortraitExample).andRsv1EqualTo(bizSerial).andFlagEqualTo(true);
        creditPortraitExample.setOrderByClause("updated_at limit 1");
        return creditPortraitExample;
    }

    public CreditPortraitExample createCreditPortraitExampleByBizSerialAndCreditType(String bizSerial, String creditType) {
        CreditPortraitExample creditPortraitExample = new CreditPortraitExample();
        CreditPortraitExample.Criteria criteria = initCreditPortraitExampleCriteria().apply(creditPortraitExample)
                .andRsv1EqualTo(bizSerial)
                .andFlagEqualTo(true);
        if (StringUtils.isNotBlank(creditType)) {
            criteria.andCreditTypeEqualTo(creditType);
        }
        creditPortraitExample.setOrderByClause("updated_at limit 1");
        return creditPortraitExample;
    }

    public CreditPortraitExample createCreditPortraitExampleByUid(String uid) {
        CreditPortraitExample creditPortraitExample = new CreditPortraitExample();
        initCreditPortraitExampleCriteria().apply(creditPortraitExample).andUidEqualTo(uid).andFlagEqualTo(true);
        creditPortraitExample.setOrderByClause("updated_at limit 1");
        return creditPortraitExample;
    }
    public CreditPortraitExample createCreditPortraitExampleByUidAndStatus(String uid, List<String> statusList) {
        CreditPortraitExample creditPortraitExample = new CreditPortraitExample();
        initCreditPortraitExampleCriteria().apply(creditPortraitExample).andUidEqualTo(uid)
                .andStatusIn(statusList)
                .andFlagEqualTo(true);
        creditPortraitExample.setOrderByClause("updated_at limit 1");
        return creditPortraitExample;
    }

    public CreditPortraitExample createCreditPortraitExampleByLawId(String lawId) {
        CreditPortraitExample creditPortraitExample = new CreditPortraitExample();
        initCreditPortraitExampleCriteria().apply(creditPortraitExample).andRsv2EqualTo(lawId).andFlagEqualTo(true);
        creditPortraitExample.setOrderByClause("updated_at limit 1");
        return creditPortraitExample;
    }

    public void creditPortrait(LendTransBo lendTransBo) {
        if (queryCreditPortraitByUid(lendTransBo.getLendForm().getUid()) != null) {
            creditPortraitMapper.deleteByPrimaryKey(queryCreditPortraitByUid(lendTransBo.getLendForm().getUid()).getId());
        }
        CreditPortraitWithBLOBs creditPortrait = new CreditPortraitWithBLOBs();
        creditPortrait.setUid(lendTransBo.getLendForm().getUid());
        creditPortrait.setBank(lendTransBo.getLendForm().getBank());
        creditPortrait.setFlag(true);
        creditPortrait.setHbAuditStatus(HBAuditStatusEnum.UNKNOWN.toString());
        creditPortrait.setStatus(CreditPortraitStatusEnum.UNKNOWN.toString());
        creditPortrait.setRsv1(lendTransBo.getLendForm().getBizSerial());
        creditPortrait.setRsv2(DbKeyThreadlocalStore.getBankThreadLocal());
        Optional.ofNullable(lendTransBo.getLendProcess().getCreditApplyNo()).ifPresent(applyNo -> creditPortrait.setApplyNo(applyNo));
        creditPortraitMapper.insertSelective(creditPortrait);

    }

    @Transactional(rollbackFor = Exception.class)
    public void updatePortrait(String status, LendTransBo lendTransBo, Boolean flag) {
        CreditPortraitWithBLOBs creditPortrait = queryCreditPortraitWithBlobsByUid(lendTransBo.getLendForm().getUid());
        if (creditPortrait != null) {
            CreditPortraitWithBLOBs creditPortraitWithBLOBs = new CreditPortraitWithBLOBs();
            creditPortraitWithBLOBs.setId(creditPortrait.getId());
            Optional.ofNullable(status).ifPresent(state -> creditPortraitWithBLOBs.setStatus(state));
            // 对人行结果预处理，如果是缺失参数等，不再逻辑删除
            if (StringUtils.isBlank(creditPortrait.getMessage())) {
                Optional.ofNullable(flag).ifPresent(tmp -> creditPortraitWithBLOBs.setFlag(tmp));
            }
            Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getRegisterNo)
                    .ifPresent(registerNo -> creditPortraitWithBLOBs.setApplyNo(registerNo));
            Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getUserRegisterResult)
                    .map(UserRegisterResult::getRetMsg).ifPresent(retMsg -> {
                        if (StringUtils.isNotBlank(creditPortrait.getMessage())) {
                            creditPortraitWithBLOBs.setMessage(retMsg + creditPortrait.getMessage());
                        } else {
                            creditPortraitWithBLOBs.setMessage(retMsg);
                        }
                    });
            Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getUserRegisterResult)
                    .map(UserRegisterResult::getRespInfo).ifPresent(respInfo -> creditPortraitWithBLOBs.setRespInfo(respInfo));
            Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getUserRegisterResult)
                    .map(UserRegisterResult::getUserId).ifPresent(userId -> creditPortraitWithBLOBs.setCertNo(userId));
            Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getUserRegisterResult)
                    .map(UserRegisterResult::getRefuseSource).ifPresent(source -> creditPortraitWithBLOBs.setRsv2(source));
            creditPortraitWithBLOBs.setRsv1(lendTransBo.getLendForm().getBizSerial());
            updateByPrimaryKeySelective(creditPortraitWithBLOBs);
        }
    }

    public void updatePortrait(LendTransBo lendTransBo, String message) {
        CreditPortraitWithBLOBs creditPortrait = queryCreditPortraitWithBlobsByUid(lendTransBo.getLendForm().getUid());
        if (creditPortrait != null) {
            CreditPortraitWithBLOBs creditPortraitWithBLOBs = new CreditPortraitWithBLOBs();
            creditPortraitWithBLOBs.setId(creditPortrait.getId());
            String msg = StringUtils.isNotBlank(creditPortrait.getMessage()) ? creditPortrait.getMessage() + message : message;
            creditPortraitWithBLOBs.setMessage(msg);
            creditPortraitWithBLOBs.setRsv2(FUND_CORE);
            updateByPrimaryKeySelective(creditPortraitWithBLOBs);
        }
    }

    public void updatePortrait(LendTransBo lendTransBo) {
        CreditPortraitWithBLOBs creditPortrait = queryCreditPortraitWithBlobsByUid(lendTransBo.getLendForm().getUid());
        if (creditPortrait != null) {
            CreditPortraitWithBLOBs creditPortraitWithBLOBs = new CreditPortraitWithBLOBs();
            creditPortraitWithBLOBs.setId(creditPortrait.getId());
            creditPortraitWithBLOBs.setRespInfo(lendTransBo.getLendProcess().getPortraitResult().getCreditResult());
            creditPortraitWithBLOBs.setApplyNo(lendTransBo.getLendProcess().getPortraitResult().getBussSeqNo() != null
                    ? lendTransBo.getLendProcess().getPortraitResult().getBussSeqNo() : lendTransBo.getDataJson().getString(CREDIT_APPLY_NO));
            creditPortraitWithBLOBs.setMessage(lendTransBo.getLendProcess().getPortraitResult().getRetMsg());
            creditPortraitWithBLOBs.setRsv2(lendTransBo.getLendProcess().getPortraitResult().getIsFundRetMsg() == null ? lendTransBo.getBank() : (lendTransBo.getLendProcess().getPortraitResult().getIsFundRetMsg() ? lendTransBo.getBank() : FUND_CORE));
            StatusEnum statusEnum = lendTransBo.getLendProcess().getPortraitResult().getStatus();
            String status;
            switch (statusEnum) {
                case SUCCESS:
                case FAIL:
                    status = statusEnum.toString();
                    break;
                default:
                    status = CreditPortraitStatusEnum.UNKNOWN.toString();
                    break;
            }
            creditPortraitWithBLOBs.setStatus(status);
            updateByPrimaryKeySelective(creditPortraitWithBLOBs);
        }
    }

    public void updateSelectPortrait(String uid, CreditPortraitWithBLOBs record) {
        CreditPortraitExample example = new CreditPortraitExample();
        initCreditPortraitExampleCriteria().apply(example)
                .andUidEqualTo(uid);

        creditPortraitMapper.updateByExampleSelective(record, example);
    }

    public Integer updatePortraitByCallBack(String applyNo, String respInfo, String status, String msg) {
        CreditPortraitWithBLOBs portrait = queryCreditPortraitByApplyNo(applyNo);
        if (portrait != null
                && CreditPortraitStatusEnum.UNKNOWN.name().equals(portrait.getStatus())) {
            CreditPortraitWithBLOBs creditPortraitWithBLOBs = new CreditPortraitWithBLOBs();
            creditPortraitWithBLOBs.setId(portrait.getId());
            creditPortraitWithBLOBs.setStatus(status);
            creditPortraitWithBLOBs.setRespInfo(respInfo);
            creditPortraitWithBLOBs.setMessage(msg);
            return updateByPrimaryKeySelective(creditPortraitWithBLOBs);
        }
        return 0;
    }

    public List<CreditPortrait> getListsByTime(Date date) {
        CreditPortraitExample creditPortraitExample = new CreditPortraitExample();
        initCreditPortraitExampleCriteria().apply(creditPortraitExample).andCreatedAtLessThan(new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate())
                .andCreatedAtGreaterThan(new DateTime(date).withTimeAtStartOfDay().toDate());
        List<CreditPortrait> creditPortraits = creditPortraitMapper.selectByExample(creditPortraitExample);
        return CollectionUtils.isNotEmpty(creditPortraits) ? creditPortraits : null;
    }


    /**
     * 新增审核数据，lawId为上游传入，非必填
     *
     * @param lendTransBo
     * @param lawId
     * @return
     */
    public int saveCreditPortrait(LendTransBo lendTransBo, String lawId, JSONObject respJson) {
        CreditPortraitWithBLOBs portrait = queryCreditPortraitByBizSerial(lendTransBo.getBizSerial());
        if (portrait != null) {
            return 0;
        }
        CreditPortraitWithBLOBs creditPortrait = createCreditPortrait(lendTransBo, lawId);

        if (!respJson.isEmpty()) {
            creditPortrait.setRespInfo(respJson.toJSONString());
        }

        return creditPortraitMapper.insertSelective(creditPortrait);

    }

    /**
     * 初始化人行提审记录表
     *
     * @param lendTransBo 业务流上下文
     * @param lawId       lawId
     * @return
     */
    private CreditPortraitWithBLOBs createCreditPortrait(LendTransBo lendTransBo, String lawId) {

        CreditPortraitWithBLOBs creditPortrait = new CreditPortraitWithBLOBs();

        creditPortrait.setUid(lendTransBo.getLendForm().getUid());
        creditPortrait.setBank(lendTransBo.getLendForm().getBank());
        creditPortrait.setFlag(true);
        creditPortrait.setHbAuditStatus(HBAuditStatusEnum.UNKNOWN.toString());
        creditPortrait.setStatus(CreditPortraitStatusEnum.UNKNOWN.toString());
        creditPortrait.setRsv1(lendTransBo.getLendForm().getBizSerial());
        Optional.ofNullable(lendTransBo.getLendForm()).ifPresent(v -> creditPortrait.setCertNo(v.getIdNo()));
        creditPortrait.setRsv2(lawId);

        return creditPortrait;
    }

    public int saveCreditPortrait(LendTransBo lendTransBo, String lawId, String applyNo) {
        CreditPortraitWithBLOBs portrait = queryCreditPortraitByBizSerial(lendTransBo.getBizSerial());
        if (portrait != null) {
            return 0;
        }
        CreditPortraitWithBLOBs creditPortrait = createCreditPortrait(lendTransBo, lawId);

        creditPortrait.setApplyNo(applyNo);


        return creditPortraitMapper.insertSelective(creditPortrait);

    }

    /**
     * 保存人行信息表 新增场景字段
     *
     * @param lendTransBo lendTransBo
     * @param lawId lawId
     * @param creditType creditType
     * @param creditScene creditScene
     */
    public void saveCreditPortraitNew(LendTransBo lendTransBo, String lawId,
                                      String applyNo, String creditType, String creditScene) {
        CreditPortraitWithBLOBs portrait = queryCreditPortraitByBizSerialAndCreditType(lendTransBo.getBizSerial(), creditType);
        if (portrait != null) {
            return;
        }
        CreditPortraitRespBo creditPortraitRespBo = new CreditPortraitRespBo();
        creditPortraitRespBo.setCreditScene(creditScene);
        Optional.ofNullable(lendTransBo.getDataJson()).ifPresent(json -> creditPortraitRespBo.setLawId(json.getString("lawId")));
        CreditPortraitWithBLOBs creditPortrait = createCreditPortrait(lendTransBo, lawId);
        creditPortrait.setApplyNo(applyNo);
        creditPortrait.setCreditType(creditType);
        creditPortrait.setRespInfo(JSONObject.toJSONString(creditPortraitRespBo));
        creditPortraitMapper.insertSelective(creditPortrait);
    }


    public int updateApplyNo(String applyNo, String bizSerial) {
        CreditPortraitWithBLOBs portrait = queryCreditPortraitByBizSerial(bizSerial);
        if (portrait != null
                && CreditPortraitStatusEnum.UNKNOWN.name().equals(portrait.getStatus())) {
            CreditPortraitWithBLOBs creditPortraitWithBLOBs = new CreditPortraitWithBLOBs();
            creditPortraitWithBLOBs.setId(portrait.getId());
            creditPortraitWithBLOBs.setApplyNo(applyNo);
            return updateByPrimaryKeySelective(creditPortraitWithBLOBs);
        }
        return 0;
    }

    /**
     * 更新人行结果
     *
     * @param result
     * @param bizSerial
     * @return
     */
    public int updateCreditPortraitDone(CreditPortraitResult result, String bizSerial, Map<String, Object> facts) {
        String creditType = facts.containsKey(DecisionInputConstant.CREDIT_TYPE) ? (String) facts.get(DecisionInputConstant.CREDIT_TYPE) : null;
        CreditPortraitWithBLOBs portrait = queryCreditPortraitByBizSerialAndCreditType(bizSerial, creditType);
        if (portrait != null
                && CreditPortraitStatusEnum.UNKNOWN.name().equals(portrait.getStatus())) {
            CreditPortraitWithBLOBs creditPortraitWithBLOBs = new CreditPortraitWithBLOBs();
            creditPortraitWithBLOBs.setId(portrait.getId());
            creditPortraitWithBLOBs.setMessage(result.getRetMsg());
            creditPortraitWithBLOBs.setStatus(result.getStatus().name());
            if (StringUtils.isNotBlank(portrait.getRespInfo()) && result.getRespJson() != null) {
                JSONObject respJson = JSONObject.parseObject(portrait.getRespInfo());
                respJson.putAll(result.getRespJson());
                creditPortraitWithBLOBs.setRespInfo(respJson.toJSONString());
            } else {
                Optional.ofNullable(result.getRespJson()).ifPresent(v -> creditPortraitWithBLOBs.setRespInfo(v.toJSONString()));
            }
            Optional.ofNullable(result.getApplyNo()).ifPresent(creditPortraitWithBLOBs::setApplyNo);
            // 设置还呗状态
            Optional.ofNullable(result.getHbAuditStatus()).ifPresent(creditPortraitWithBLOBs::setHbAuditStatus);
            return updateByPrimaryKeySelective(creditPortraitWithBLOBs);
        }
        return 0;
    }

    /**
     * 根据主键更新人行数据
     *
     * @param creditPortrait
     */
    public int updateByPrimaryKeySelective(CreditPortraitWithBLOBs creditPortrait) {
        return creditPortraitMapper.updateByPrimaryKeySelective(creditPortrait);
    }

    /**
     * 按流水号和资方查询CreditPortrait
     *
     * @param bizSerial bizSerial
     * @param bank bank
     * @return {@link List }<{@link CreditPortrait }>
     */
    public List<CreditPortrait> queryCreditPortraitByBizSerialAndBank(String bizSerial, String bank) {
        CreditPortraitExample creditPortraitExample = new CreditPortraitExample();
        creditPortraitExample.createCriteria().andRsv1EqualTo(bizSerial).andFlagEqualTo(true).andBankEqualTo(bank);
        return creditPortraitMapper.selectByExample(creditPortraitExample);
    }

    /**
     * 根据状态获取数据
     *
     * @param uid
     * @param status
     * @return
     */
    public CreditPortrait queryCreditPortraitByUidAndStatus(String uid, String status) {
        CreditPortraitExample creditPortraitExample = new CreditPortraitExample();
        initCreditPortraitExampleCriteria().apply(creditPortraitExample).andUidEqualTo(uid).andStatusEqualTo(status);
        creditPortraitExample.setOrderByClause("created_at limit 1");
        return findOneCreditPortrait(creditPortraitExample);
    }

    /**
     * 查找一个人行记录
     *
     * @param creditPortraitExample
     * @return
     */
    private CreditPortrait findOneCreditPortrait(CreditPortraitExample creditPortraitExample) {
        List<CreditPortrait> creditPortraits = creditPortraitMapper.selectByExample(creditPortraitExample);
        return MoreCollectionUtils.getFirst(creditPortraits);
    }

    /**
     * 卡单的时候，更新描述
     */
    public void updateCreditPortraitByBizSerials(String bizSerial, CreditPortraitResult result) {
        if (StringUtils.isNotBlank(result.getRetMsg())) {
            CreditPortraitWithBLOBs portrait = queryCreditPortraitByBizSerial(bizSerial);
            if (portrait != null && StringUtils.isBlank(portrait.getMessage())) {
                portrait.setMessage(result.getRetMsg().length() >= 45 ? result.getRetMsg().substring(0, 45) : result.getRetMsg());
                updateByPrimaryKeySelective(portrait);
            }
        }
    }

    /**
     * 解析响应信息
     *
     * @param respInfo
     * @return 返回BO
     */
    public CreditPortraitRespBo parseRespInfoToBo(String respInfo) {
        try {
            if (StringUtils.isBlank(respInfo)) {
                return null;
            }
            return JSONObject.parseObject(respInfo, CreditPortraitRespBo.class);
        } catch (Exception e) {
           log.warn("解析响应信息失败，respInfo={}", respInfo);
        }
        return null;
    }
}
