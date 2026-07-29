package cn.caijiajia.hbloandeal.service.lendv3.prelend;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BusinessSupplementRecord;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.supplement.SpecialBlockBo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.common.constants.SupplementLoanConstants;
import cn.caijiajia.hbloandeal.common.enums.JudgeEnum;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.domain.SupplementLoanLog;
import cn.caijiajia.hbloandeal.domain.SupplementLoanLogExample;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementLoanLogBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.mapper.SupplementLoanLogMapper;
import cn.caijiajia.hbloandeal.service.BusinessSupplementRecordService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockDealService;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


/**
 * 功能描述：
 * 重资产后置补件处理
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/3/10 11:25 上午
 */

@Service
@Slf4j
public class RiskBlockPostResolver implements LendResolver<PreLendV2Req, PreLendV2Resp> {

    @Resource
    private LendV2CacheService lendV2CacheService;

    @Resource
    private RiskBlockDealService riskBlockDealService;

    @Resource
    private SupplementLoanService supplementLoanService;

    @Resource
    private SupplementLoanLogMapper supplementLoanLogMapper;

    @Resource
    private ModelMapper modelMapper;

    @Autowired
    private BusinessSupplementRecordService recordService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private Configs configs;

    @Override
    public PreLendV2Resp resolveLendProcess(PreLendV2Req preLendV2Req) {


        //获取业务补件流水
        BusinessSupplementRecord record = recordService.queryRecord();
        SupplementBlockInfo postSupplementBlockInfo = lendV2CacheService.getLendBlockPostItem(preLendV2Req.getLoanLifeToken());
        if (null == postSupplementBlockInfo || CollectionUtils.isEmpty(postSupplementBlockInfo.getSupplementItems())) {
            record.setNeedExecutePostSupplement(JudgeEnum.NO.name());
            recordService.storageRecord(record);
            lendPrepositionRecordService.lendSubmitSupplementRecord("0",null,preLendV2Req.getLoanLifeToken(),false);
            return null;
        }
        SupplementLoanLogBo bo = new SupplementLoanLogBo();
        supplementLoanService.buildSupplementLoanLogBo(bo);
        bo.setLoanSupplementUniqueId(UUID.randomUUID().toString());
        bo.setLoanLifeToken(preLendV2Req.getLoanLifeToken());
        bo.setSuppScene(SupplementLoanConstants.SUPPLEMENT_IN_LOAN_POST_SCENE);
        // 获取过滤已经执行完成的补件项，然后在更新cache把已经执行完成的补件项过滤掉
        String lockKey = "HBLOANDEAL:RiskBlockPost:" + preLendV2Req.getLoanLifeToken();
        try {
            distributedLock.lock(lockKey);
            List<ExecutionItem> executionItemList = pickExeItem(postSupplementBlockInfo, preLendV2Req);
            log.info("{}_全链路,获取后置执行项：", preLendV2Req.getUid(), JSON.toJSONString(executionItemList));
            // 如果是空的，代表上一个日志记录没有进行补件，则返回缓存中的数据
            if (CollectionUtils.isEmpty(executionItemList)) {
                record.setNeedExecutePostSupplement(JudgeEnum.NO.name());
                lendPrepositionRecordService.lendSubmitSupplementRecord("0",null,preLendV2Req.getLoanLifeToken(),false);
                recordService.storageRecord(record);
                // 如果后置补件没有记录，修改手机号有记录，则会处理增加一个补件记录
                SpecialBlockBo specialBlockBo = lendV2CacheService.getLendBlockSpecialInfo(preLendV2Req.getLoanLifeToken());
                if (null != specialBlockBo && null != specialBlockBo.getChangeMobile()) {
                    supplementLoanService.recordSupplementLoanInfo(bo);
                }
                postSupplementBlockInfo.setSupplementItems(executionItemList);
                lendV2CacheService.cacheLendBlockPostItem(preLendV2Req.getLoanLifeToken(), postSupplementBlockInfo);
                return null;
            }
            postSupplementBlockInfo.setSupplementItems(executionItemList);
            lendV2CacheService.cacheLendBlockPostItem(preLendV2Req.getLoanLifeToken(), postSupplementBlockInfo);
        } finally {
            distributedLock.unlock(lockKey);
        }
        postSupplementBlockInfo.setIsOptionalSupplement(preLendV2Req.getIsOptionalSupplement());
        try {
            lendV2CacheService.cacheH5LendBlockPostSign(preLendV2Req.getLoanLifeToken());
            postSupplementBlockInfo.setLoanLifeToken(preLendV2Req.getLoanLifeToken());
            TryLendV2Resp tryLendV2Resp = (TryLendV2Resp) riskBlockDealService.dealRiskBlock(postSupplementBlockInfo, preLendV2Req.getUid(), bo);
            //单个补通讯录
            tryLendV2Resp = postContactSupplement(preLendV2Req.getLoanLifeToken(),tryLendV2Resp);
            if (null == tryLendV2Resp) {
                record.setNeedExecutePostSupplement(JudgeEnum.NO.name());
                recordService.storageRecord(record);
                lendPrepositionRecordService.lendSubmitSupplementRecord("0",null,preLendV2Req.getLoanLifeToken(),false);
                return null;
            }
            //进入到该方法，如果用户有后置补件，则先终止当前流程，记录业务补件流水
            record.setNeedExecutePostSupplement(JudgeEnum.YES.name());
            recordService.sendMetricsLogger(record);
            lendPrepositionRecordService.lendSubmitSupplementRecord("1",null,preLendV2Req.getLoanLifeToken(),true);

            PreLendV2Resp preLendV2Resp = modelMapper.map(tryLendV2Resp, PreLendV2Resp.class);
            //替换字段为lendSubmitNextStep
            preLendV2Resp.setLendSubmitNextStep(LendSubmitNextStep.valueOf(preLendV2Resp.getNextStep().name()));
            return preLendV2Resp;
        } catch (Exception e) {
            return null;
        }

    }

