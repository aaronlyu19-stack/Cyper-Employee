package cn.caijiajia.fundcore.service.fundcore.credit.access;

import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.CreditAccessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.ApplyCreditInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.domain.CreditPreInfoExample;
import cn.caijiajia.fundcore.enums.CreditAccessEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.CreditPreInfoMapper;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 授信准入服务类
 *
 * @Author wangjingyuan
 * @Date 2019-10-25 17:09
 * @Version 1.0
 **/
@Slf4j
@Service
public class CreditAccessService {

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CreditAccessChain creditAccessChain;
    @Autowired
    private CreditPreInfoMapper creditPreInfoMapper;

    private static final String CREDIT_PREFIX = "CREDIT:%s:%s";

    /**
     * 当前客户准入判断
     *
     * @param lendTransBo lendTransBo
     * @return L：是否可授信；R：当前授信表数据
     */
    public Tuple<CreditAccessEnum, CreditInfo> isCreditAccess(LendTransBo lendTransBo) {
        CreditInfo creditInfo = getCreditInfo(lendTransBo);
        if (CreditInfoService.CREDIT_PROCESSING_STATUS.contains(creditInfo.getCreditStatus())
                && !creditInfo.getRsv3().equals(lendTransBo.getBizSerial())) {
            return new Tuple<>(CreditAccessEnum.UNKNOWN, null);
        }

        Tuple<CreditAccessEnum, String> creditAccesses = creditAccessChain.isCreditAccess(creditInfo, lendTransBo);
        // 所有许可都通过
        if (creditAccesses == null) {
            return new Tuple<>(CreditAccessEnum.ACCESS, creditInfo);
        }
        // 所有未通过许可都是未知
        else if (creditAccesses.getLeft() == CreditAccessEnum.UNKNOWN) {
            return new Tuple<>(CreditAccessEnum.UNKNOWN, creditInfo);
        } else if (creditAccesses.getLeft() == CreditAccessEnum.QUERY_LIMIT) {
            return new Tuple<>(CreditAccessEnum.QUERY_LIMIT, creditInfo);
        }
        // 未通过许可中包含不可授信
        else {
            return new Tuple<>(CreditAccessEnum.UNACCESS, creditInfo);
        }
    }

    /**
     * 查询用户的授信申请，并在授信申请不存在时创建
     * 分布式锁以确保能够
     *
     * @param lendTransBo lendTransBo
     * @return
     */
    public CreditInfo getCreditInfo(LendTransBo lendTransBo) {
        // 查询授信信息
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        // 授信信息不存在则执行插入
        if (creditInfo == null) {
            String creditLock = String.format(CREDIT_PREFIX, lendTransBo.getBank(), lendTransBo.getUid());
            // 获取分布式锁
            distributedLock.lock(creditLock);
            try {
                // 判断是否依然不存在
                creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                // 依然不存在则执行创建
                if (creditInfo == null) {
                    creditInfoService.insertOrUpdateCreditInfo(ApplyCreditInfo.builder()
                            .uid(lendTransBo.getUid())
                            .bank(lendTransBo.getBank())
                            .assetId(lendTransBo.getAssetId())
                            .shareGroup(lendTransBo.getShareGroup())
                            .bizSerial(lendTransBo.getBizSerial())
                            .build());
                    creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                }
            } finally {
                // 释放分布式锁
                distributedLock.unlock(creditLock);
            }
        }
        return creditInfo;
    }

    /**
     * 记录授信准入返回信息
     * @param uid
     * @param bank
     * @param result
     * @return
     */
    public int insertCreditAdmissonRecord(String uid , String bank ,CreditAccessResult result){
        CreditPreInfo creditAccess = new CreditPreInfo();
        creditAccess.setChannel(bank);
        creditAccess.setApplyNo(result.getApplyNo());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("access",result.getAccess());
        jsonObject.put("accountBind",result.getAccountBind());
        jsonObject.put("userStu",result.getUserStu());
        creditAccess.setExtFiled(JSON.toJSONString(jsonObject));
        creditAccess.setUid(uid);
        creditAccess.setFaceImgSize(result.getFaceImgSize());
        creditAccess.setOcrFrontImgSize(result.getOcrFrontImgSize());
        creditAccess.setOcrBackImgSize(result.getOcrBackImgSize());
        creditAccess.setRespCode(result.getRetCode());
        creditAccess.setRespInfo(JSON.toJSONString(result));
        creditAccess.setAdmissionType(TransType.CREDIT_ADMISSION.name());
        return creditPreInfoMapper.insertSelective(creditAccess);
    }

