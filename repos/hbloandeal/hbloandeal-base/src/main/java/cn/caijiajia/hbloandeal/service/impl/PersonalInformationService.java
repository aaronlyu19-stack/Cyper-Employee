package cn.caijiajia.hbloandeal.service.impl;

import cn.caijiajia.applycenter.common.constant.SceneEnum;
import cn.caijiajia.applycenter.common.req.collect.CustomerReq;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.bo.LendPersonalInformationBo;
import cn.caijiajia.hbloandeal.bo.PersonalInformationItem;
import cn.caijiajia.hbloandeal.bo.configs.UserOccupationBo;
import cn.caijiajia.hbloandeal.common.resp.PersonalCashLimitJumpUrlResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.delegator.RiskaccountengineFeignClient;
import cn.caijiajia.hbloandeal.lend.req.ConfirmLendReq;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.SupplementApplyCenterService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.*;
import static cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants.*;

/**
 * @author shehong
 * @date 2019/6/12
 */

@Service
@Slf4j
public class PersonalInformationService {

    @Autowired
    private Configs configs;

    @Autowired
    private RiskaccountengineFeignClient riskaccountengineFeignClient;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Autowired
    private SupplementApplyCenterService supplementACService;

    @Autowired
    private ApplycenterFeignClient applycenterFeignClient;

    @Autowired
    private LendUpgradeConfigs lendUpgradeConfigs;

    @Resource
    private CustomerFeignClient customerFeignClient;

    @Resource
    private CustomerSdkSupportService customerSdk;


    private static final String DEFAULT = "default";

    /**
     * 获取个人信息补件
     * 此方法作为代理方法，用于统计执行耗时等切面信息
     *
     * @param req           请求对象，包含个人补充信息的申请数据
     * @param uid           用户ID，用于标识用户
     * @param bank          银行名称，表示贷款来源
     * @param loanLifeToken 贷款生活令牌，用于特定的贷款生活场景识别
     * @return 返回一个包含计算结果的Map对象，key为字段名称，value为对应的数据
     */
    @CostTimeAopSlice
    public Map<String, Object> proxyCostPersonalSupplement(TrialSchemeV2Req req, String uid, String bank, String loanLifeToken) {
        // 调用实现类中的方法来计算个人补充信息，并返回结果
        return implementPersonalSupplementaryInformation(uid, bank, loanLifeToken);
    }


    /**
     * 实现个人补充信息的逻辑
     * 该方法根据用户ID、银行名称和贷款生命周期令牌获取并处理用户的补充信息
     * 它通过调用不同的方法来构建用户的收入、婚姻状况、公司信息和学历信息
     *
     * @param uid           用户ID，用于查询用户信息
     * @param bank          银行名称，用于确定使用哪个银行的配置
     * @param loanLifeToken 贷款生命周期令牌，用于跟踪贷款过程
     * @return 返回一个包含用户补充信息的映射
     */
    public Map<String, Object> implementPersonalSupplementaryInformation(String uid, String bank, String loanLifeToken) {
        // 获取借贷个人信息配置
        LendPersonalInformationBo config = configs.getLendPersonalInfoConfig();
        // 根据银行名称获取对应的个人补充信息项
        PersonalInformationItem bankSwitch = getSupplementItem(bank, config);
        // 初始化结果映射
        Map<String, Object> result = Maps.newHashMap();
        // 初始化用户申请信息响应列表
        List<UserApplyInfoResp> respList = null;
        // 如果银行的补充信息需要展示，则调用 personasFeignClient 获取用户申请信息
        if (personalNeedShow(bankSwitch)) {
            respList = customerSdk.getUserApplyInfo(UserApplyInfoReq.builder().uid(uid).build());
        }
        // 收入
        buildIncome(bankSwitch, respList, result, config, uid, loanLifeToken);
        // 婚姻
        buildMarriage(bankSwitch, respList, result, config, uid, loanLifeToken);
        // 公司
        buildCompany(bankSwitch, respList, result, config, uid, loanLifeToken);
        // 学历
        buildAcademic(bankSwitch, result, config, uid);
        // 返回构建的用户补充信息映射
        return result;
    }

    /**
     * 判断个人相关信息是否需要展示
     * @param bankSwitch 银行开关对象，包含个人相关信息的展示控制属性
     * @return 如果需要展示个人相关信息则返回true，否则返回false
     */
    private boolean personalNeedShow(PersonalInformationItem bankSwitch){
        return bankSwitch.isIncome() || bankSwitch.isMarriage() || bankSwitch.isCompany();
    }

