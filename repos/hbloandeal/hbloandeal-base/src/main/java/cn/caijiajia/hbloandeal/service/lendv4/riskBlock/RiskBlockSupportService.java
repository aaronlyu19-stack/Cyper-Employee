package cn.caijiajia.hbloandeal.service.lendv4.riskBlock;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.supplement.SpecialBlockBo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementCommonBo;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementLoanLogBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockAndLendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.prelend.RiskBlockPostResolver;
import cn.caijiajia.hbloandeal.service.lendv4.preLend.LendSubmitResolver;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.util.LendSupplementGrayUtils;
import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.lendfacade.common.constans.ExecutionItemType;
import cn.caijiajia.lendfacade.common.resp.LendSubmitResponse;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.riskbizcore.common.bo.ContactSupplementResBo;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.service.LendPrepositionRecordService.*;
import static cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants.*;

/**
 * 借款4.0 补件阻断支持类
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class RiskBlockSupportService {

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private RiskBlockAndLendRouteResolver riskBlockAndLendRouteResolver;

    @Autowired
    private LendBlockService lendBlockService;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;

    @Autowired
    private LendSubmitResolver lendSubmitResolver;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private RiskBlockPostResolver riskBlockPostResolver;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private SupplementLoanService supplementLoanService;

    @Autowired
    private LendSupplementGrayUtils lendSupplementGrayUtils;

    @Resource
    private ModelMapper modelMapper;

    /**
     * 组装前置补件(4.0最终版仅支持通讯录)
     *
     * @param loanLifeToken 借款生命周期
     * @param executionItemV2List 借款4.0风险补件列表
     * @param supplementBlockInfo 贷中补件参数
     * @return List<ExecutionItemV2> 借款4.0风险补件列表
     */
    public void buildPreRiskBlockSupplement(String loanLifeToken,List<ExecutionItemV2> executionItemV2List,SupplementBlockInfo supplementBlockInfo){
        //支持多种补件类型
        if (lendSupplementGrayUtils.getPreRiskContactSupplement() == 0){
            executionItemV2List = dealContactInfoSupplement(executionItemV2List,supplementBlockInfo,loanLifeToken);
        }
        supplementBlockInfo.setSupplementItems(conversionToOldItem(executionItemV2List));
    }


    /**
     * 处理联系人
     * @param executionItemV2List 借款4.0风险补件列表
     * @param supplementBlockInfo 贷中补件参数
     * @param loanLifeToken 借款生命周期
     * @return List<ExecutionItemV2> 借款4.0风险补件列表
     */
    private List<ExecutionItemV2> dealContactInfoSupplement(List<ExecutionItemV2> executionItemV2List,SupplementBlockInfo supplementBlockInfo,String loanLifeToken){
        List<String> blockContactType = Arrays.asList(
                BlockSupplementInfoType.CONTACT_1.name(),
                BlockSupplementInfoType.CONTACT_2.name(),
                BlockSupplementInfoType.CONTACT_3.name(),
                BlockSupplementInfoType.CONTACT_4.name());
        //转化成3.0的执行项
        List<ExecutionItem> allItems = conversionToOldItem(executionItemV2List);
        //获取需要补件的联系人列表
        List<ExecutionItem> blockContactItems = allItems.stream().filter(x-> blockContactType.contains(x.getCode())).collect(Collectors.toList());
        ContactSupplementResBo conSupBo = riskBlockAndLendRouteResolver.getContactItem(blockContactItems);
        if (null != conSupBo) {
            String contactType = conSupBo.getForceContactCount() <= 0 ? ExecutionItemType.COMMON.name() : ExecutionItemType.FORCE.name();
            allItems = allItems.stream().filter(x -> !blockContactType.contains(x.getCode())).collect(Collectors.toList());
            allItems.add(ExecutionItem.builder().code(BlockSupplementInfoType.NEW_CONTACT_INFO.name()).type(contactType).build());
            supplementBlockInfo.setContact(conSupBo);
        }
        // 解析是否有修改手机号；
        List<ExecutionItem> modifyMobileItems = allItems.stream().filter(x ->
                BlockSupplementInfoType.MOBILE_PHONE_INFO.name().equals(x.getCode())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(modifyMobileItems)) {
            ExecutionItem executionItem =  modifyMobileItems.get(0);
            //TODO 3.0此处是缓存下来，1 后置补件需要 2 动码需要
            SpecialBlockBo specialBlockBo = new SpecialBlockBo();
            specialBlockBo.setChangeMobile(executionItem);
            cacheService.cacheLendBlockSpecialInfo(loanLifeToken, specialBlockBo);
        }
        return conversionToNewItem(allItems);
    }


    /**
     * 转化成旧的ExecutionItem
     * @param executionItemV2List 借款4.0风险补件列表
     * @return List<ExecutionItem> 借款3.0风险补件列表
     */
    public List<ExecutionItem> conversionToOldItem(List<ExecutionItemV2> executionItemV2List){
        List<ExecutionItem> oldItems = Lists.newArrayList();
        executionItemV2List.forEach(x -> {
            oldItems.add(ExecutionItem.builder().code(x.getCode()).type(x.getType()).reason(x.getReason()).build());
        });
        return oldItems;
    }


    /**
     * 转化成新的ExecutionItem
     * @param executionItemList 借款3.0风险补件列表
     * @return List<ExecutionItemV2> 借款4.0风险补件列表
     */
    private List<ExecutionItemV2> conversionToNewItem(List<ExecutionItem> executionItemList){
        List<ExecutionItemV2> newItems = Lists.newArrayList();
        executionItemList.forEach(x -> {
            ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
            executionItemV2.setCode(x.getCode());
            executionItemV2.setType(x.getType());
            executionItemV2.setReason(x.getReason());
            newItems.add(executionItemV2);
        });
        return newItems;
    }

    /**
     * 前置补件-处理补件后续的阻断类型
     * @param uid 用户id
     * @param lendRiskBlockResp 风险返回的贷中补件信息
     * @param loanLifeToken 借款生命周期
     * @param supplementCommonBo 贷中补件对客信息
     * @param record 前置表
     * @return TryLendV2Resp 借款第一步返回
     */
    public TryLendV2Resp dealLendRiskBlockType(String uid, LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp,String loanLifeToken, SupplementCommonBo supplementCommonBo, LendPrepositionRecord record){
        String riskBlockType = lendRiskBlockResp.getRiskBlockType();
        //处理通讯录 block 在此处直接处理返回
        if (TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT.equals(supplementCommonBo.getNextStep()) && LendRiskBlockType.BLOCK.name().equals(riskBlockType)){
            TryLendV2Resp resp = (TryLendV2Resp) supplementCommonBo;
            //添加异步补通讯录标识
            resp.setNeedSupplementContact(true);
            //添加阻断弹框对客信息
            return buildLendRiskBlockType(uid,LendRiskBlockType.BLOCK.name(),resp,lendRiskBlockResp);
        }
        //处理通讯录 pass 在走完借款第一步后处理,不在此处
        supplementCommonBo = riskBlockAndLendRouteResolver.contactSupplement(loanLifeToken,supplementCommonBo,record);
        if (null == supplementCommonBo){
            return null;
        }
        //借款4.0能走到此处，说明前置支持多种补件，不仅仅是通讯录,记录前置补件流水
        TryLendV2Resp resp = (TryLendV2Resp) supplementCommonBo;

        return buildLendRiskBlockType(uid,riskBlockType,resp,lendRiskBlockResp);
    }

    /**
     * 后置补件 - 处理补件后续的阻断类型
     * @param uid 用户id
     * @param lendRiskBlockResp 风险返回的贷中补件信息
     * @param loanLifeToken 借款生命周期
     * @param supplementCommonBo 贷中补件对客信息
     * @return PreLendV2Resp 借款第一步返回
     */

    @FlowNode(nodeId= HbloandealServiceMapConstant.HBLOANDEAL_PRELEND_SUPPLEMENT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public PreLendV2Resp dealPostLendRiskBlockType(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, LendSubmitResp.LendRiskBlockRespForLendSubmit lendRiskBlockResp, @FlowNodeBizData(type = ContextBizDataType.NO) String loanLifeToken, SupplementCommonBo supplementCommonBo, LendSubmitResp lendSubmitResp, PreLendV2Req preLendV2Req){
        String riskBlockType = lendRiskBlockResp.getRiskBlockType();
        //补通讯录 + block 直接处理返回
        if (TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT.equals(supplementCommonBo.getNextStep()) && LendRiskBlockType.BLOCK.name().equals(riskBlockType)){
            TryLendV2Resp tryLendV2Resp = (TryLendV2Resp) supplementCommonBo;
            PreLendV2Resp resp = modelMapper.map(tryLendV2Resp, PreLendV2Resp.class);
            //添加异步补通讯录标识
            resp.setNeedSupplementContact(true);
            //添加阻断弹框对客信息
            return buildPostLendRiskBlockType(uid,LendRiskBlockType.BLOCK.name(),resp,lendRiskBlockResp,loanLifeToken);
        }

        //补通讯录 + PASS 直接通过
        if (TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT.equals(supplementCommonBo.getNextStep()) && LendRiskBlockType.PASS.name().equals(riskBlockType)){
            //构建正常返回体
            PreLendV2Resp resp = PreLendV2Resp.builder()
                    .lendSubmitNextStep(LendSubmitNextStep.TRANSACTION_CODE)
                    .transactionCode(lendSubmitResolver.buildTransactionCodeParams(preLendV2Req, LendSubmitResponse.builder().assetBank(lendSubmitResp.getAssetBank()).assetProductId(lendSubmitResp.getAssetProductId()).build()))
                    .contactInfo(supplementCommonBo.getContactInfo())
                    .loanSupplementUniqueId(supplementCommonBo.getLoanSupplementUniqueId())
                    .needSupplementContact(true)
                    .riskBlockType(LendRiskBlockType.PASS.name())
                    .build();
            // 贷中补件重构
            Integer supplementSkipUpperLimit = supplementCommonBo.getSupplementSkipUpperLimit();
            if (null != supplementSkipUpperLimit){
                resp.setSupplementSkipUpperLimit(supplementSkipUpperLimit);
            }
            //记录前置表
            for (ExecutionItemV2 executionItemV2 : lendRiskBlockResp.getExecutionItemV2List()) {
                //记录前置日志表
                lendPrepositionRecordService.recordSupplementType(PRE_LEND_RECORD_ALL, loanLifeToken, executionItemV2.getSupplier(), POST_RISK_AND_PASS_TEXT, "688886", null);
            }
            return resp;
        }
        //处理补件后续的阻断类型
        TryLendV2Resp tryLendV2Resp = (TryLendV2Resp) supplementCommonBo;
        PreLendV2Resp resp = modelMapper.map(tryLendV2Resp, PreLendV2Resp.class);
        return buildPostLendRiskBlockType(uid,riskBlockType,resp,lendRiskBlockResp,loanLifeToken);
    }



    /**
     * 前置补件-构建补件后续的阻断对客话术（通用）- 在原有 tryLend 返回值的基础上添加 riskBlockType 和 阻断弹框信息
     * @param uid 用户id
     * @param riskBlockType 补件后阻断类型
     * @param resp 借款第一步返回
     * @param lendRiskBlockResp 风险返回的贷中补件信息
     * @return TryLendV2Resp 借款第一步返回
     */
    public TryLendV2Resp buildLendRiskBlockType(String uid,String riskBlockType,TryLendV2Resp resp,LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp){
        //补件后 PASS
        if (LendRiskBlockType.PASS.name().equals(riskBlockType)){
            resp.setRiskBlockType(LendRiskBlockType.PASS.name());
            //记录前置日志表
            lendPrepositionRecordService.recordSupplementType(TRY_LEND_RECORD_ALL,null,SUPPLEMENT_TYPE_RISK,RISK_AND_PASS_TEXT,"888886",null);
            return resp;
        }
        //补件后 BLOCK
        if (LendRiskBlockType.BLOCK.name().equals(riskBlockType)){
            TryLendV2Resp lendV2Resp = lendBlockService.buildForceBlockInfo(uid,lendRiskBlockResp);
            if (null == lendV2Resp){
                return resp;
            }
            if (null != lendV2Resp.getConfirmInfo()){
                resp.setBlockConfirmInfo(lendV2Resp.getConfirmInfo());
                resp.setRiskBlockType(LendRiskBlockType.BLOCK.name());
                //记录前置日志表
                lendPrepositionRecordService.recordSupplementType(TRY_LEND_RECORD_ALL,null,SUPPLEMENT_TYPE_RISK_AND_BLOCK,RISK_AND_BLOCK_TEXT,lendRiskBlockResp.getRiskRespCode(),lendRiskBlockResp.getRbDeregulationDate());
                return resp;
            }
            if (null != lendV2Resp.getAlertInfo()){
                resp.setBlockAlertInfo(lendV2Resp.getAlertInfo());
                resp.setRiskBlockType(LendRiskBlockType.BLOCK.name());
                //记录前置日志表
                lendPrepositionRecordService.recordSupplementType(TRY_LEND_RECORD_ALL,null,SUPPLEMENT_TYPE_RISK_AND_BLOCK,RISK_AND_BLOCK_TEXT,lendRiskBlockResp.getRiskRespCode(),lendRiskBlockResp.getRbDeregulationDate());
                return resp;
            }
            return resp;
        }
        return resp;
    }


    /**
     * 前置补件（通讯录+PASS）-借款第一步完成后构建对客信息
     * @param uid 用户id
     * @param loanLifeToken 借款生命周期
     * @param resp 借款第一步返回
     * @param req 借款第一步参数
     * @return TryLendV2Resp 借款第一步返回
     */
    public TryLendV2Resp preContactLendInfo(String uid, String loanLifeToken,TryLendV2Resp resp,TryLendV2Req req){
        // 如果是前置补件，且单补通讯录的话，需要添加通讯录相关信息
        SupplementCommonBo commonBo = cacheService.queryContactSupplement(loanLifeToken);
        if (null == commonBo){
            return resp;
        }
        resp.setContactInfo(commonBo.getContactInfo());
        resp.setLoanSupplementUniqueId(commonBo.getLoanSupplementUniqueId());
        resp.setNeedSupplementContact(true);
        try{
            LendMatchV2Resp matchV2Resp = cacheService.queryLendMatchV2(loanLifeToken);
            LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp = matchV2Resp.getLendRiskBlockResp();
            if (null == lendRiskBlockResp){
                return resp;
            }
            return buildLendRiskBlockType(uid,lendRiskBlockResp.getRiskBlockType(),resp,lendRiskBlockResp);
        }catch (Exception e){
            log.info("前置补件-借款第一步完成后构建对客信息异常");
        }
        return resp;
    }

    /**
     * 后置补件 - 构建补件后续的阻断对客话术（通用）- 在原有 preLend 返回值的基础上添加 riskBlockType 和 阻断弹框信息
     * @param uid 用户id
     * @param riskBlockType 补件后阻断类型
     * @param resp 借款第三步返回
     * @param lendRiskBlockResp 风险返回的贷中补件信息
     * @return PreLendV2Resp 借款第三步返回
     */
    public PreLendV2Resp buildPostLendRiskBlockType(String uid, String riskBlockType, PreLendV2Resp resp, LendSubmitResp.LendRiskBlockRespForLendSubmit lendRiskBlockResp,String loanLifeToken){

        //替换字段为lendSubmitNextStep
        resp.setLendSubmitNextStep(LendSubmitNextStep.valueOf(resp.getNextStep().name()));

        //补件后 PASS
        if (LendRiskBlockType.PASS.name().equals(riskBlockType)){
            resp.setRiskBlockType(LendRiskBlockType.PASS.name());
            for (ExecutionItemV2 executionItemV2 : lendRiskBlockResp.getExecutionItemV2List()) {
                //记录前置日志表
                lendPrepositionRecordService.recordSupplementType(PRE_LEND_RECORD_ALL, loanLifeToken, executionItemV2.getSupplier(), POST_RISK_AND_PASS_TEXT, "688886", null);
            }
            return resp;
        }
        //补件后 BLOCK
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockRespForLendMatch = JSON.parseObject(JSON.toJSONString(lendRiskBlockResp),LendMatchV2Resp.LendRiskBlockRespForLendMatch.class);
        if (LendRiskBlockType.BLOCK.name().equals(riskBlockType)){
            TryLendV2Resp lendV2Resp = lendBlockService.buildForceBlockInfo(uid,lendRiskBlockRespForLendMatch);
            if (null == lendV2Resp){
                return resp;
            }
            if (null != lendV2Resp.getAlertInfo()){
                resp.setRiskBlockType(LendRiskBlockType.BLOCK.name());
                resp.setBlockAlertInfo(lendV2Resp.getAlertInfo());
                resp.setReasonCode(lendRiskBlockResp.getRiskRespCode());
                resp.setReasonDesc(lendV2Resp.getAlertInfo().getMessage());
                //记录前置日志表
                lendPrepositionRecordService.recordSupplementType(PRE_LEND_RECORD_ALL,loanLifeToken,SUPPLEMENT_TYPE_RISK_AND_BLOCK,POST_RISK_AND_BLOCK_TEXT,lendRiskBlockResp.getRiskRespCode(),null);
                return resp;
            }
            if (null != lendV2Resp.getConfirmInfo()){
                resp.setRiskBlockType(LendRiskBlockType.BLOCK.name());
                resp.setBlockConfirmInfo(lendV2Resp.getConfirmInfo());
                resp.setReasonCode(lendRiskBlockResp.getRiskRespCode());
                resp.setReasonDesc(lendV2Resp.getConfirmInfo().getMessage());
                //记录前置日志表
                lendPrepositionRecordService.recordSupplementType(PRE_LEND_RECORD_ALL,loanLifeToken,SUPPLEMENT_TYPE_RISK_AND_BLOCK,POST_RISK_AND_BLOCK_TEXT,lendRiskBlockResp.getRiskRespCode(),null);
                return resp;
            }
            return resp;
        }
        return resp;
    }

    /**
     * 后置补件 - 构建贷中补件参数
     * @param preLendV2Req 借款第三步入参
     * @param bizType 业务类型
     * @param loanLifeToken 借款生命周期
     * @param needSupplementItems 风险返回的需要补件的列表
     * @param supplementLoanLogBo 贷中补件日志表
     * @return SupplementBlockInfo 贷中补件参数bo
     */
    public SupplementBlockInfo buildPostSupplementBlock(PreLendV2Req preLendV2Req,String bizType,String loanLifeToken,List<ExecutionItem> needSupplementItems,SupplementLoanLogBo supplementLoanLogBo){
        //初始化补件参数
        SupplementBlockInfo needSupplementBlockInfo = new SupplementBlockInfo();
        needSupplementBlockInfo.setBizType(bizType);
        needSupplementBlockInfo.setLoanLifeToken(loanLifeToken);
        needSupplementBlockInfo.setSupplementItems(needSupplementItems);
        needSupplementBlockInfo.setIsOptionalSupplement(preLendV2Req.getIsOptionalSupplement());

        //结合补件表做是否已经补件的check
        String lockKey = "HBLOANDEAL-LendV4:RiskBlockPost:" + preLendV2Req.getLoanLifeToken();
        try {
            distributedLock.lock(lockKey);
            //把联系人转化
            List<String> blockContactType = Arrays.asList(BlockSupplementInfoType.CONTACT_1.name(), BlockSupplementInfoType.CONTACT_2.name(), BlockSupplementInfoType.CONTACT_3.name(), BlockSupplementInfoType.CONTACT_4.name());
            List<ExecutionItem> blockContactItems = needSupplementItems.stream().filter(x ->
                    blockContactType.contains(x.getCode())).collect(Collectors.toList());
            ContactSupplementResBo conSupBo = riskBlockAndLendRouteResolver.getContactItem(blockContactItems);
            if (null != conSupBo) {
                String contactType = conSupBo.getForceContactCount() > 0 ? ExecutionItemType.FORCE.name() : ExecutionItemType.COMMON.name();
                needSupplementItems = needSupplementItems.stream().filter(x -> BooleanUtils.isFalse(blockContactType.contains(x.getCode()))).collect(Collectors.toList());
                needSupplementItems.add(ExecutionItem.builder().code(BlockSupplementInfoType.NEW_CONTACT_INFO.name()).type(contactType).build());
                needSupplementBlockInfo.setContact(conSupBo);
                needSupplementBlockInfo.setSupplementItems(needSupplementItems);
            }
            log.info("借款4.0后置补件要补件的列表:{}",JSON.toJSONString(needSupplementBlockInfo));

            //实际需要执行的补件项列表
            List<ExecutionItem> executionItemList = riskBlockPostResolver.pickExeItem(needSupplementBlockInfo, preLendV2Req);
            log.info("借款4.0后置补件实际要补件的列表:{}",JSON.toJSONString(executionItemList));

            //无补件返回
            if (CollectionUtils.isEmpty(executionItemList)){
                // 如果后置补件没有记录，修改手机号有记录，则会处理增加一个补件记录
                SpecialBlockBo specialBlockBo = cacheService.getLendBlockSpecialInfo(preLendV2Req.getLoanLifeToken());
                if (null != specialBlockBo && null != specialBlockBo.getChangeMobile()) {
                    supplementLoanService.recordSupplementLoanInfo(supplementLoanLogBo);
                }
                return null;
            }
            needSupplementBlockInfo.setSupplementItems(executionItemList);
        }finally {
            distributedLock.unlock(lockKey);
        }
        return needSupplementBlockInfo;
    }



}
