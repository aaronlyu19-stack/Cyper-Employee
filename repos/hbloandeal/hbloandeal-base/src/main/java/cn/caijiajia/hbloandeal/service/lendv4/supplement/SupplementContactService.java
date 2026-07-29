package cn.caijiajia.hbloandeal.service.lendv4.supplement;

import cn.caijiajia.hbloandeal.bo.SupplementInLoaningConfig;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementContext;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementUpperDegreeBo;
import cn.caijiajia.hbloandeal.lend.v2.common.ContactInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementLoanLogBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockDealService;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.lendfacade.common.constans.ExecutionItemType;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 贷中补件-通讯录处理服务类
 *
 * @author gyk
 * @date 2023/04/24 04:57 PM
 */
@Slf4j
@Service
public class SupplementContactService {

    @Autowired
    private LoanSupplementManage loanSupplementManage;

    @Autowired
    private RiskBlockDealService riskBlockDealService;

    @Autowired
    private SupplementLoanService supplementLoanService;


    /**
     * 构建补件通讯录返回
     *
     * @param uid            用户编码
     * @param context        上下文信息
     * @param logBo          贷中补件日志表
     * @param supplementInfo 贷中补件信息
     * @return 贷中补件返回
     */
    public TryLendV2Resp supplementContact(String uid, SupplementContext context, SupplementLoanLogBo logBo, SupplementBlockInfo supplementInfo){
        log.info("开始尝试处理通讯录补件:{}", JSON.toJSONString(supplementInfo));
        List<ExecutionItem> supplementItems = supplementInfo.getSupplementItems();
        // 是否包含通讯录补件
        boolean containContact = supplementItems.stream().anyMatch(x -> BlockSupplementInfoType.CONTACT_INFO.name().equals(x.getCode()));
        if (BooleanUtils.isNotTrue(containContact)){
            return null;
        }
        // 通讯录补件项灰度,补件次数配置
        SupplementInLoaningConfig inLoaningConfig = context.querySupplementInLoaningConfig(BlockSupplementInfoType.CONTACT_INFO, context.getLoanSupplementItemTypeMap(), context.getSupplementInLoaningConfig());
        // 通讯录页面补件灰度开关
        boolean switchOn = inLoaningConfig != null && 1 == inLoaningConfig.getSupplementSwitch();
        if (BooleanUtils.isNotTrue(switchOn)){
            return null;
        }
        // 单补通讯录
        if (supplementItems.size() == 1){
            String type = supplementItems.get(0).getType();
            // 强补
            if (ExecutionItemType.FORCE.name().equals(type)){
                assert inLoaningConfig != null;
                riskBlockDealService.buildSupplementLoan(BlockSupplementInfoType.CONTACT_INFO, logBo, supplementInfo, true, false);
                supplementLoanService.recordSupplementLoanInfo(logBo);
                return buildSupplementContactResp(logBo,inLoaningConfig,true);
            }
            // 弱补
            if (ExecutionItemType.COMMON.name().equals(type)){
                SupplementUpperDegreeBo upperDegreeBo = loanSupplementManage.supplementUpperDegree(uid, inLoaningConfig, supplementInfo, logBo,BlockSupplementInfoType.CONTACT_INFO);
                if (upperDegreeBo.getHaveTimes()){
                    assert inLoaningConfig != null;
                    TryLendV2Resp resp = buildSupplementContactResp(logBo, inLoaningConfig, false);
                    resp.setSupplementSkipUpperLimit(upperDegreeBo.getSupplementSkipUpperLimit());
                    return resp;
                }
                // 此时已经达到上限，无需补通讯录，即下一步直接动码
                return TryLendV2Resp.builder().nextStep(TryLendV2NextStep.NEXT_STEP_LEND_LOGIC).build();
            }
        }
        // 补件列表
        if(supplementItems.size() > 1){
            ExecutionItem contactItem = supplementItems.stream().filter(x -> BlockSupplementInfoType.CONTACT_INFO.name().equals(x.getCode())).findFirst().orElse(null);
            if (null == contactItem){
                return null;
            }
            // 判断通讯录补件强弱补
            ContactInfo contactInfo = null;
            String type = contactItem.getType();
            if (ExecutionItemType.COMMON.name().equals(type)){
                SupplementUpperDegreeBo upperDegreeBo = loanSupplementManage.supplementUpperDegreeForList(uid, inLoaningConfig,logBo);
                if (upperDegreeBo.getHaveTimes()){
                    assert inLoaningConfig != null;
                    contactInfo = ContactInfo.builder()
                            .uploadContactDetail(1 == inLoaningConfig.getSupplementUploadDetailSwitch())
                            .forceSupplement(false)
                            .build();
                    // 剩余上限次数
                    context.setContactLimitUp(upperDegreeBo.getSupplementSkipUpperLimit());
                    // 记录贷中补件表
                    riskBlockDealService.buildSupplementLoan(BlockSupplementInfoType.CONTACT_INFO, logBo, null, false, true);
                }
                // 记录贷中补件表
                riskBlockDealService.buildSupplementLoan(BlockSupplementInfoType.CONTACT_INFO, logBo, null, false, false);
            }else {
                assert inLoaningConfig != null;
                contactInfo = ContactInfo.builder()
                        .uploadContactDetail(1 == inLoaningConfig.getSupplementUploadDetailSwitch())
                        .forceSupplement(true)
                        .build();
                // 记录贷中补件表
                riskBlockDealService.buildSupplementLoan(BlockSupplementInfoType.CONTACT_INFO, logBo, null, true, false);
            }
            // 放入上下文中
            if (null != contactInfo){
                context.setContactInfo(contactInfo);
            }
            //剔除通讯录补件
            supplementItems.remove(contactItem);
            log.info("补件列表中剔除通讯录补件后:{}", JSON.toJSONString(supplementItems));
        }
        return null;
    }

    /**
     * 构建补件通讯录返回
     *
     * @param logBo           贷中补件日志表
     * @param inLoaningConfig 每个补件项的灰度，频率配置
     * @param force           是否强制
     * @return 贷中补件返回
     */
    private TryLendV2Resp buildSupplementContactResp(SupplementLoanLogBo logBo,SupplementInLoaningConfig inLoaningConfig,boolean force){
        return TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT)
                .contactInfo(ContactInfo.builder()
                        .uploadContactDetail(1 == inLoaningConfig.getSupplementUploadDetailSwitch())
                        .forceSupplement(force)
                        .build())
                .loanSupplementUniqueId(logBo.getLoanSupplementUniqueId())
                .loanLifeToken(logBo.getLoanLifeToken())
                .needSupplementItem(BlockSupplementInfoType.CONTACT_INFO.name())
                .build();
    }
}