    /**
     * 构建个人学历信息
     * @param bankSwitch 银行开关对象，用于控制学历信息的展示
     * @param result 存储结果的Map对象
     * @param config 个人相关信息配置对象，包含学历信息
     * @param uid 用户ID
     */
    private void buildAcademic(PersonalInformationItem bankSwitch,Map<String, Object> result,
                               LendPersonalInformationBo config, String uid){
        if (BooleanUtils.isNotTrue(bankSwitch.isAcademic())){
            return;
        }
        ResponseData<CustomerMainDto> responseData = customerFeignClient.queryMainInfo(uid);
        CustomerMainDto data = responseData.getData();
        // 需要补学历
        if (Objects.nonNull(data) && StringUtil.isNullOrEmpty(data.getHighestAcademic())) {
            result.put(ACADEMIC, config.getAcademicInfo());
        }
    }

    /**
     * 构建个人收入信息
     * @param bankSwitch 银行开关对象，用于控制收入信息的展示
     * @param respList 用户申请信息列表
     * @param result 存储结果的Map对象
     * @param config 个人相关信息配置对象，包含收入信息
     * @param uid 用户ID
     * @param loanLifeToken 贷款生命周期Token
     */
    private void buildIncome(PersonalInformationItem bankSwitch, List<UserApplyInfoResp> respList,
                             Map<String, Object> result, LendPersonalInformationBo config,
                             String uid, String loanLifeToken){
        if (BooleanUtils.isNotTrue(bankSwitch.isIncome())){
            return;
        }
        if (CollectionUtils.isNotEmpty(respList)) {
            String thirdApplyInfo = respList.get(0).getThirdApplyInfo();
            if (1 == lendUpgradeConfigs.getCcLdSdkGrayConfig()){
                // 如果用户申请信息中的收入上下限和第三方申请信息均为空，则使用配置的收入信息
                if (null == respList.get(0).getIncomeLowerLimit()
                        && null == respList.get(0).getIncomeUpperLimit()
                        && StringUtil.isNullOrEmpty(thirdApplyInfo)){
                    result.put("income", config.getIncomeInfo());
                    hbloandealLoanMapService.supplementIncomeTrack(uid, loanLifeToken);
                }
            }else {
                if (!(StringUtil.isNotEmpty(thirdApplyInfo)
                        && (thirdApplyInfo.contains("question1")
                        || thirdApplyInfo.contains("平均月收入")))) {
                    result.put(INCOME, config.getIncomeInfo());
                    hbloandealLoanMapService.supplementIncomeTrack(uid, loanLifeToken);
                }
            }
        }else {
            hbloandealLoanMapService.supplementIncomeTrack(uid, loanLifeToken);
            result.put(INCOME, config.getIncomeInfo());
        }
    }

    /**
     * 构建个人婚姻信息
     * @param bankSwitch 银行开关对象，用于控制婚姻信息的展示
     * @param respList 用户申请信息列表
     * @param result 存储结果的Map对象
     * @param config 个人相关信息配置对象，包含婚姻信息
     * @param uid 用户ID
     * @param loanLifeToken 贷款生命周期Token
     */
    private void buildMarriage(PersonalInformationItem bankSwitch, List<UserApplyInfoResp> respList,
                               Map<String, Object> result, LendPersonalInformationBo config,
                               String uid, String loanLifeToken){
        if (BooleanUtils.isNotTrue(bankSwitch.isMarriage())){
            return;
        }
        boolean isNotEmptyAndNullMarriage = CollectionUtils.isNotEmpty(respList)
                && (StringUtil.isNullOrEmpty(respList.get(0).getMarriage()));
        if (CollectionUtils.isEmpty(respList) || isNotEmptyAndNullMarriage) {
            hbloandealLoanMapService.supplementMarriageTrack(uid, loanLifeToken);
            result.put(MARRIAGE, config.getMarriageInfo());
        }
    }

