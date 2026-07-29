package cn.caijiajia.hbloandeal.service.lendv4.supplement;

import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementItem;
import cn.caijiajia.hbloandeal.bo.SupplementInLoaningConfig;
import cn.caijiajia.hbloandeal.bo.SupplementItemInfo;
import cn.caijiajia.hbloandeal.bo.SupplementListPageConfig;
import cn.caijiajia.hbloandeal.bo.supplement.*;
import cn.caijiajia.hbloandeal.common.constants.SupplementLoanConstants;
import cn.caijiajia.hbloandeal.lend.v2.common.ExitInterceptInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.LoanSupplementInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementLoanLogBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v4.ToastInfo;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockDealService;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.lendfacade.common.constans.ExecutionItemType;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 贷中补件-补件列表服务类
 *
 * @author gyk
 * @date 2023/04/26 03:22 PM
 */
@Slf4j
@Service
public class SupplementListService {

    @Autowired
    private RiskBlockDealService riskBlockDealService;

    @Autowired
    private SupplementLoanService supplementLoanService;

    @Autowired
    private LoanSupplementManage loanSupplementManage;

    private LoanSupplementInfo.SupplementInfoGroup buildSupplementInfoGroup(boolean isForce,List<Integer> skipUpperLimitFinal, String uid,SupplementContext context,SupplementListPageConfig pageConfig,SupplementBlockInfo supplementInfo,SupplementLoanLogBo logBo){
        LoanSupplementInfo.SupplementInfoGroup result = LoanSupplementInfo.SupplementInfoGroup.builder().build();
        if (isForce){
            result.setTitle(pageConfig.getForceItemsTitle());
        }else {
            result.setTitle(pageConfig.getOptionItemsTitle());
        }
        // 循环构建补件项
        SupplementUpperItemBo supplementUpperItemBo = buildSupplementItemList(logBo,supplementInfo,pageConfig,uid,context,result);
        log.info("循环构建补件项:supplementInfo-{},supplementUpperItemBo-{}",JSON.toJSONString(supplementInfo),JSON.toJSONString(supplementUpperItemBo));
        if (null == supplementUpperItemBo){
            return null;
        }
        List<LoanSupplementInfo.Item> needSupplementItems = supplementUpperItemBo.getNeedSupplementItems();
        if (CollectionUtils.isEmpty(needSupplementItems)){
            return null;
        }
        result.setItems(needSupplementItems);
        if (null != supplementUpperItemBo.getSupplementSkipUpperLimit()){
            skipUpperLimitFinal.add(supplementUpperItemBo.getSupplementSkipUpperLimit());
        }
        return result;
    }



    /**
     * 处理补件列表
     *
     * @param uid            用户编码
     * @param context        上下文信息
     * @param logBo          贷中补件日志表
     * @param supplementInfo 贷中补件信息
     * @return
     */
    public TryLendV2Resp supplementList(String uid, SupplementContext context, SupplementLoanLogBo logBo, SupplementBlockInfo supplementInfo){
        log.info("贷中补件重构-处理补件列表-补件日志信息:{}", JSON.toJSONString(logBo));
        List<LoanSupplementInfo.SupplementInfoGroup> supplementGroupList = Lists.newArrayList();
        // 补件列表配置信息
        SupplementListPageConfig pageConfig = context.getSupplementListPageConfig();
        // 列表上限
        List<Integer> skipUpperLimitFinal = Lists.newArrayList();
        // 强制
        List<ExecutionItem> itemsForce = supplementInfo.getSupplementItems().stream().filter(x -> ExecutionItemType.FORCE.name().equals(x.getType())).collect(Collectors.toList());
        SupplementBlockInfo supplementBlockForce = JSON.parseObject(JSON.toJSONString(supplementInfo,SerializerFeature.DisableCircularReferenceDetect),SupplementBlockInfo.class);
        supplementBlockForce.setSupplementItems(itemsForce);
        LoanSupplementInfo.SupplementInfoGroup supplementInfoGroupForce = buildSupplementInfoGroup(true,skipUpperLimitFinal,uid, context, pageConfig, supplementBlockForce, logBo);
        if (null != supplementInfoGroupForce){
            supplementGroupList.add(supplementInfoGroupForce);
        }
        log.info("贷中补件重构-强制补件页列表:{}", JSON.toJSONString(supplementInfoGroupForce));
        // 弱补
        List<ExecutionItem> itemsCommon = supplementInfo.getSupplementItems().stream().filter(x -> ExecutionItemType.COMMON.name().equals(x.getType())).collect(Collectors.toList());
        SupplementBlockInfo supplementBlockCommon = JSON.parseObject(JSON.toJSONString(supplementInfo,SerializerFeature.DisableCircularReferenceDetect),SupplementBlockInfo.class);
        supplementBlockCommon.setSupplementItems(itemsCommon);
        LoanSupplementInfo.SupplementInfoGroup supplementInfoGroupCommon = buildSupplementInfoGroup(false,skipUpperLimitFinal,uid, context, pageConfig, supplementBlockCommon, logBo);
        if (null != supplementInfoGroupCommon){
            supplementGroupList.add(supplementInfoGroupCommon);
        }
        log.info("贷中补件重构-弱补件页列表:{}", JSON.toJSONString(supplementInfoGroupCommon));
        // 记录贷中补件表
        supplementLoanService.recordSupplementLoanInfo(logBo);
        if (CollectionUtils.isEmpty(supplementGroupList)){
            return null;
        }
        TryLendV2Resp resp = buildSupplementListResp(pageConfig, supplementGroupList, context, logBo);
        // 通讯录特殊判断
        if (null != context.getContactLimitUp()){
            skipUpperLimitFinal.add(context.getContactLimitUp());
        }
        if (CollectionUtils.isNotEmpty(skipUpperLimitFinal)){
            Integer limit = Optional.of(skipUpperLimitFinal.stream().max(Integer::compareTo)).orElse(null).get();
            resp.setSupplementSkipUpperLimit(limit);
        }
        resp.setNeedSupplementItem(supplementGroupList.stream().flatMap(s -> s.getItems().stream()).map(LoanSupplementInfo.Item::getType).collect(Collectors.joining(",")));
        return resp;
    }