    public TryLendV2Resp postContactSupplement(String loanLifeToken,TryLendV2Resp tryLendV2Resp){
        List<String> contactSupplementAppFilter = configs.getContactSupplementAppFilter();
        if (null != tryLendV2Resp && AppVersionConfig.supported(AppVersionEnum.CONTACT_SUPPLEMENT, configs)
                && (org.apache.commons.collections4.CollectionUtils.isNotEmpty(contactSupplementAppFilter) &&  contactSupplementAppFilter.contains(ParameterThreadLocal.getRequestChannel()))){
            if (TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT.equals(tryLendV2Resp.getNextStep())){
                //说明是单个补件为通讯录
                lendV2CacheService.cachePostContactSupplement(loanLifeToken,tryLendV2Resp);
                LendPrepositionRecord record = lendPrepositionRecordService.queryAllLendRecord(lendPrepositionRecordService.PRE_LEND_RECORD_ALL,loanLifeToken);
                record.setLendStep(lendPrepositionRecordService.LEND_STEP_PRE_LEND);
                record.setIsSubmit("1");
                record.setBizSerial(loanLifeToken);
                record.setReasonCode("600002");
                record.setReasonDesc("后置单补通讯录逻辑，正常进入下一流程");
                lendPrepositionRecordService.sendMetricsLogger(record);
                return null;
            }
        }
        return tryLendV2Resp;
    }

    /**
     * 过滤实际需要执行的补件项
     *
     * @param postSupplementBlockInfo 缓存中获取的补件项
     * @param preLendV2Req            preLena 参数
     * @return 返回过滤之后的补件
     */
    public List<ExecutionItem> pickExeItem(SupplementBlockInfo postSupplementBlockInfo, PreLendV2Req preLendV2Req) {
        SupplementLoanLogExample example = new SupplementLoanLogExample();
        example.createCriteria().andLoanLifeTokenEqualTo(preLendV2Req.getLoanLifeToken());
        List<SupplementLoanLog> logList = supplementLoanLogMapper.selectByExample(example);
        // 第一次进入没有表记录，则返回缓存中的数据
        if (CollectionUtils.isEmpty(logList)){
            return postSupplementBlockInfo.getSupplementItems();
        }
        boolean alreadyContactSupp = logList.stream().anyMatch(x -> null != x.getContactSuppTime());
        boolean alreadyIdtSupp = logList.stream().anyMatch(x -> null != x.getIdtSuppTime());
        boolean alreadyPhoneListSupp = logList.stream().anyMatch(x -> null != x.getPhonelistSuppTime());
        boolean alreadyInfSupp = logList.stream().anyMatch(x -> null != x.getInfSuppTime());
        log.info("表里贷中补件数据:联系人已完成补件-{}，身份证已完成补件-{}，通讯录信息已完成补件-{}，邮箱信息已完成补件-{}",alreadyContactSupp,alreadyIdtSupp,alreadyPhoneListSupp,alreadyInfSupp);
        List<ExecutionItem> executionItems = new ArrayList<>();
        for (ExecutionItem execItem : postSupplementBlockInfo.getSupplementItems()) {
            Boolean executContact = BlockSupplementInfoType.NEW_CONTACT_INFO.name().equals(execItem.getCode()) && alreadyContactSupp;
            Boolean executIde = BlockSupplementInfoType.IDENTIFICATION_INFO.name().equals(execItem.getCode()) && alreadyIdtSupp;
            Boolean executContactInfo = BlockSupplementInfoType.CONTACT_INFO.name().equals(execItem.getCode()) && alreadyPhoneListSupp;
            Boolean executEmail = BlockSupplementInfoType.EMAIL.name().equals(execItem.getCode()) && alreadyInfSupp;
            if (Boolean.TRUE.equals(executContact || executIde || executContactInfo || executEmail)) {
                continue;
            }
            executionItems.add(execItem);
        }
        return executionItems;
    }
}