    /**
     * 构建个人公司信息
     * @param bankSwitch 银行开关对象，用于控制公司信息的展示
     * @param respList 用户申请信息列表
     * @param result 存储结果的Map对象
     * @param config 个人相关信息配置对象，包含公司信息
     * @param uid 用户ID
     * @param loanLifeToken 贷款生命周期Token
     */
    private void buildCompany(PersonalInformationItem bankSwitch, List<UserApplyInfoResp> respList,
                               Map<String, Object> result, LendPersonalInformationBo config,
                               String uid, String loanLifeToken){
        if (BooleanUtils.isNotTrue(bankSwitch.isCompany())){
            return;
        }
        boolean isNotEmptyAndNullCompany = CollectionUtils.isNotEmpty(respList)
                && (StringUtil.isNullOrEmpty(respList.get(0).getCompanyName()));
        if (CollectionUtils.isEmpty(respList) || isNotEmptyAndNullCompany) {
            hbloandealLoanMapService.supplementCompanyTrack(uid, loanLifeToken);
            result.put(COMPANY, config.getCompanyInfo());
        }
    }


    /**
     * 根据配置获取需要补件项-by资方
     */
    public PersonalInformationItem getSupplementItem(String bank, LendPersonalInformationBo config) {
        if (null == config || StringUtil.isNullOrEmpty(bank)) {
            return null;
        }
        Map<String, PersonalInformationItem> personalInformationItemMap = config.getPersonalInformationItemMap();
        if (MapUtils.isEmpty(personalInformationItemMap)) {
            return null;
        }
        PersonalInformationItem information = personalInformationItemMap.get(bank);
        if (null == information) {
            information = personalInformationItemMap.get(DEFAULT);
        }
        return information;
    }

    /**
     * 保存个人信息
     */
    public void saveApplySupplementInLend(ConfirmLendV2Req confirmLendReq) {
        saveMIC(confirmLendReq);
    }

    public PersonalCashLimitJumpUrlResp queryCashLimitJumpUrl(String uid) {
        Map<String, String> cashLimitJumpUrlConfig = configs.getCashLimitJumpUrlConfig();
        if (MapUtils.isEmpty(cashLimitJumpUrlConfig)) {
            return null;
        }
        List<GetLimitResp> limitRespList = riskaccountengineFeignClient.listLimits(uid, Lists.newArrayList(BusinessTypeEnum.CASH.name()), false);
        if (CollectionUtils.isEmpty(limitRespList)) {
            return PersonalCashLimitJumpUrlResp.builder().jumpUrl(cashLimitJumpUrlConfig.get("noLimit")).build();
        }
        Integer limit = limitRespList.get(0).getRiskAvailableAcl();
        if (limit > 0) {
            return PersonalCashLimitJumpUrlResp.builder().jumpUrl(cashLimitJumpUrlConfig.get("haveLimit")).build();
        }
        return PersonalCashLimitJumpUrlResp.builder().jumpUrl(cashLimitJumpUrlConfig.get("noLimit")).build();
    }





    /**
     * 预借款同步所在地信息
     * @param req
     * @return
     */
    public void saveUserResidence(ConfirmLendReq req) {
        try {
            if (StringUtils.isBlank(req.getLendLocationLabel())) {
                return;
            }
            saveLocation(req.getUid(), req.getLoanLifeToken(), req.getLendLocationLabel());
        } catch (Exception e) {
            log.error("同步用户中心系统异常,uid:{}", req.getUid(), e);
            //同步客户中心异常不保存所在地信息
            req.setLendLocationLabel(null);
        }
    }


    /**
     * 保存用户位置信息。
     * 根据配置决定是通过补全信息接口还是用户申请信息保存接口来保存用户居住地信息。
     *
     * @param uid               用户唯一标识
     * @param bizSerial         业务序列号，用于跟踪和标识特定业务操作
     * @param lendLocationLabel 用户的居住地标签
     */
    public void saveLocation(String uid, String bizSerial, String lendLocationLabel) {
        if (StringUtil.isNullOrEmpty(lendLocationLabel)){
            return;
        }
        // 初始化客户请求对象，并设置相关参数
        CustomerReq customerReq = supplementACService.initCustomerReq(uid,
                SceneEnum.LEND_SUPPLEMENT.name(), bizSerial);
        // 设置居住地标签
        customerReq.setLendResidence(lendLocationLabel);
        // 设置补全原因
        customerReq.setReason(SUPPLEMENT_LOCATION_REASON);
        // 调用补全信息接口
        applycenterFeignClient.supplementInformation(customerReq);
    }