    /**
     * 构建对客返回
     *
     * @param pageConfig          补件页面信息
     * @param supplementGroupList LE返回补件信息
     * @param context             上下文信息
     * @param logBo               贷中补件日志表
     * @return 对客返回
     */
    private TryLendV2Resp buildSupplementListResp(SupplementListPageConfig pageConfig, List<LoanSupplementInfo.SupplementInfoGroup> supplementGroupList, SupplementContext context, SupplementLoanLogBo logBo){
        LoanSupplementInfo loanSupplementInfo = LoanSupplementInfo.builder()
                .title(pageConfig.getTitle())
                .topInfo(pageConfig.getTopInfo())
                .bottomBtnInfo(pageConfig.getBottomBtnInfo())
                .raiseCreditGroups(supplementGroupList)
                .build();
        SupplementSingleConfig supplementListInfo = context.getSupplementJumpInfoConfig().getSupplementListInfo();
        ToastInfo toastInfo = loanSupplementManage.buildSupplementToastInfo(null,null,null,supplementListInfo,null,false);
        TryLendV2Resp resp = TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_SUPPLEMENT_LIST)
                .loanSupplementList(loanSupplementInfo)
                .loanSupplementUniqueId(logBo.getLoanSupplementUniqueId())
                .loanLifeToken(logBo.getLoanLifeToken())
                .toastInfo(toastInfo)
                .build();
        //如果是包含通讯录的需要add通讯录相关信息
        if (null != context.getContactInfo()) {
            resp.setNeedSupplementContact(true);
            resp.setContactInfo(context.getContactInfo());
            return resp;
        }
        return resp;
    }

    /**
     * 构建补件列表
     *
     * @param logBo          贷中补件日志表
     * @param supplementInfo 贷中补件日志表
     * @param pageConfig     补件页面信息
     * @param uid            用户编码
     * @param context        上下文信息
     * @param result         对客返回
     * @return 对客补件列表
     */
    private SupplementUpperItemBo buildSupplementItemList(SupplementLoanLogBo logBo, SupplementBlockInfo supplementInfo, SupplementListPageConfig pageConfig, String uid, SupplementContext context, LoanSupplementInfo.SupplementInfoGroup result){
        List<LoanSupplementInfo.Item> needSupplementItems = Lists.newArrayList();
        List<Integer> skipUpperLimitList = Lists.newArrayList();
        List<ExecutionItem> supplementItems = supplementInfo.getSupplementItems();
        for (ExecutionItem executionItem : supplementItems) {
            // 获取单一补件项配置信息
            BlockSupplementInfoType blockSupplementInfoType = BlockSupplementInfoType.valueOf(executionItem.getCode());
            SupplementInLoaningConfig inLoaningConfig = context.querySupplementInLoaningConfig(blockSupplementInfoType,
                    context.getLoanSupplementItemTypeMap(), context.getSupplementInLoaningConfig());
            LoanSupplementItem loanSupplementItem = context.queryLoanSupplementItem(blockSupplementInfoType, context.getLoanSupplementItemTypeMap());
            SupplementItemInfo supplementItemInfo = context.getListSupplementItemMap().get(loanSupplementItem);
            ExitInterceptInfo exitInterceptInfo = context.getExitInterceptInfoMap().get(loanSupplementItem);
            // 单一补件项的灰度开关
            boolean switchOn = inLoaningConfig != null && 1 == inLoaningConfig.getSupplementSwitch();
            if (BooleanUtils.isNotTrue(switchOn)) {
                continue;
            }
            // 强补
            if (ExecutionItemType.FORCE.name().equals(executionItem.getType())){
                assert inLoaningConfig != null;
                result.setTitle(pageConfig.getForceItemsTitle());
                needSupplementItems.add(buildSupplementItem(exitInterceptInfo,supplementItemInfo,loanSupplementItem,supplementInfo, true, logBo, blockSupplementInfoType));
            }else if (ExecutionItemType.COMMON.name().equals(executionItem.getType())){
                SupplementUpperDegreeBo upperDegreeBo = loanSupplementManage.supplementUpperDegreeForList(uid, inLoaningConfig,logBo);
                log.info("构建补件列表-弱补信息:补件项-{},补件信息-{}",blockSupplementInfoType,JSON.toJSONString(upperDegreeBo));
                if (upperDegreeBo.getHaveTimes()){
                    skipUpperLimitList.add(upperDegreeBo.getSupplementSkipUpperLimit());
                    assert inLoaningConfig != null;
                    needSupplementItems.add(buildSupplementItem(exitInterceptInfo,supplementItemInfo,loanSupplementItem,supplementInfo, false, logBo, blockSupplementInfoType));
                }else {
                    //【可选】且【尝试次数】达上限，记录为 无需补件、默认跳过
                    riskBlockDealService.buildSupplementLoan(blockSupplementInfoType, logBo, supplementInfo, false, false);
                }
            }
        }
        if (CollectionUtils.isNotEmpty(skipUpperLimitList)){
            return SupplementUpperItemBo.builder()
                    .supplementSkipUpperLimit(Optional.of(skipUpperLimitList.stream().max(Integer::compareTo)).orElse(null).get())
                    .needSupplementItems(needSupplementItems)
                    .build();
        }
        return SupplementUpperItemBo.builder()
                .needSupplementItems(needSupplementItems)
                .build();
    }

    /**
     * 构建补件页列表每个补件项信息
     *
     * @param exitInterceptInfo   退出拦截信息
     * @param supplementItemInfo  单一补件项-配置信息
     * @param loanSupplementItem  前置系统补件枚举
     * @param supplementBlockInfo LE返回补件信息
     * @param force               是否强制补件
     * @param logBo               贷中补件日志表
     * @param type                风险系统补件枚举
     * @return 对客每个补件项信息
     */
    private LoanSupplementInfo.Item buildSupplementItem(ExitInterceptInfo exitInterceptInfo,SupplementItemInfo supplementItemInfo,LoanSupplementItem loanSupplementItem,SupplementBlockInfo supplementBlockInfo, boolean force, SupplementLoanLogBo logBo, BlockSupplementInfoType type) {
        // 判断是否为H5来源，并替换链接
        riskBlockDealService.replaceUrlForList(supplementBlockInfo.getLoanLifeToken(),supplementItemInfo,loanSupplementItem);
        // 加工跳转链接
        String jumpUrl = riskBlockDealService.getExtraSupplementInfo(loanSupplementItem, logBo.getLoanSupplementUniqueId(), supplementItemInfo.getJumpUrl(), supplementBlockInfo, !force, false);

        ExecutionItem executionItem = null;
        if (BlockSupplementInfoType.IDENTIFICATION_INFO == type) {
            executionItem = supplementBlockInfo.getSupplementItems().stream().filter(x -> BlockSupplementInfoType.IDENTIFICATION_INFO.name().equals(x.getCode())).findFirst().orElse(null);
        }
        String message = riskBlockDealService.getSuppleMessage(executionItem, force ? supplementItemInfo.getForceDesc() : supplementItemInfo.getOptionalDesc(), SupplementLoanConstants.SUPPLEMENT_LIST);

        LoanSupplementInfo.Item item = LoanSupplementInfo.Item.builder()
                .title(supplementItemInfo.getTitle())
                .jumpTitle(supplementItemInfo.getJumpTitle())
                .jumpUrl(jumpUrl)
                .imageUrl(supplementItemInfo.getImageUrl())
                .showEventID(supplementItemInfo.getShowEventId())
                .clickEventID(supplementItemInfo.getClickEventId())
                .desc(message)
                .optional(!force)
                .available(supplementItemInfo.isAvailable())
                .exitInterceptInfo(exitInterceptInfo)
                .type(type.name())
                .build();
        // 构建补件表
        riskBlockDealService.buildSupplementLoan(type, logBo, supplementBlockInfo, force, true);
        return item;
    }
}