    /**
     * 记录授信准入返回信息
     * @param uid
     * @param bank
     * @param result
     * @return
     */
    public int insertLendAdmissonRecord(String uid , String bank ,CreditAccessResult result){
        CreditPreInfo creditAccess = new CreditPreInfo();
        creditAccess.setChannel(bank);
        creditAccess.setApplyNo(result.getApplyNo());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("access",result.getAccess());
        jsonObject.put("accountBind",result.getAccountBind());
        jsonObject.put("userStu",result.getUserStu());
        creditAccess.setExtFiled(JSON.toJSONString(jsonObject));
        creditAccess.setUid(uid);
        creditAccess.setFaceImgSize(result.getFaceImgSize());
        creditAccess.setOcrFrontImgSize(result.getOcrFrontImgSize());
        creditAccess.setOcrBackImgSize(result.getOcrBackImgSize());
        creditAccess.setRespCode(result.getRetCode());
        creditAccess.setRespInfo(JSON.toJSONString(result));
        creditAccess.setAdmissionType(TransType.LEND_ADMISSION.name());
        return creditPreInfoMapper.insertSelective(creditAccess);
    }

    /**
     * 根据uid,bank,准入类型查询最新的记录
     * @param uid
     * @param bank
     * @return
     */
    public CreditPreInfo selectLatestRecord(String uid, String bank,String scene){
        CreditPreInfoExample example = new CreditPreInfoExample();
        example.createCriteria().andUidEqualTo(uid).andChannelEqualTo(bank).andAdmissionTypeEqualTo(scene);
        example.setOrderByClause("created_at desc");
        List<CreditPreInfo> accessList = creditPreInfoMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(accessList)){
            return accessList.get(0);
        }
        return null;
    }

    /**
     * 根据uid和bank查询最新的记录
     * @param uid
     * @param bank
     * @return
     */
    public CreditPreInfo selectLatestRecord(String uid, String bank){
        CreditPreInfoExample example = new CreditPreInfoExample();
        example.createCriteria().andUidEqualTo(uid).andChannelEqualTo(bank);
        example.setOrderByClause("created_at desc");
        List<CreditPreInfo> accessList = creditPreInfoMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(accessList)){
            return accessList.get(0);
        }
        return null;
    }

    /**
     * 根据bank查询最新的记录
     * @param bank
     * @return
     */
    public CreditPreInfo selectLatestRecordByBank(String bank){
        CreditPreInfoExample example = new CreditPreInfoExample();
        example.createCriteria().andChannelEqualTo(bank).
                andCreatedAtGreaterThan(DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate());
        example.setOrderByClause("created_at desc limit 1");
        List<CreditPreInfo> accessList = creditPreInfoMapper.selectByExample(example);
        return accessList.get(0);
    }

    /**
     * 主键更新记录,借款试算号
     */

    public int updateRecordById(Long id,String loanTrialNo){
        CreditPreInfo creditPreInfo = new CreditPreInfo();
        creditPreInfo.setId(id);
        creditPreInfo.setLoanTrailNo(loanTrialNo);
        return creditPreInfoMapper.updateByPrimaryKeySelective(creditPreInfo);
    }

    /**
     * 主键更新记录,还款方式
     */

    public int updateRepayMethodById(Long id,String repayMethod){
        CreditPreInfo creditPreInfo = new CreditPreInfo();
        creditPreInfo.setId(id);
        creditPreInfo.setRepayMethod(repayMethod);
        return creditPreInfoMapper.updateByPrimaryKeySelective(creditPreInfo);
    }







}