    /**
     * 保存邮箱信息
     * <p>
     * 该方法用于将用户的邮箱信息保存到系统中。当收到用户的UID、邮箱和业务序列号时，
     * 它会尝试初始化一个客户请求，并更新请求中的邮箱和原因，然后通过Feign客户端将此信息提交到应用中心。
     * 如果在处理过程中遇到异常，将会记录错误日志。
     *
     * @param uid       用户唯一标识符，用于识别用户。
     * @param email     用户的邮箱地址，用于更新用户的联系方式。
     * @param bizSerial 业务序列号，用于跟踪和标识特定的业务操作。
     * @param scene     补件场景
     */
    private void saveEmail(String uid, String email, String bizSerial, String scene) {
        try {
            // 检查邮箱是否为空，如果为空则直接返回，不进行后续操作。
            if (StringUtil.isNullOrEmpty(email)) {
                return;
            }

            // 初始化客户请求对象，准备补充用户信息。
            CustomerReq customerReq = supplementACService.initCustomerReq(uid,
                    scene, bizSerial);

            // 设置邮箱地址为用户的新联系方式。
            // 更新为邮箱地址
            customerReq.setEmail(email);

            // 设置补充信息的原因，此处为更新邮箱的原因。
            // 构建请求原因
            customerReq.setReason(SUPPLEMENT_EMAIL_REASON);

            // 调用应用中心的Feign客户端，提交更新后的用户信息。
            applycenterFeignClient.supplementInformation(customerReq);
        } catch (Exception e) {
            // 记录同步到新客户中心时出现的异常。
            log.error("同步新客户中心异常,uid:{}", bizSerial, e);
        }
    }

    /**
     * 根据不同的配置，保存用户的邮箱信息。
     * 当配置为补件灰度时，通过本地方法保存邮箱信息；
     * 其他情况下，通过调用远程服务保存用户申请信息。
     *
     * @param uid       用户唯一标识
     * @param email     用户邮箱
     * @param bizSerial 业务序列号，用于跟踪和管理业务流程
     * @param scene     补件场景
     */
    public void saveEmailManage(String uid, String email, String bizSerial, String scene) {
        // 判断是否处于补件灰度配置下
        // 命中ac补件灰度
        try {
            // 在补件灰度配置下，通过本地方法保存邮箱
            saveEmail(uid, email, bizSerial, scene);
        } catch (Exception e) {
            log.error("保存用户邮箱异常,uid:{}", uid, e);
        }
    }

    /**
     * 根据不同的配置，保存用户的职住信息。
     * 当配置为补充客户中心灰度配置时，通过补充信息接口提交用户职住信息。
     * 当配置不为补充客户中心灰度配置时，通过保存用户职住信息接口提交用户职住信息。
     *
     * @param uid              用户唯一标识
     * @param userOccupationBo 用户职住信息实体
     * @param bizSerial        业务序列号，用于跟踪和标识业务操作
     */
    public void saveUserOccupation(String uid, UserOccupationBo userOccupationBo, String bizSerial) {
        // 初始化客户请求对象，准备补充用户信息。
        CustomerReq customerReq = supplementACService.initCustomerReq(uid,
                SceneEnum.LEND_SUPPLEMENT.name(), bizSerial);
        // 设置用户的职住信息
        customerReq.setProfessionCode(userOccupationBo.getOccupationCode());
        customerReq.setProfessionDesc(userOccupationBo.getOccupationDesc());
        // 设置补充信息的原因
        customerReq.setReason(SUPPLEMENT_OCCUPATION_REASON);
        // 调用补充信息接口提交用户职住信息
        applycenterFeignClient.supplementInformation(customerReq);
    }


    /**
     * 构建婚姻收入公司参数。
     * 该方法用于根据提供的公司、收入和婚姻状况信息，填充顾客请求对象的相应属性。
     * 参数包括公司的名称、收入的详细信息、婚姻状况的详细信息，以及一个顾客请求对象和一个存储补充原因的列表。
     * 如果提供了公司名称，则将其添加到顾客请求对象中，并在原因列表中记录补充公司信息的原因。
     * 如果提供了收入信息，则通过构建收入参数后将其添加到顾客请求对象中，并在原因列表中记录补充收入信息的原因。
     * 如果提供了婚姻状况信息，则将这些信息合并为一个字符串后添加到顾客请求对象中，并在原因列表中记录补充婚姻状况的原因。
     *
     * @param company        公司名称，用于填充顾客请求对象的工作单位属性。
     * @param incomeMap      收入详细信息的映射，用于构建收入参数并填充到顾客请求对象的收入属性中。
     * @param marriageStatus 婚姻状况详细信息的映射，其值将合并为一个字符串并填充到顾客请求对象的婚姻状况属性中。
     * @param customerReq    顾客请求对象，用于存储公司、收入和婚姻状况信息。
     * @param reasonList     存储补充信息原因的列表，每次补充信息时，都会添加相应的原因。
     * @param academicMap    学历信息
     */
    public void buildMICParam(String company, Map<String, String> incomeMap, Map<String, String> marriageStatus,
                              CustomerReq customerReq, List<String> reasonList, Map<String, String> academicMap) {
        // 提取公司名称
        if (StringUtils.isNotEmpty(company)) {
            customerReq.setWorkUnit(company);
            reasonList.add(SUPPLEMENT_COMPANY_REASON);
        }

        // 提取收入信息
        if (MapUtils.isNotEmpty(incomeMap)) {
            customerReq.setIncome(buildInComeParam(incomeMap));
            reasonList.add(SUPPLEMENT_INCOME_REASON);
        }

        // 提取婚姻状况信息
        if (MapUtils.isNotEmpty(marriageStatus)) {
            StringBuilder marriageStatusSb = new StringBuilder();
            // 将婚姻状况的值拼接成字符串
            for (Map.Entry<String, String> entry : marriageStatus.entrySet()) {
                marriageStatusSb.append(entry.getValue());
            }
            customerReq.setMarriage(marriageStatusSb.toString());
            reasonList.add(SUPPLEMENT_MARRIAGE_REASON);
        }
        // 提取学历信息
        if (MapUtils.isNotEmpty(academicMap)) {
            customerReq.setAcademic(buildAcademicParam(academicMap));
            reasonList.add(SUPPLEMENT_ACADEMIC_REASON);
        }
    }

    /**
     * 构建收入参数
     * <p>
     * key: 收入对应的数字编码
     * value: 对应的收入描述
     * 案例：{"04":"5千-1万"}
     * </p>
     *
     * @param income 包含收入信息的键值对地图
     * @return 返回构建好的收入参数的JSON字符串
     */
    private String buildInComeParam(Map<String, String> income) {
        StringBuilder incomeSb = new StringBuilder();
        for (Map.Entry<String, String> entry : income.entrySet()) {
            incomeSb.append(entry.getValue());
        }
        return incomeSb.toString();
    }


    /**
     * 保存婚姻收入公司等相关信息
     * <p>
     * 该方法用于根据提供的贷款补充信息请求（ConfirmLendV2Req）来初始化客户请求对象，并调用远程服务以保存客户的补充信息。
     * 主要处理流程包括：初始化客户请求、构建补充信息参数、设置请求原因、调用远程服务。
     * 在出现异常的情况下，会记录日志。
     *
     * @param req 贷款补充信息请求对象，包含用户ID、公司信息、收入情况、婚姻状况等贷款相关补充信息。
     */
    public void saveMIC(ConfirmLendV2Req req) {
        try {
            // 初始化客户请求对象，准备补充信息的提交
            CustomerReq customerReq = supplementACService.initCustomerReq(req.getUid(),
                    SceneEnum.LEND_SUPPLEMENT.name(), req.getLoanLifeToken());

            // 用于存储构建请求参数的理由列表
            List<String> reasonList = Lists.newArrayList();

            // 构建补充信息参数，根据用户提供的公司、收入、婚姻状况、学历等信息
            buildMICParam(req.getCompany(), req.getIncome(), req.getMarriageStatus(),
                    customerReq, reasonList, req.getAcademic());

            // 构建请求原因
            customerReq.setReason(String.join(",", reasonList));

            // 调用远程服务，提交补充信息
            applycenterFeignClient.supplementInformation(customerReq);
        } catch (Exception e) {
            // 在出现异常时，记录日志，包括请求信息和异常详情
            log.warn("保存个人信息失败,req:{}", JSONObject.toJSONString(req), e);
        }
    }

    /**
     * 构建学历参数
     * <p>
     * key: 收入对应的数字编码
     * value: 对应的学历描述
     * 案例：{"1":"小学"}
     * </p>
     *
     * @param academicMap 包含学历息的键值对地图
     * @return 返回构建好的收入参数的JSON字符串
     */
    private String buildAcademicParam(Map<String, String> academicMap) {
        StringBuilder academicSb = new StringBuilder();
        for (Map.Entry<String, String> entry : academicMap.entrySet()) {
            academicSb.append(entry.getValue());
        }
        return academicSb.toString();
    }

}
